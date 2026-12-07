package com.asb.asbkeyboard.input

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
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

/**
 * The keyboard surface, replacing the deprecated KeyboardView. It fills the screen with the six
 * dot zones and reports touches and swipes; it knows nothing about braille meaning.
 *
 * - Every finger is tracked on its own, so several dots can be touched at once.
 * - A finger counts when it lifts. If it moved less than a swipe, it is a dot touch at the point
 *   where it went down; a single finger that moved far enough in one direction is a swipe.
 * - A finger that rests for the touch-and-hold time traces instead: its zone counts at once, and
 *   so does every zone it slides into afterwards, each once. A quick slide stays a swipe command.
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

        fun onSwipe(direction: Swipe)

        /** A finger rested without moving for [LONG_HOLD_MILLIS]: the options menu shortcut. */
        fun onLongHold()
    }

    enum class Swipe { LEFT, RIGHT, UP, DOWN }

    var listener: Listener? = null

    var errorTolerance = true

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

    private val accessibilityManager = context.getSystemService(AccessibilityManager::class.java)

    /** One finger on the screen. */
    private class Finger(val down: PointF) {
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
    }

    /** The fingers currently on the screen, by pointer id. */
    private val fingers = SparseArray<Finger>()
    private var multiFingerGesture = false

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    /** The system's touch-and-hold delay, which people can lengthen in the accessibility settings. */
    private val holdTime = ViewConfiguration.getLongPressTimeout().toLong()

    /** The part of the view that is not under system bars. */
    private val grid = RectF()
    private val zone = RectF()

    private val textColor = ContextCompat.getColor(context, R.color.keyText)
    private val pressedColor = ContextCompat.getColor(context, R.color.keyboard_pressed)
    private val backgroundColor = ContextCompat.getColor(context, R.color.keyboard_background_color)

    private val pressedPaint = Paint().apply { color = pressedColor }
    private val dividerPaint = Paint().apply {
        color = ContextCompat.getColor(context, R.color.keyboard_divider)
        strokeWidth = dp(2f)
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textColor }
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
        contentDescription = context.getString(R.string.keyboard_description)
        setBackgroundColor(backgroundColor)
        // Keep the zones out from under the status bar, navigation bar and display cutout.
        ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        // Take all the height the input method window offers: the keyboard is full screen.
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val height = when (MeasureSpec.getMode(heightMeasureSpec)) {
            MeasureSpec.UNSPECIFIED -> resources.displayMetrics.heightPixels
            else -> MeasureSpec.getSize(heightMeasureSpec)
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
                val index = event.actionIndex
                val id = event.getPointerId(index)
                fingers.get(id)?.let(::cancelTimers)
                val finger = Finger(PointF(event.getX(index), event.getY(index)))
                // A finger joining a touch the long hold has ended is spent too.
                finger.spent = fingers.isNotEmpty() && fingers.valueAt(0).spent
                if (!finger.spent) {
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
                if (fingers.isEmpty()) listener?.onAllFingersUp()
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
        val dx = finger.position.x - finger.down.x
        val dy = finger.position.y - finger.down.y
        when {
            hypot(dx, dy) < swipeDistance() -> listener?.onDotTouched(touchAt(finger.down))
            // A finger that slides during a multi-finger touch is neither a dot nor a command.
            multiFingerGesture -> Unit
            abs(dx) > abs(dy) * DOMINANT_AXIS -> listener?.onSwipe(if (dx > 0) Swipe.RIGHT else Swipe.LEFT)
            abs(dy) > abs(dx) * DOMINANT_AXIS -> listener?.onSwipe(if (dy > 0) Swipe.DOWN else Swipe.UP)
        }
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
    }

    private fun clearFingers() {
        fingers.forEach { _, finger -> cancelTimers(finger) }
        fingers.clear()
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
        labelPaint.textSize = min(sp(100f), rowHeight * 0.5f)
        val labelOffset = (labelPaint.descent() + labelPaint.ascent()) / 2

        val pressed = mutableSetOf<Int>()
        // A tracing finger lights the zone it is in now; any other finger, where it went down.
        fingers.forEach { _, finger ->
            if (!finger.spent) pressed += touchAt(if (finger.tracing) finger.position else finger.down).primary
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
                if (isRaised) {
                    canvas.drawCircle(zone.centerX(), zone.centerY(), min(columnWidth, rowHeight) * 0.38f, dotPaint)
                }
                labelPaint.color = if (isPressed || isRaised) backgroundColor else textColor
                canvas.drawText(dot.toString(), zone.centerX(), zone.centerY() - labelOffset, labelPaint)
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
    }

    private fun dp(value: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, resources.displayMetrics)

    private fun sp(value: Float) =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.displayMetrics)

    companion object {
        /** How long a finger must rest without moving to open or close the options menu. */
        const val LONG_HOLD_MILLIS = 6_000L

        /** A swipe is a movement of at least a quarter of the keyboard's shorter side. */
        private const val SWIPE_FRACTION = 0.25f

        /** A swipe must move at least this many times further along its axis than across it. */
        private const val DOMINANT_AXIS = 1.5f
    }
}
