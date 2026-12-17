package com.asb.asbkeyboard.input

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Typeface
import android.util.SparseArray
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityManager
import androidx.core.content.ContextCompat
import androidx.core.graphics.Insets
import androidx.core.util.forEach
import androidx.core.util.isEmpty
import androidx.core.util.isNotEmpty
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.asb.asbkeyboard.R
import com.asb.asbkeyboard.braille.Cell
import com.asb.asbkeyboard.braille.Touch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * The keyboard surface, replacing the deprecated KeyboardView. It fills the screen with the six
 * dot zones and reports touches and swipes; it knows nothing about braille meaning.
 *
 * - Every finger is tracked on its own, so several dots can be touched at once.
 * - A finger counts when it lifts. If it moved less than a swipe, it is a dot touch at the point
 *   where it went down; a single finger that moved far enough in one direction is a swipe.
 * - Exactly two fingers that both swipe the same way are one two-finger swipe, reported when the
 *   second lifts. Any other finger that slides during a several-finger touch counts for nothing.
 * - A finger that rests for the touch-and-hold time traces instead: its zone counts at once, and
 *   so does every zone it slides into afterwards, each once. A quick slide stays a swipe command.
 * - A single finger that swipes in one of [repeatingSwipes] and then rests at the end of the swipe
 *   for the touch-and-hold time repeats it, like a held key: it is reported as a repeat then, and
 *   again every [REPEAT_INTERVAL_MILLIS] until the finger lifts or slides back. Lifting adds no swipe.
 * - A finger that rests without moving for [LONG_HOLD_MILLIS] is the options shortcut instead.
 *   It ends the whole touch: nothing else the fingers do counts until they all lift.
 * - With TalkBack's explore-by-touch on, the screen reader turns touches into hover events.
 *   Like the platform KeyboardView, this view turns them back into touches, so dots register
 *   when the finger lifts.
 */
@SuppressLint("ViewConstructor")
class BrailleInputView(context: Context) : View(context) {

    interface Listener {
        /** A finger touched the screen: stop waiting to commit. */
        fun onFingerDown()

        fun onDotTouched(touch: Touch)

        /** The last finger lifted. */
        fun onAllFingersUp()

        /** A finger swiped in [direction] and lifted. A held swipe in [repeatingSwipes] repeats instead. */
        fun onSwipe(direction: Swipe)

        /**
         * A swipe in [repeatingSwipes] is held at its end: called when the finger comes to rest
         * there, and again every [REPEAT_INTERVAL_MILLIS] until it lifts or slides back. Then
         * [onSwipe] is not called for it.
         */
        fun onSwipeRepeat(direction: Swipe)

        /** Two fingers swiped together in [direction]. */
        fun onTwoFingerSwipe(direction: Swipe)

        /** A finger rested without moving for [LONG_HOLD_MILLIS]: the options menu shortcut. */
        fun onLongHold()

        /** The microphone button was tapped: start voice typing. */
        fun onMicTapped()
    }

    enum class Swipe { LEFT, RIGHT, UP, DOWN }

    var listener: Listener? = null

    var errorTolerance = true

    /** Swipes that repeat while the finger is held at their end, like a held key. None unless set. */
    var repeatingSwipes: Set<Swipe> = emptySet()

    /** Dots of the character being typed, drawn as filled circles. */
    var raisedDots: Cell = Cell.EMPTY
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    /** Short state shown at the top for sighted helpers: options menu, numbers or capitals. */
    var status: String = ""
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    /**
     * The part of the screen's height the keyboard takes: 1 for the whole screen, less to keep
     * the app being typed in visible above it. It never gets shorter than [MIN_HEIGHT_DP].
     */
    var heightFraction = 1f
        set(value) {
            if (field != value) {
                field = value
                updatePadding()
                requestLayout()
            }
        }

    /** The system bars and display cutout, kept so the padding can follow [heightFraction]. */
    private var bars = Insets.NONE

    /**
     * Whether the view keeps its zones clear of the system bars itself, as the keyboard window
     * needs. A screen that already lays out around the bars, such as the listening game, turns it off.
     */
    var fitsSystemBars = true
        set(value) {
            if (field != value) {
                field = value
                updatePadding()
            }
        }

    /** Whether the microphone button is shown in a bottom corner, over part of dot 6 or dot 3. */
    var micVisible = true
        set(value) {
            if (field != value) {
                field = value
                updateDescription()
                invalidate()
            }
        }

    /** The microphone button is in the bottom left corner, over part of dot 3, instead of the right. */
    var micOnLeft = false
        set(value) {
            if (field != value) {
                field = value
                layoutMic()
                updateDescription()
                invalidate()
            }
        }

    private val accessibilityManager = context.getSystemService(AccessibilityManager::class.java)

    /** One finger on the screen. [onMic]: it went down on the microphone button. */
    private class Finger(val down: PointF, val onMic: Boolean) {
        val position = PointF(down.x, down.y)

        /**
         * It left the touch slop. Before the hold time that makes it a tap or a swipe, never a
         * trace; at any time it rules out the long hold.
         */
        var moved = false
        var tracing = false
        var traced = Cell.EMPTY

        /** Used up by the long hold: it counts for nothing more. */
        var spent = false
        var hold: Runnable? = null
        var longHold: Runnable? = null

        /** Waiting to repeat its swipe, or repeating it: see [repeatingSwipes]. */
        var repeat: Runnable? = null

        /** Where it was when the wait to repeat began, to tell a finger at rest from one still sliding. */
        val rest = PointF()

        /** Its swipe has repeated since it last came to rest at the end of it. */
        var repeating = false

        /** Its swipe was reported while it was held, so lifting it reports nothing more. */
        var repeated = false
    }

    /** The fingers currently on the screen, by pointer id. */
    private val fingers = SparseArray<Finger>()
    private var multiFingerGesture = false

    /** Fingers that went down since the screen was last free, and the swipes of those that slid. */
    private var gestureFingers = 0
    private val gestureSwipes = mutableListOf<Swipe?>()

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    /** The system's touch-and-hold delay, which people can lengthen in the accessibility settings. */
    private val holdTime = ViewConfiguration.getLongPressTimeout().toLong()

    /** The part of the view that is not under system bars. */
    private val grid = RectF()
    private val zone = RectF()

    /**
     * The microphone button: a box fitted into a bottom corner of the grid, against its side and
     * bottom edges. Only its top and inner side are drawn, with a rounded corner between them.
     */
    private val micRect = RectF()
    private val micArc = RectF()
    private val micFrame = Path()
    private val micFill = Path()
    private val micIcon = requireNotNull(ContextCompat.getDrawable(context, R.drawable.ic_mic)).mutate()

    private val textColor = ContextCompat.getColor(context, R.color.keyText)
    private val pressedColor = ContextCompat.getColor(context, R.color.keyboard_pressed)
    private val backgroundColor = ContextCompat.getColor(context, R.color.keyboard_background_color)

    private val pressedPaint = Paint().apply { color = pressedColor }
    private val dividerPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.keyboard_divider)
        strokeWidth = dp(2f)
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textColor }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(4f)
    }
    private val micPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    private val statusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textColor
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
        textSize = sp(28f)
    }

    init {
        updateDescription()
        setBackgroundColor(backgroundColor)
        // Keep the zones out from under the status bar, navigation bar and display cutout.
        ViewCompat.setOnApplyWindowInsetsListener(this) { _, insets ->
            bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            updatePadding()
            insets
        }
    }

    /** What TalkBack says for the keyboard, with where the microphone button is, if it is shown. */
    private fun updateDescription() {
        val keyboard = context.getString(R.string.keyboard_description)
        contentDescription = if (micVisible) {
            val mic = context.getString(if (micOnLeft) R.string.keyboard_description_mic_left else R.string.keyboard_description_mic_right)
            "$keyboard $mic"
        } else {
            keyboard
        }
    }

    /**
     * Only a full screen keyboard reaches up to the status bar; a shorter one starts below it.
     * At the bottom the dots stop above the navigation bar, where Android draws its own buttons
     * over the keyboard (navigation buttons, or with gestures "switch keyboard" and "hide").
     * The keyboard's background still fills the space under them.
     */
    private fun updatePadding() {
        if (!fitsSystemBars) {
            setPadding(0, 0, 0, 0)
            return
        }
        setPadding(bars.left, if (heightFraction >= 1f) bars.top else 0, bars.right, bars.bottom)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // The input method window offers the whole screen's height: take all of it, or the chosen part.
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val available = when (MeasureSpec.getMode(heightMeasureSpec)) {
            MeasureSpec.UNSPECIFIED -> resources.displayMetrics.heightPixels
            else -> MeasureSpec.getSize(heightMeasureSpec)
        }
        val height = if (heightFraction >= 1f) {
            available
        } else {
            // A part of the screen's height, not of the space offered: the keyboard window takes
            // its height from this view, then measures it again inside that window. A part of the
            // offered space would shrink on the second pass and leave the window's bottom empty.
            val screen = resources.displayMetrics.heightPixels
            // Rows big enough to touch even on a short landscape screen.
            val minimum = dp(MIN_HEIGHT_DP).roundToInt() + paddingBottom
            (screen * heightFraction).roundToInt().coerceAtLeast(minimum).coerceAtMost(available)
        }
        setMeasuredDimension(width, height)
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        grid.set(
            paddingLeft.toFloat(),
            paddingTop.toFloat(),
            (width - paddingRight).toFloat(),
            (height - paddingBottom).toFloat(),
        )
        layoutMic()
    }

    /** Fits the microphone button into its corner of [grid]. */
    private fun layoutMic() {
        // 72 dp square, smaller on short screens so it never reaches the label of the dot it is
        // on (6, or 3 on the left), but never below a 48 dp touch target: on the shorter keyboard
        // keyboard that zone is wide and low, and the ring is clear of a button that size.
        // Always well inside the zone's height.
        val rowHeight = grid.height() / 3
        val side = min(dp(72f), min(grid.width() / 2, rowHeight) * 0.36f)
            .coerceAtLeast(dp(48f))
            .coerceAtMost(rowHeight * 0.8f)
        val corner = side * 0.3f
        micFrame.reset()
        if (micOnLeft) {
            micRect.set(grid.left, grid.bottom - side, grid.left + side, grid.bottom)
            micArc.set(micRect.right - 2 * corner, micRect.top, micRect.right, micRect.top + 2 * corner)
            // The frame runs up the right side, round the corner and along the top.
            micFrame.moveTo(micRect.right, micRect.bottom)
            micFrame.lineTo(micRect.right, micRect.top + corner)
            micFrame.arcTo(micArc, 0f, -90f)
            micFrame.lineTo(micRect.left, micRect.top)
            micFill.set(micFrame)
            micFill.lineTo(micRect.left, micRect.bottom)
        } else {
            micRect.set(grid.right - side, grid.bottom - side, grid.right, grid.bottom)
            micArc.set(micRect.left, micRect.top, micRect.left + 2 * corner, micRect.top + 2 * corner)
            // The frame runs up the left side, round the corner and along the top.
            micFrame.moveTo(micRect.left, micRect.bottom)
            micFrame.lineTo(micRect.left, micRect.top + corner)
            micFrame.arcTo(micArc, 180f, 90f)
            micFrame.lineTo(micRect.right, micRect.top)
            micFill.set(micFrame)
            micFill.lineTo(micRect.right, micRect.bottom)
        }
        micFill.close()
    }

    /** The button reaches into its corner, and a little past its frame. */
    private fun isOnMic(x: Float, y: Float): Boolean {
        if (!micVisible || y < micRect.top - dp(6f)) return false
        return if (micOnLeft) x <= micRect.right + dp(6f) else x >= micRect.left - dp(6f)
    }

    @SuppressLint("ClickableViewAccessibility") // Taps are braille dots, not clicks; TalkBack is handled in onHoverEvent.
    override fun onTouchEvent(event: MotionEvent): Boolean {
        handleTouch(event)
        return true
    }

    override fun onHoverEvent(event: MotionEvent): Boolean {
        if (accessibilityManager?.isTouchExplorationEnabled != true || event.pointerCount != 1) {
            return super.onHoverEvent(event)
        }
        val action = when (event.actionMasked) {
            MotionEvent.ACTION_HOVER_ENTER -> MotionEvent.ACTION_DOWN
            MotionEvent.ACTION_HOVER_MOVE -> MotionEvent.ACTION_MOVE
            MotionEvent.ACTION_HOVER_EXIT -> MotionEvent.ACTION_UP
            else -> return true
        }
        val touch = MotionEvent.obtain(event)
        touch.action = action
        handleTouch(touch)
        touch.recycle()
        // Consumed without calling super, so TalkBack does not announce the view on every tap.
        return true
    }

    private fun handleTouch(event: MotionEvent) {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                multiFingerGesture = event.actionMasked == MotionEvent.ACTION_POINTER_DOWN || fingers.isNotEmpty()
                if (!multiFingerGesture) {
                    gestureFingers = 0
                    gestureSwipes.clear()
                } else {
                    // Another finger stops a held swipe, as pressing a key stops a held one.
                    fingers.forEach { _, other -> stopRepeat(other) }
                }
                gestureFingers++
                val index = event.actionIndex
                val id = event.getPointerId(index)
                fingers.get(id)?.let(::cancelTimers)
                val x = event.getX(index)
                val y = event.getY(index)
                val finger = Finger(PointF(x, y), onMic = isOnMic(x, y))
                // A finger joining a touch the long hold has ended is spent too.
                finger.spent = fingers.isNotEmpty() && fingers.valueAt(0).spent
                // A finger on the button neither traces nor opens the options.
                if (!finger.spent && !finger.onMic) {
                    finger.hold = Runnable { startTrace(finger) }.also { postDelayed(it, holdTime) }
                    finger.longHold = Runnable { longHold() }.also { postDelayed(it, LONG_HOLD_MILLIS) }
                }
                fingers.put(id, finger)
                listener?.onFingerDown()
                invalidate()
            }

            MotionEvent.ACTION_MOVE -> {
                var redraw = false
                for (index in 0 until event.pointerCount) {
                    val finger = fingers.get(event.getPointerId(index)) ?: continue
                    if (finger.spent) continue
                    finger.position.set(event.getX(index), event.getY(index))
                    if (!finger.moved && distance(finger.down, finger.position) > touchSlop) {
                        finger.moved = true
                        cancelTimers(finger)
                    }
                    if (finger.tracing) {
                        trace(finger)
                        redraw = true
                    } else {
                        updateRepeat(finger)
                    }
                }
                if (redraw) invalidate()
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val index = event.actionIndex
                val id = event.getPointerId(index)
                val finger = fingers.get(id)
                fingers.remove(id)
                if (finger != null) {
                    cancelTimers(finger)
                    finger.position.set(event.getX(index), event.getY(index))
                    if (!finger.spent) release(finger)
                }
                if (fingers.isEmpty()) {
                    twoFingerSwipe()?.let { listener?.onTwoFingerSwipe(it) }
                    listener?.onAllFingersUp()
                }
                invalidate()
            }

            MotionEvent.ACTION_CANCEL -> {
                clearFingers()
                listener?.onAllFingersUp()
                invalidate()
            }
        }
    }

    private fun release(finger: Finger) {
        if (finger.tracing) {
            // Its zones were reported while it moved; only the one it lifted in may be new.
            trace(finger)
            return
        }
        // Its swipe was held, and reported while the finger stayed down.
        if (finger.repeated) return
        if (!slidFar(finger)) {
            when {
                !finger.onMic -> listener?.onDotTouched(touchAt(finger.down))
                // The button only works on its own, not as part of a several-finger touch.
                !multiFingerGesture -> listener?.onMicTapped()
            }
            return
        }
        val direction = direction(finger)
        when {
            // A finger that slides during a several-finger touch is not a command on its own:
            // the fingers together may be a two-finger swipe, known when the last one lifts.
            multiFingerGesture -> gestureSwipes += direction
            direction != null -> listener?.onSwipe(direction)
        }
    }

    /** It moved far enough to be a swipe, not a tap. */
    private fun slidFar(finger: Finger) = distance(finger.down, finger.position) >= swipeDistance()

    /** Which way it slid, or null when it went neither clearly along nor clearly across. */
    private fun direction(finger: Finger): Swipe? {
        val dx = finger.position.x - finger.down.x
        val dy = finger.position.y - finger.down.y
        return when {
            abs(dx) > abs(dy) * DOMINANT_AXIS -> if (dx > 0) Swipe.RIGHT else Swipe.LEFT
            abs(dy) > abs(dx) * DOMINANT_AXIS -> if (dy > 0) Swipe.DOWN else Swipe.UP
            else -> null
        }
    }

    /**
     * Follows a single finger to the end of a swipe in [repeatingSwipes]. Once it rests there for
     * the hold time, the swipe is reported and then repeats, until the finger lifts or slides back.
     */
    private fun updateRepeat(finger: Finger) {
        val direction = if (slidFar(finger)) direction(finger) else null
        if (multiFingerGesture || direction == null || direction !in repeatingSwipes) {
            stopRepeat(finger)
            return
        }
        if (finger.repeating) return
        // Not waiting yet, or still sliding: the wait starts again from here.
        if (finger.repeat == null || distance(finger.rest, finger.position) > touchSlop) {
            finger.repeat?.let(::removeCallbacks)
            finger.rest.set(finger.position)
            finger.repeat = Runnable { repeatSwipe(finger) }.also { postDelayed(it, holdTime) }
        }
    }

    private fun repeatSwipe(finger: Finger) {
        val direction = direction(finger) ?: return
        finger.repeating = true
        finger.repeated = true
        listener?.onSwipeRepeat(direction)
        // Unless the listener's answer already ended the touch.
        finger.repeat?.let { postDelayed(it, REPEAT_INTERVAL_MILLIS) }
    }

    private fun stopRepeat(finger: Finger) {
        finger.repeat?.let(::removeCallbacks)
        finger.repeat = null
        finger.repeating = false
    }

    /**
     * The direction of the touch that just ended, if it was exactly two fingers that both swiped
     * that way. A finger that touched a dot, traced or was used by the long hold rules it out.
     */
    private fun twoFingerSwipe(): Swipe? {
        if (gestureFingers != 2 || gestureSwipes.size != 2) return null
        val (first, second) = gestureSwipes
        return first.takeIf { it == second }
    }

    /** The finger rested for the hold time: its zone counts now, and it traces from here. */
    private fun startTrace(finger: Finger) {
        finger.hold = null
        finger.tracing = true
        val start = touchAt(finger.down).primary
        finger.traced += start
        listener?.onDotTouched(Touch(start))
        invalidate()
    }

    /** Reports the zone a tracing finger is in, the first time it gets there. */
    private fun trace(finger: Finger) {
        val dot = DotGeometry.tracedDotAt(
            x = finger.position.x - grid.left,
            y = finger.position.y - grid.top,
            width = grid.width(),
            height = grid.height(),
        ) ?: return
        if (dot in finger.traced) return
        finger.traced += dot
        listener?.onDotTouched(Touch(dot))
    }

    /**
     * A finger rested without moving for [LONG_HOLD_MILLIS]. Every finger now on the screen is
     * spent, so the shortcut fires once and its dots are not typed.
     */
    private fun longHold() {
        fingers.forEach { _, finger ->
            cancelTimers(finger)
            finger.spent = true
        }
        listener?.onLongHold()
        invalidate()
    }

    private fun cancelTimers(finger: Finger) {
        finger.hold?.let(::removeCallbacks)
        finger.longHold?.let(::removeCallbacks)
        finger.hold = null
        finger.longHold = null
        stopRepeat(finger)
    }

    private fun clearFingers() {
        fingers.forEach { _, finger -> cancelTimers(finger) }
        fingers.clear()
        gestureFingers = 0
        gestureSwipes.clear()
    }

    override fun onDetachedFromWindow() {
        clearFingers()
        super.onDetachedFromWindow()
    }

    private fun distance(a: PointF, b: PointF) = hypot(b.x - a.x, b.y - a.y)

    private fun touchAt(point: PointF): Touch = DotGeometry.touchAt(
        x = point.x - grid.left,
        y = point.y - grid.top,
        width = grid.width(),
        height = grid.height(),
        tolerance = errorTolerance,
    )

    private fun swipeDistance(): Float = SWIPE_FRACTION * min(grid.width(), grid.height())

    override fun onDraw(canvas: Canvas) {
        if (grid.isEmpty) return
        val columnWidth = grid.width() / 2
        val rowHeight = grid.height() / 3
        val dotRadius = min(columnWidth, rowHeight) * 0.38f
        labelPaint.textSize = min(sp(100f), rowHeight * 0.5f)
        val labelOffset = (labelPaint.descent() + labelPaint.ascent()) / 2

        val pressed = mutableSetOf<Int>()
        // A tracing finger lights the zone it is in now; any other finger, where it went down.
        var micPressed = false
        fingers.forEach { _, finger ->
            when {
                finger.spent -> Unit
                finger.onMic -> micPressed = true
                else -> pressed += touchAt(if (finger.tracing) finger.position else finger.down).primary
            }
        }

        for (column in 0..1) {
            for (row in 0..2) {
                val dot = DotGeometry.dot(column, row)
                zone.set(
                    grid.left + column * columnWidth,
                    grid.top + row * rowHeight,
                    grid.left + (column + 1) * columnWidth,
                    grid.top + (row + 1) * rowHeight,
                )
                val isPressed = dot in pressed
                val isRaised = dot in raisedDots
                if (isPressed) canvas.drawRect(zone, pressedPaint)
                val centerX = zone.centerX()
                val centerY = zone.centerY()
                if (isRaised) {
                    canvas.drawCircle(centerX, centerY, dotRadius, dotPaint)
                } else {
                    // An empty ring round the number; black on a pressed zone, where yellow would not show.
                    ringPaint.color = if (isPressed) backgroundColor else textColor
                    canvas.drawCircle(centerX, centerY, dotRadius - ringPaint.strokeWidth / 2, ringPaint)
                }
                labelPaint.color = if (isPressed || isRaised) backgroundColor else textColor
                canvas.drawText(dot.toString(), centerX, centerY - labelOffset, labelPaint)
            }
        }

        canvas.drawLine(grid.centerX(), grid.top, grid.centerX(), grid.bottom, dividerPaint)
        for (row in 1..2) {
            val y = grid.top + row * rowHeight
            canvas.drawLine(grid.left, y, grid.right, y, dividerPaint)
        }

        if (status.isNotEmpty()) {
            canvas.drawText(status, grid.centerX(), grid.top + statusPaint.textSize * 1.5f, statusPaint)
        }

        if (micVisible) drawMic(canvas, micPressed)
    }

    /** Yellow on black like the rest of the keyboard, turned the other way round while pressed. */
    private fun drawMic(canvas: Canvas, pressed: Boolean) {
        micPaint.style = Paint.Style.FILL
        micPaint.color = if (pressed) textColor else backgroundColor
        canvas.drawPath(micFill, micPaint)
        micPaint.style = Paint.Style.STROKE
        micPaint.strokeWidth = dp(3f)
        micPaint.color = textColor
        canvas.drawPath(micFrame, micPaint)

        val half = (micRect.width() * 0.3f).toInt()
        val cx = micRect.centerX().toInt()
        val cy = micRect.centerY().toInt()
        micIcon.setBounds(cx - half, cy - half, cx + half, cy + half)
        micIcon.setTint(if (pressed) backgroundColor else textColor)
        micIcon.draw(canvas)
    }

    private fun dp(value: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun sp(value: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)

    companion object {
        /** How long a finger must rest without moving to open or close the options menu. */
        const val LONG_HOLD_MILLIS = 6_000L

        /**
         * How often a held swipe repeats. Longer than the 100 ms vibration of a character, so
         * each repeat is felt apart from the next.
         */
        const val REPEAT_INTERVAL_MILLIS = 150L

        /** The shortest a keyboard that is not full screen gets: three rows of 60 dp. */
        const val MIN_HEIGHT_DP = 180f

        /** A swipe is a movement of at least a quarter of the keyboard's shorter side. */
        private const val SWIPE_FRACTION = 0.25f

        /** A swipe must move at least this many times further along its axis than across it. */
        private const val DOMINANT_AXIS = 1.5f
    }
}
