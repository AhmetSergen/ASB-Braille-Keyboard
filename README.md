# ASB-Braille-Keyboard

# Description [EN]

Virtual keyboard for Android mobile devices based on Braille writing system for people who has visual problems.

# User Manual [EN]

## Installation

The application is installed on the mobile device with the APK file.<br>
Open "ASB Braille Keyboard" from the app list. Its setup screen has two buttons:<br>
1. "Open keyboard settings": turn on "ASB Braille Keyboard" in the list of keyboards.<br>
2. "Choose keyboard": make it the current keyboard.<br>
The screen shows "Done" next to each step once it is complete, and has a field to try the keyboard.<br>
The "Learn braille characters" button, in the "Lessons (games)" section further down the screen, opens a chart of every character the keyboard knows: letters, Turkish letters, indicators, numbers, punctuation and two-cell symbols, each drawn as a six-dot cell with its dot numbers. TalkBack reads each one, for example "d, dots 1 4 5".<br>
The "Braille practice game (visual)" button under it opens a small game with two modes. "Guess the letter" shows 10 short braille words: mostly single letters, along with capitals, words in capitals, numbers and punctuation, with the indicators they need. Type them in order with a space between words and press "Check". "Guess the braille" shows one letter or punctuation mark at a time: touch its dots, then press "Send". Every answer is marked right or wrong, and wrong answers show the correct one. Both games include ç, ğ, ı, ö, ş and ü when the "Turkish characters" setting is on.<br>
The "Braille practice game (auditory)" button opens a game for blind people. It says a character (a letter, a digit or a symbol) and the player writes it with the braille dots, on a braille surface with the same six zones as the keyboard, so the keyboard does not need to be turned on. The surface is as big as the keyboard: the whole screen, with the game's text written over its top, or the bottom 40% when "Full screen keyboard" is off, with the text above it. A digit needs the number indicator and a two-cell symbol both of its cells, as when typing. The game says whether the answer was right; after a wrong answer it says what was written and asks again. Swipe up to hear the character again, right to skip it, left to hear the answer and its dots (the dots touched so far are dropped, and the character no longer counts as right the first time), down to leave the game. The score counts the characters written right the first time, out of 10.<br>
This can also be done in the device settings: "Language and Input", "On-screen keyboard", "Manage keyboards" (the user interface may differ from device to device).
When any text area is focused, the keyboard can be chosen with the "Choose input method" key (usually in the bottom corner of the screen while a keyboard is open).

## Usage

While the keyboard is in use, the desired text must be specified in accordance with the Braille writing system.<br>
The keyboard divides the phone screen into 6 sections as 3 rows and 2 columns as a full screen.<br>
With the "Full screen keyboard" switch on the setup screen turned off, the keyboard takes only the bottom 40% of the screen, so the app being typed in stays visible above it.<br>
These sections are represented by the numbers 1, 2, 3 from top left to bottom left and 4, 5, 6 from top right to bottom right, as in the Braille writing system.<br>
The process of specifying the Braille sign of the character to be typed on the keyboard is called "portrayal".<br>
In order to make a portray on the keyboard, the areas on the screen must be touched one by one, corresponding to the raised dots in the Braille sign of the character to be used within a certain period of time.<br>
It doesn't matter in what order the raised dots of the character to be used are touched on the screen. Several dots can also be touched at the same time with several fingers.<br>
A character can also be traced: rest a finger on one of its dots for a moment (the system's touch-and-hold time; the keyboard gives a short vibration), then slide it through its other dots and lift it. Every section the finger enters counts as touched, once, even if it passes over a section again. For example, rest on 1, slide to 2, back over 1, on to 4 and lift: dots 1, 2 and 4 give "f". A quick slide without the rest is a swipe command instead (see below). Taps and tracing can be mixed in the same character.<br>
These points do not need to be touched with perfect accuracy. A touch near the border between two sections is uncertain: if a section is touched twice and one of those touches was near a border, the keyboard assumes the neighbouring dot was meant too. (This "error tolerance" can be turned off on the setup screen.)<br>
When all fingers are lifted, the keyboard timer starts counting down from a specified time, and every new touch starts it again. (This time can be changed in the options.)<br>
Until this timer expires, all the touched points will belong to the same braille character.<br>
When the timer expires, the keyboard types the character and gives voice and vibration feedback for it. (Voice and vibration feedback can be turned off in the options.)<br>
Characters that the keyboard does not know are not typed; the keyboard vibrates three short times and says "Unknown".<br>

### Indicators

As in the Braille writing system, some characters need an indicator before them:<br>
Capital letter: dot 6 before the letter. Dot 6 twice: the whole word is in capitals, until the next space or Enter.<br>
Numbers: dots 3456. The following characters are digits until a space, Enter, a character that is not a digit, or the letter indicator (dots 56). Comma (2) and period (256) keep the number mode.<br>
Symbols that take two cells: 5 then 126 is "(", 5 then 345 is ")", 456 then 34 is "/", 456 then 16 is "\", 3 then 2356 is a quotation mark. Dot 3 alone is the apostrophe.<br>

### Swipe commands

While the keyboard is open on the screen, different commands can be given by swipe gestures in 4 different directions:<br>
Swipe up for Enter. In fields with their own action (search, send, done...), that action is performed. The next letter after Enter is a capital.<br>
Swipe right for space.<br>
Swipe left to delete. If a character is still being portrayed, it is cancelled instead. The deleted character is spoken.<br>
Swipe left and keep your finger down at the end of the swipe to go on deleting, one character at a time, like holding down a Delete key. Lift your finger, or slide it back, to stop. The characters are not spoken one by one: when you lift your finger, the keyboard says "Deleted".<br>
Swipe left with two fingers together to delete the whole word before the cursor, with any spaces after it. A line break right before the cursor is deleted on its own. The keyboard says "Deleted" and gives one long vibration.<br>
Swipe down to close (hide) the keyboard.<br>
Any character still being portrayed is typed before the space, Enter or close command.<br>
Keyboard gives feedback with voice and vibration with each command.<br>

### Voice typing

The microphone button in a bottom corner starts the phone's voice typing (for example Google voice typing), as on other keyboards. When you stop speaking, the phone switches back to the braille keyboard.<br>
Only a tap that stays on the button counts: a swipe that starts there is still a swipe, and the button does nothing as part of a touch with several fingers.<br>
The button is hidden in password fields, so a password is never said out loud. It can be turned off with the "Microphone button" switch on the setup screen.<br>
The setup screen also chooses its corner: bottom right, over part of dot 6 (the default), or bottom left, over part of dot 3.<br>
If no voice typing is turned on in the phone's keyboard settings, the keyboard says "Voice typing is not turned on".<br>

### Options

In order to enter the options screen of the keyboard, a braille sign containing all the raised points (123456) must be entered.<br>
If that is hard, the options screen also opens when one finger is held still on the screen for 6 seconds. The dots of that touch are not typed. Holding for 6 seconds again closes it, like 123456.<br>
When the options screen is open, the keyboard gives feedback with voice and vibration.<br>
After "Options menu on", the keyboard says what each dot does and what it is set to now, for example "Dot 1: vibration, on", and how to close the menu. Any touch on the keyboard stops it at once. It is spoken even when voice feedback is off, since it tells how to turn it back on.<br>
While in the options screen, sound and vibration can be turned on and off, and the writing delay can be adjusted. <br>
Section number 4 turns voice feedback on or off (each touch switches it).<br>
Section number 1 turns vibration on or off (each touch switches it).<br>
Section number 3 turns the Turkish characters on or off (each touch switches it).<br>
Section number 2 reduces writing delay (to portrayal faster).<br>
Section number 5 increases the writing delay (to portrayal slowly).<br>
Section number 6 shows or hides the microphone button (each touch switches it). When the button is in the bottom right corner, touch dot 6 outside the button itself: a tap on the button starts voice typing.<br>
The keyboard says the new state, for example "Vibration off".<br>
In order to exit the options screen of the keyboard, a braille sign containing all the raised points (123456) must be entered.<br>
When the options screen is closed, the keyboard gives feedback with voice and vibration.<br>
The options are saved and kept when the phone restarts. They can also be changed on the setup screen, where "Reset to defaults" puts every setting back as it was when the keyboard was installed.<br>

### Passwords, languages and TalkBack

In password fields, typed characters are never spoken, so people nearby cannot hear the password. If vibration is on, it still confirms every character.<br>
The keyboard has English and Turkish braille. The language chooses the voice and how capitals are made (in Turkish, i becomes İ). The Turkish characters ç, ğ, ı, ö, ş and ü come with the "Turkish characters" setting, in either language: it is a switch on the setup screen, and dot 3 in the options. It is on at first when the phone is in Turkish. Turn on the languages you need in the keyboard's settings in the device settings, and switch between them with the system's keyboard switcher, as with any other keyboard.<br>
The keyboard works with TalkBack: the dots are registered when the finger is lifted.<br>

## Building

The project is written in Kotlin. It needs Android Studio, or JDK 17 or newer with the Android SDK.<br>
`./gradlew assembleDebug` builds the APK and `./gradlew testDebugUnitTest` runs the unit tests.

# Açıklama [TR]

Görme sorunu yaşayan insanlar için geliştirilmiş, Android mobil cihazlarda kullanılabilen, Braille yazı sistemi tabanlı ekran klavyesi.

## ÖNSÖZ

Dünya üzerinde 1 milyardan fazla engelli birey yaşamaktadır (ey-der)[1], ve hayatın belirli noktalarında zorluk çekmektedirler.<br>
ASB Braille Klavyesi, Braille yazma sistemi ilkelerini kullanarak görme engelli insanların mobil cihazlarda yazılı mesaj girdisi yapma ihtiyaçlarını bir nebze olsun gidermeyi amaçlayan, görme yetisini tamamen veya kısmen yitirmiş bireylerin rahatca kullanabilceği bir sanal klavye uygulamasıdır.<br>
Bu raporda görme engelli bireylerin sorunları ve hayatta karşılaşabildikleri zorluklar tanımlanmış, braille alfabesi ve kuralları tanıtılmış, 
sanal klavyenin ne olduğu ve bahsi geçen ASB Braille klavyesinin nasıl çalıştığı teknik detaylarla açıklanmıştır.<br>
Bu projeye teşvik ve desteklerinden dolayı sayın Prof. Dr. Ali Boyacı öğretmenime teşekkürlerimi sunarım.<br>

## İÇİNDEKİLER

<ul>
  <li>ÖZET</li>
  <li>1. GİRİŞ</li>
    <ul>
      <li>1.1 Mobil Cihazlarda Sanal Klavye Hakkında</li>
      <li>1.2 Görme Engelli İnsanlar Hakkında</li>     
        <ul>
          <li>1.2.1 Görme Engelli İnsanların Hayatta Karşılaştıkları Zorluklar</li> 
        </ul>    
      <li>1.3 Braille Alfabesi Hakkında</li>
        <ul>
          <li>1.3.1 Louis Braille</li>
          <li>1.3.2 Braille Alfabesi Hakkında</li>
          <li>1.3.3 Braille Alfabesi Kullanım Alanları</li>
        </ul>  
      <li>1.4 Neden Sesli Komut Yerine Sanal Klavye Tercih Edilebilir?</li>
      <li>1.5 ASB Braille Klavyesi Hakkında</li>
        <ul>
          <li>1.5.1 Braille Alfabesinin Sanal Klavyeye Uyarlanması</li>
          <li>1.5.2 ASB Braille Klavyesinin Cihaza Kurulumu</li>
          <li>1.5.3 ASB Braille Klavyesinin Kullanımı</li>
            <ul>
              <li>1.5.3.1 Yazılacak Karakterin Dokunmatik Ekranda "Betimlenmesi"</li>
              <li>1.5.3.2 Belirteç Kullanımı</li>
              <li>1.5.3.3 Ayarlar</li>
            </ul>        
        </ul>
      </ul>
      <li>2. METOT VE MATERYAL</li>
        <ul>
          <li>2.1 Android İşletim Sistemi Hakkında</li>
          <li>2.2 Yazılım Ortamı ve Kullanılan Araçlar Hakkında</li>
            <ul>
              <li>2.2.1 Java ve Kotlin Dilleri Hakkında</li>
              <li>2.2.2 Android Studio Hakkında</li>
              <li>2.2.3 Input Method Editor</li>
            </ul>         
          <li>2.3 Klavye Algoritması ve Çalışma Prensibi</li>
            <ul>
              <li>2.3.1 Karakter Betimlemesinin Algılanması</li>
              <li>2.3.2 Karakter Betimlemesinin İşlenmesi</li>
              <li>2.3.3 Yapılacak Girdinin Kararlaştırılması ve Girdinin Tamamlanması</li>
            </ul>
        </ul>
      <li>3. SONUÇLAR VE DEĞERLENDİRME</li>
      <li>LİSANS</li>
      <li>KAYNAKLAR</li>
</ul>


## ÖZET

ASB Braille klavyesi, görme engelli bireylerin dokunmatik ekranlı mobil cihazlarda yazı girişi yapılabilen herhangi bir yazı alanında (Text Area) yazılı mesaj girdisi yapma ihtiyaçlarını kolaylaştırmayı amaçlamaktadır. 
Mobil cihazın varsayılan klavyesinin kullanıldığı her yazı alanında kullanılabilir olan bu klavye görme engeli bulunmayan insanlar için tasarlanmış geleneksel sanal klavye modeli, görme engelli bireyler için kullanılması oldukça güç bir modeldir. 
ASB Braille Klavyesi oluşturulurken görme engelli bir bireyin ihtiyaçları doğrultusunda rahatça kullanabileceği şekilde tasarlanmıştır. 
İstenilen karakterin ekrana aktarılması için Braille alfabesi kurallarından yararlanılır. 
Braille alfabesi, Fransız eğitimci ve kaşif olan Louis Braille tarafından 19.yy'da geliştirilmiştir (Wikipedia,2020)[2]. 
Braille alfabesi ile her bir yazım karakteri (harf, sayı, noktalama işaretleri...), 3 satır ve 2 sütundan oluşan bir düzende sıralanmış 6 adet noktanın işaretlenmesi (kabartılması) ya da işaretlenmemesi (kabartılmaması) durumları ile temsil edilir.
Kullanıcı mobil cihazda bir yazma alanı ile etkileşime girdiğinde sanal klavye olarak açılacak ASB Braille klavyesi ile, yazmak istediği karakterin braille kodunu ekrana dokunarak belirtir.
Telefon ekranı, seçilebilir 6 noktadan oluşan boş bir braille kodu olarak düşünülürse, yazılmak istenilen karakterin braille kodunda kullanılan noktaların konumlarına basılır ve ekrana sanal braille kodu betimlemesi yapılır. 
Her karakter için en az 1 dokunuş gereklidir ve en fazla 6 dokunuş yapılabilir. 
Karakterin sanal betimlemesi yapıldıktan sonra, ekrana dokunulmadan geçen ve kişiye göre ayarlanabilen belirli bir zaman aralığı geçtikten sonra, betimlenen karakter klavye algoritması tarafından belirlenir ve yazı girdisi yapılmak istenilen alana istenilen karakterin girdisi yapılmış olur. 
Klavye aynı zamanda yazım sırasında titreşimli, girdi yapıldıktan sonra titreşimli ve sesli olmak üzere geri bildirimler uygular. 

## GİRİŞ

### 1.1 Mobil Cihazlarda Sanal Klavye Hakkında

Mobil cihazlarda yazı girdisi yapabileceğimiz alanlar (text area) ile etkileşime girdiğimizde, işletim sistemine tanımlı olan ve seçili olan klavye ekrana gelir ve girdi işlemi bu sanal klavye aracılığı ile yapılır. 
Sanal klavyenin desteği ile kullanıcının açık ve anlaşılır bir şekilde ekrana girdi yapmak istediği yazı karakterinin seçilmesi sağlanır. 
Bu sayede cihaz, seçilen karakteri yazı alanına bastırabilir.
Geleneksel sanal klavyeler genel kullanıcıya hitap etmek amacıyla, fiziksel yazı klavyesi baz alınarak dokunmatik ekranda kullanılması amaçlanarak sanal ortama uyarlanmıştır ve mecburen herhangi bir engeli bulunan kullanıcılara fazla kolaylık sağlayamaz.
ASB Braille klavyesi, görme engelli bireylere uygun bir sanal klavye ihtiyacına yönelik geliştirilmiştir.

### 1.2 Görme Engelli İnsanlar Hakkında

Her insanın bir engelli adayı olduğu dünyamızda doğuştan ya da sonradan vücudundaki bir fonksiyonu yitiren bireyler mevcut. 
Bu bireyler arasında, görüşünde kısmen ya da tamamen bozukluk olan, görme yetisini kısmen ya da tamamen yitirmiş kişilere görme engelli denmektedir. 
Bir bireyin görüş bozukluğu Dünya Sağlık Örgütü (WHO) tarafından, ışık şiddetinin gözde algılanma oranına göre farklı derecelerde şu şekilde kategorize edilmiştir (Maberley DA ve diğerleri ,2006)[3] ;
20/30-20/60 oranda ışık algısı : Hafif derecede görüş kaybı.
20/70-20/160 oranda ışık algısı : Orta derecede görüş kaybı.
20/200-20/400 oranda ışık algısı : Şiddetli derecede görüş kaybı.
20/500-20/1000 oranda ışık algısı : Çok şiddetli derecede görüş kaybı.
20/1000 üzeri oranda ışık algısı : Neredeyse tamamen görüş kaybı.
0 ışık algısı : Tamamen görüş kaybı.

Görme sorunları sonradan çevresel etkenlerle oluşabileceği gibi, kalıtsal yollarla da aktarılabilir. 
Görme sorunlarının en büyük iki sebebi; miyop ve hipermetrop olarak adlandırılan göz merceğindeki kırılma sorunları (%42 ihtimalle) ve katarakt (%33 ihtimalle) olarak kaydedilmiştir (WHO,2012)[4].  
Bu sorunlar kısmi görüş kaybına neden olabildiği gibi, durumun şiddetlenmesi ile tamamen görüş kaybına da neden olabilir. 
Tamamen görüş kaybına uğrayan insanların %51’i katarakt sebebiyle görüşlerini kaybetmişlerdir (WHO,2012)[5]. 
2012 yılında dünya üzerinde yaşayan insanların %0,58’inin tamamen görme engelli olduğu kaydedilmiştir (WHO,2012)[6]. 
Şiddetli görme engelli bireylerin çevrelerindeki engellerden önceden haberdar olmak için temel olarak engelli bastonlarından ya da kılavuz köpeklerden yararlanabilmektedirler.

### 1.2.1 Görme Engelli İnsanların Hayatta Karşılaştıkları Zorluklar

Görme engelli bireyler hayatın her noktasında, genel insan yaşamına uygun tasarlanmış tasarımlar sebebiyle zorluk çekebilirler ve bazı durumlarda başka bir yardımcıya ihtiyaç duyabilir. 
Görme engelli bir birey dışarı çıktığında karşılaşacağı en temel sorunlardan biri, çevresindeki engelleri ve tehlikeleri görememesidir. 
Görme engelli bireylerin çoğu görme engelli bastonu veya kılavuz köpeklerden yardım almaktadırlar. 
Böylece çevredeki engel ve tehlikelerden bir nebze de olsa kaçınabilirler. 
Bu engeller; yol üzerinde bulunan kaldırım veya yol bozukluklarından kaynaklı çıkıntılar, duvar veya bunun gibi yolu kesen büyük objeler, diğer insanlar, yolda seyir eden araçlar olabilir. 
Tehlike teşkil eden durumlar dışında, görme engelli kişiler ihtiyaç durumunda hayatın imkanlarını kullanmakta zorluk çekebilirler. 
Toplum tarafından sunulan imkanlar engelli bireyler de gözetilerek tasarlanmadıysa bu durum yaşanan sorunu daha da büyük hale getirir. 
Bu sorunlar var olduğundan beri, bu sorunlara çözüm bulmak isteyenler insanlar da mevcuttur. 
Kamu alanlarında engelli bireylerin konfor ve güvenliği gözetilerek tasarlanan görme engelli şeritleri, braille kabartması içeren açıklamalar, sesli geri bildirimlere rastlamak mümkündür. 
Bu tasarımlar engelli bireylerin hayatta karşılaştıkları zorlukları bir nebze de olsa azaltmak amacıyla yapılmıştır.

### 1.3 Braille Alfabesi Hakkında

### 1.3.1 Louis Braille 

Louis Braille 4 Ocak 1809 tarihinde Fransa’da Coupvray kasabasında doğmuştur. 
Babası saraç olarak çalışan Louis, küçükken babasının atölyesinde oyun oynayarak vakit geçirirken, bir deri parçasına iğne batırmaya çalışırken iğnenin kayması ve gözüne batmasıyla bir gözünü kaybetmiştir. 
Yaralanan gözün enfeksiyon kapmasıyla ve diğer göze enfeksiyonun sıçramasıyla Louis Braille iki gözünü de 5 yaşında iken kaybeder. 
Louis, daha sonra Fransız ordusunda görev alan Captain Charles Barbier’ın icat ettiği Barbier alfabesini öğrenir. 
Bu iletişim yöntemi askeriyede gece yazışı olarak adlandırılırdı ve askerlerin ışığa ihtiyaç duymadan iletişim kurmasını sağlamayı amaçlıyordu. 
Barbier’ın geliştirdiği sistem daha sonra Louis’in geliştireceği Braille alfabesine göre oldukça karışıktı. 
Bu karışıklığı basite indirgemek için Louis, her bir karakterin 12 nokta ile temsil edildiği Barbier alfabesini geliştirerek her karakterin 6 nokta ile temsil edilebildiği Braille alfabesi sistemini geliştirdi. 
Bugün bile olduğu gibi değişmeden kullanılan Braille alfabesini icat ettiğinde Louis 15 yaşındaydı. 
Daha sonra 1829 tarihinde kendi alfabe sistemini, sonradan eklediği matematik ve müzik sembolleri ile birlikte yayınladı. 
40 yaşında solunum rahatsızlığı sebebiyle geri döndüğü Coupvray kasabasında 1852 yılında vefat etti. 
Ölümünden sonra, geliştirmiş olduğu alfabe sistemi dünya çapında kabul gördü ve bir standart haline geldi. (Royalblind)[7].

### 1.3.2 Braille Alfabesi Kuralları

Braille alfabesi kullanılacağı yüzeylerde kolay anlaşılması ve verimli olması için, belirtilmek istenen karakter 6 farklı noktanın her birinin kabartılması ya da kabartılmaması durumlarının çeşitliliğinden yararlanılarak belirtilir. 
6 noktadan her birinin kabartılması ya da kabartılmaması durumu bize 2^6 = 64 farklı karakteri ayrı ayrı belirtebilmemize olanak sağlar (PharmaBraille)[8].

<img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/braille-alphabet-and-braille-numbers.png" width="100%" alt="test1">

Tüm braille karakterlerini sayısal bir braille kodu ile belirtmek için, bir braille karakterinde kullanılan noktalar sol üstten sol alta ve sağ üstten sağ alta sıralı şekilde 1’den 6 ‘ya kadar numaralandırılır.

<img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/brailleNumber.jpg" alt="test1">

Yalnızca kabartılmış (işaretlenmiş) noktalara ait numaraların küçükten büyüğe sıralanması ile oluşan rakamsal kod, braille karakterini görsel olmadan belirtmekte kullanılır. 
İlerleyen bölümlerde bu yöntem kullanılacaktır.

<img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/example.png" alt="test1">

Braille alfabesinde dünya çapında genel olarak kullanılan karakterlerin dışında Türkçe karakterler, noktalama işaretleri ve bazı özel karakterler de mevcuttur. 
Braille alfabesinde bazı durumlarda sıradaki kullanılacak olan karakter ya da karakterlerin nasıl yorumlanacağını belirten belirteçler (indicators) kullanılır. 
Mesela bir sonraki tekil karakterin büyük harf olmasını belirtmek için tekil büyük harf belirteci kullanılır (Braille kodu=6). 
Sonraki boşluğa ya da yeni satıra kadar olan tüm karakterlerin büyük harf olacağını belirtmek için çift büyük harf belirteci kullanılır. 
Yani bir büyük harf belirteci kullanıldıktan sonra bir kere daha büyük harf belirteci kullanılırsa bu, bir sonraki boşluk veya satır başına kadar tüm harflerin büyük harf olacağı anlamına gelir. 
Harf karakterlerini rakamlardan ayırmak için rakam belirteci kullanılır (Braille kodu=3456). 
Rakam belirtecinden sonra bir boşluk ya da satır başına kadar kullanılan tüm kodlar harf olarak yorumlanır. 
Boşluk veya satır başından önce harf kullanımına geçmek için harf belirteci kullanılır (Braille kodu=56).

<img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/asbOrnek.png" width="100%" alt="test1">

Bazı semboller ve özel karakterler de kullanılmadan önce belirtece ihtiyaç duyabilir. 
Mesela “(” işaretini kullanmak için Braille kodu 5 olan bir belirteç kullanılır ve ardından Braille kodu 126 olan bir kod kullanılır. 
“)” işareti için ise aynı belirteçten sonra 345 kodu kullanılır.

### 1.3.3 Braille Alfabesi Kullanım Alanları

Braille alfabesi insanların yazı ile etkileşime girmek istedikleri her yerde görme engelli bireylere kolaylık sağlamak amacıyla kullanılabilir. 
Braille alfabesi kullanılarak kabartılan yüzeylere sahip kaynaklar sayesinde görme engelli bireyler kitap, dergi ve makale gibi yazılı kaynaklara erişip okuyabilir. 
Kabartma yöntemini bir kağıda uygulamayı mümkün kılarak braille alfabesi ile yazı yazma olanağı sağlayan araçlar da vardır. 
Braille alfabesinin kullanımı için geliştirilen özel donanımlar, elektronik cihazlar da mevcuttur. 
Yüzeyindeki kabarıklıkları kontrol ederek yazı okumayı sağlayan ve mobil cihazlarla uyumlu çalışan elektronik yardımcı cihazlar da vardır.
Günlük sosyal hayatta en genel kullanım şekli, yazılı bilgi bulunduran bir yüzeye görme engelliler için braille alfabesine uygun şekilde kabartmasıdır. 
Bu şekilde aynı bilgilendirmeden görme engelli bireyler de faydalanabilir. 
Günlük hayatta bu yöntem en çok asansör düğmelerinde, trafik ışığı düğmelerinde ve bazı tabela ve işaretlerde karşımıza çıkar.

### 1.4 Neden Sesli Komut Yerine Sanal Klavye Tercih Edilebilir?

Görme engelli bireyler için kolay yazı girdisi ve komut bildirimi sağlayabilen bir yöntem olarak sesli komut kullanmak, bir çok mobil cihazda mümkün. Ancak kullanıcı özel bazı durumlar dahilinde sesli komut yerine kullanımı daha zahmetli olan ve braille alfabesini bilmeyi gerektiren bir braille sanal klavyeyi sesli komut yerine kullanmayı tercih edebilir.
Kullanıcının sesli komut yerine sanal klavyeyi tercih edebileceği bazı durumlar şunlardır;
Görme engelli bir kullanıcının aynı zamanda konuşma engeline de sahip olması.
Kullanıcının, sesli komutun anlaşılamayacağı gürültülü bir ortamda bulunması.
Çevredeki diğer bireyler tarafından duyulmasını istemeyeceği özel bir mesajın yazılmak istenmesi.
Kullanıcının sessiz veya ses çıkarmak istemeyeceği bir ortamda bulunması.
Yazılı girdinin, bir şifre gibi başka insanların duyduğunda güvenlik sorunları oluşturabilecek bir bilgi olması.
Yazılmak istenen bilginin, sesli komut tarafından doğru algılanamayacak bir yazı olması.
Geçici olarak farklı bir dilde yazım yapılacak ise, cihazın diline göre ayarlanmış sesli komut sisteminin bunu doğru çevirmede sorun yaşayabilecek olması.

### 1.5 ASB Braille Klavyesi Hakkında

ASB Braille klavyesi, görme engelli bireyler için Braille alfabesinin olanaklarından faydalanarak mobil cihazlarda yazı girdisi yapmaya olanak sağlıyor. 
Bu klavyeyi kullanabilmek için Braille alfabesini bilmek yeterli olacaktır.

### 1.5.1 Braille Alfabesinin Sanal Klavyeye Uyarlanması

6 noktalı Braille alfabesinin mobil cihazlarda sanal klavye ile kullanımı için, klavye ile etkileşime girildiğinde cihaz ekranını tamamen kaplayan sanal klavye açılır ve cihazın dokunmatik yüzeyinin boş bir braille karakteri olduğu varsayılır. 
Kullanıcı bir yazı karakterini klavyeye betimlemek için braille alfabesinde o karakterin noktalarının bulunduğu konumlara dokunmatik ekranın sınırları içerisinde birer kere basması yeterli olacaktır. 
ASB Braille klavyesi temel olarak bu yöntemi baz alır.

### 1.5.2 ASB Braille Klavyesinin Cihaza Kurulumu

Klavyeyi Android işletim sistemli bir mobil cihaza kurmak için ilk olarak uygulamanın APK kurulum dosyası çalıştırılmalıdır. 
Sanal klavye cihaza kurulduktan sonra cihazın ayarlar menüsünden sanal klavye yönetimi bölümünde bu klavyenin etkinleştirilmesi gereklidir. 
Daha sonra ayarlar menüsünden varsayılan klavye olarak veya cihazla bir yazı alanı ile etkileşime girildiğinde klavye ile birlikte sağ alt kısımda çıkan klavye seçim menüsünden kullanılacak klavye olarak ASB Braille Klavyesi seçilerek kullanılabilir.

### 1.5.3 ASB Braille Klavyesinin Kullanımı

### 1.5.3.1 Yazılacak Karakterin Dokunmatik Ekranda “Betimlenmesi”

Yazılmak istenen karakterin dokunmatik ekran ve sanal klavye aracılığı ile cihaza aktarılmasına betimleme işlemi dersek, istenilen karakter betimlenirken, o karakterin braille kodunda bulunan noktaların konumları cihazın dokunmatik ekranına iz düşürülerek bu noktalara bir kere tıklanır. 
Sanal klavye, konumlama işleminde mükemmel bir tutarlılık gerektirmeyecek şekilde tasarlanmıştır. 
Belirli bir düzeye kadar hata tolere edilebilir. Her bir dokunuştan sonra klavye, kısa bir titreşim ile ekrana dokunulduğunu belirtecektir. 
Dokunuşlar arasında belirli bir gecikme süresi vardır ve her dokunuşta bu süre sıfırlanır. 
Bu gecikme süresi aşılırsa, bu süre aşılana kadar dokunulan her bir nokta kaydedilir ve bu noktaların benzediği Braille karakteri girdi olarak kabul edilir, bir uzun titreşim ve girilen karakterin seslendirilmesi ile geri bildirim yapılır.
Örneğin klavye açıldığında ekranın sol üst kısmına bir kere basılıp bırakılırsa, gecikme süresi dolduktan sonra ekrana “a” karakteri girilecektir. 
Büyük harf ve rakamlar için kullanılan belirteçler de braille alfabesinde nasıl kullanılıyorsa bu klavyede de aynı şekilde kullanılacaklardır. 
Boşluk işlemi için klavye açıkken ekran sağa, silme işlemi için sola, giriş (enter) işlemi için yukarı, klavyeyi kapatmak (gizlemek) için aşağı kaydırılmalıdır. 

### 1.5.3.2 Belirteç Kullanımı

Klavyede büyük harf, numara ve özel karakter belirteçlerini kullanmak için, yazılacak karakterlerden önce kullanılmak istenen belirtecin braille kodu betimlenir. 
Belirteçlerin çalışma prensibi ve ömrü normal braille alfabesindeki ile aynıdır. 
Yani tekli büyük harf belirteci, bir harf büyük yazıldıktan sonra etkisiz hale gelir. 
Bütün kelimeyi büyük harf yazmaya yarayan çift büyük harf belirtecinin kullanılması, bir sonraki boşluğa veya satır başına kadar etkili olur. 
Numara belirteçi de aynı şekilde boşluk veya satır başı olana kadar etkisini devam ettirir. 
Bunlardan önce dilendiğinde harf belirteci ile harf yazmaya devam edilebilir. 
Özel karakterler için de durum aynıdır. İstenilen özel karakter betimlenmeden önce belirteçi betimlenir.

### 1.5.3.3 Ayarlar

Sanal klavyenin yazma gecikme süresini, ses ve titreşim ayarlarını yapılandırmak için ayarlar menüsüne girilebilir. 
Ayarlar menüsüne geçmek için, braille kodu 123456 olan ve tüm noktaların kullanıldığı braille karakteri yazılır. 
Ayarlar menüsüne geçildiği sesli bir geri bildirim ile bildirilir. Burada her bir nokta bir ayar seçeneğini temsil eder. 
1 numaralı nokta sesli geri bildirimleri kapatır.
4 numaralı nokta sesli geri bildirimleri açar.
2 numaralı nokta yazma gecikmesini azaltır (betimlenen karakter daha hızlı girilir).
5 numaralı nokta yazma gecikmesini arttırır (betimlenen karakter daha yavaş girilir).
3 numaralı nokta titreşimleri kapatır.
6 numaralı nokta titreşimleri açar.
Ayarlar menüsünden çıkılmak istendiğinde, giriş için kullanılan 123456 braille kodunun yazılması yeterlidir. 

## 2. METOT VE MATERYAL

### 2.1 Android İşletim Sistemi Hakkında

Android, mobil cihazlar için geliştirilen ve linux çekirdeğinin ve diğer açık kaynak yazılımların değiştirilmesiyle elde edilen, dokunmatik ekran desteği sunan bir mobil işletim sistemidir. 
“Open Handset Allience” adı ile bilinen bir geliştiriciler topluluğu tarafından, başlıca Google destekleriyle geliştirilmiştir ve ilk android mobil telefon 2008 yılında piyasaya sürülmüştür (Wikipedia,2020)[10]. 
Ücretsiz ve açık kaynak olan bu sistem (içinde yüklü gelen harici servis ve uygulamalar var ise bunlar hariç) Apache lisansına sahiptir. 
Bu lisans sayesinde her kullanıcı, bu lisansa sahip her ürünü kullanabilir, değiştirebilir ve istediği gibi dağıtabilir (New Media Rights,2015)[11]. 

### 2.2 Yazılım Ortamı ve Kullanılan Araçlar Hakkında

### 2.2.1 Java ve Kotlin Dilleri Hakkında

Uygulamanın yazılım geliştirme kısmında kullanılan dil, tasarım için kullanılan XML dışında Java dili olmuştur.
Java dili, Sun Microsystems tarafından ilk olarak 1995 yılında geliştirilen, obje ve sınıf tabanlı genel amaçlı bir programlama dilidir. 
Java dili ile yazılan yazılım, Java yazılım platformunun kurulu olduğu her cihazda  çalıştırılabilir. 
Android işletin sisteminin geliştirilmesinde büyük ölçüde kullanılmıştır (Wikipedia,2020)[12]. 

2.0 sürümünde uygulama, Google'ın Android için önerdiği Kotlin diliyle yeniden yazılmıştır.
Kotlin, JetBrains tarafından geliştirilen ve Java ile birlikte çalışabilen modern bir programlama dilidir.
Null güvenliği ve eş yordamlar (coroutines) sayesinde klavyenin kodu daha kısa ve daha güvenli hale gelmiştir.

### 2.2.2 Android Studio Hakkında

Uygulamanın geliştirildiği tek ortam olan Android Studio, Android işletim sistemi için uygulama ve servis geliştirmeye yarayan bir uygulama geliştirme ortamıdır.

### 2.2.3 Input Method Editor

Android cihazlarda yazı girişini kontrol etmeye yarayan bir çatıdır (framework). Klavye servisi geliştirilirken yazılımın temelini oluşturur. 
Bu yapı sayesinde kullanıcının girdi yapmak istediği karakter anlaşılır ve cihazda o karakterin girdisi yapılır.

### 2.3 Klavye Algoritması ve Çalışma Prensibi

### 2.3.1 Karakter Betimlemesinin Algılanması

Uygulama ön yüzünde betimlenen karakterin doğru şekilde algılanması ve hataların kapatılabileceği bir zemin hazırlanması amacıyla özel olarak konumlandırılmış 28 farklı düğmeden oluşur.
(2.0 sürümünde bu düğmeler yerine, dokunulan noktanın konumundan hesaplanan ve aynı oranlara sahip kesin ve olası bölgeler kullanılır. Böylece bu düzen her ekran boyutunda çalışır; algoritma aynıdır.)

<img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/buttons1.png" width="30%" alt="test1"> <img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/buttons2.png" width="30%" alt="test1"> <img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/buttons3.png" width="30%" alt="test1">

Bu düğmeler yeşil renk ile gösterilen “Kesin doğruluk” ve sarı renk ile gösterilen “Olası doğruluk” olarak iki kategoriye ayrılmıştır. 
Braille karakterinde noktaların olması gereken konumlarına asıl yakın ve büyük olan düğmeler “Kesin doğruluk” düğmelerdir. 
Bu düğmelere basıldığında kullanıcının bastığı noktada hata yapmadığı varsayılarak kesinlikle dokunulan konumda bir nokta olması gerektiği anlamı çıkartılır. 
Kesin doğruluklu düğmelerin etrafını saran ve farklı Kesin doğruluklu düğmeleri arasında ayraç sayılabilen “Olası doğruluk” düğmelerine basıldığında, kullanıcının bastığı noktada olası bir biçimde hata olabileceği düşünülür. 
Yani bir kullanıcı 1 numaralı düğmeye basmak yerine 4 numaralı düğmeye yakın basmış olabilir.
Her düğme, basıldığında kullanıcının kaç numaralı braille noktasına basmak istemiş olabileceğinin bilgisini tutan bir değer taşır. 
“Kesin doğruluk” kategorisinde olan düğmelere basıldığında, hata yapılmadığı varsayılacağı için bu düğmeler yalnızca ait oldukları noktanın numarasını taşır. 
Örneğin sol üstteki düğme 1 numaralı braille noktasına yakın olan kesin bir düğme olduğu için yalnızca “1” değerini taşır. 
Bu düğmenin bir sağında bulunan düğme “Olası doğruluk” bir düğmedir. 
Ve bu düğmeye basıldığında öncelikli olarak 1 numaralı noktaya, ikincik olarak 4 numaralı noktaya basılmak istendiği anlamı çıkartılır. 
Bu nedenle bu düğme “14” değerini taşır. “Olası doğruluk” kategorisinde olan düğmelerin taşıdıkları değerlerin soldaki rakamı her zaman öncelikli olan değerdir ve büyük ihtimalle kullanıcının dokunmak istediği braille noktasının numarasıdır. 
Sağdaki diğer rakam ise bir hata durumunda kullanıcının dokunmak istemiş olabileceği bir diğer braille noktasının numarasıdır.

<img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/buttons4.png" height="500px" alt="test1">

Kullanıcı girmek istediği karakterin braille kodundaki noktaların konumlarına tıklarken, birden fazla nokta gerektiren braille karakterleri için ekrana birden fazla tıklamalıdır. 
O an tıklanan konumdaki noktaların tek bir karaktere mi yoksa birden farklı karaktere mi ait olduğunun anlaşılabilmesi için, yazılan karakterin betimlenmesi (yani braille karakterinin noktalarının konumlarına dokunulması) ile onaylanması arasında belirli bir yazma gecikmesi vardır. 
Eğer kullanıcı betimleme yaparken belirli bir süre ekrana hiç dokunmaz ve yeni bir noktayı betimlemez ise, gecikme süresi dolduğunda betimlenen tüm noktalar tek bir karaktere ait olarak kaydedilir. 
Her bir betimlemede ekrana kaç kere dokunulduğu sayılır ve bu sayede betimleme bittiğinde, betimlenen karakterde kaç nokta kullanıldığı bulunmuş olur. 
Her bir karakter betimlenmeden önce içeriği “000000” olan bir current_code string değer oluşturulur. Bu değer her dokunuşla değiştirilecektir. 
Bu string değerinin her bir karakteri ayrı bir braille noktasını temsil eder. 
Mesela sonucu “000000” olan string, boş braille karakterini temsil eder ve “123456” içeriğine sahip bir string tüm noktaları kullanılan bir braille karakterini temsil etmektedir.
Her braille noktası aktif olma durumuna bağlı olarak, string içerisindeki sıra numarası soldan sağa olarak braille kodundaki nokta numarasına göre bir değer alır. 
Kullanıcı bir düğmeye dokunduğunda o düğmeye ait değer, o değerin sıra numarasına göre current_code string’e yazılır. 
Yani yalnızca 1 numaralı braille noktası aktif (kabartılmış/kullanılıyor) ise bu karakterin current_code string değeri “100000” olur. 
Bu yöntemle C harfinin kesin doğruluklu düğmeler ile yazılmış current_code string değeri “100400” olacaktır.
Eğer kullanıcı olası doğruluklu düğmelere basarsa, bu düğmenin taşıdığı değerin en olası rakamı (soldaki) ile belirtilen sıra numarasına ait current_code string değerindeki karakter 0 ise 7 (Yüksek öncelikli olası seçenek) olarak değiştirilir. 
Düğmenin taşıdığı değerin ikincil olası rakamı (sağdaki) ile belirtilen sıra numarasına ait current_code string değerindeki karakter 0 ise 8 (Yüksek öncelikli olası seçenek) olarak değiştirilir.
Kesin doğruluklu bir düğmeye basıldığında, bu düğmenin değeri daha önce olası doğruluklu bir düğme tarafından 7 veya 8 değerleri ile dolduruldu ise, kesin doğruluklu değer öncelikli olacağı için bu 7 veya 8 değeri yerine kesin doğruluklu düğmenin değeri atanır. 
Mesela current_code=“780000” iken 1 numaralı düğmeye dokunulursa current_code=”180000” olur.

Örnek olarak, bahsi geçen düğmelere dokunulmasıyla current_code değerinin değişimi:
current_code=”000000”
dokunulan düğmenin değeri = “2”, dokunma sayısı = 1
current_code=”020000”
dokunulan düğmenin değeri = “3”, dokunma sayısı = 2
current_code=”023000”
dokunulan düğmenin değeri = “65”, dokunma sayısı = 3
current_code=”023087”
dokunulan düğmenin değeri = “6”, dokunma sayısı = 4
current_code=”023086”

Betimleme işlemi bittiğinde dokunulan düğmelerin bilgisini tutan current_code string’i ve ekrana kaç kere dokunulduğunu, yani betimlenen karakterde kaç tane braille noktası kullanıldığını belirten bir dokunma sayısı değeri elde edilir. 
Elde edilen tüm bu bilgiler ile karakter betimlemesinin işlenmesi aşamasına geçilir.

### 2.3.2 Karakter Betimlemesinin İşlenmesi

Karakter betimlemesi aşamasında belirlenen son current_code string’i gereksiz rakamlardan kurtarıp, betimlenen karakterin braille koduna çevirmek için işlem yapılır. 
Betimleme işlemi sırasında her dokunuş ile birlikte arttırılan dokunma sayacı bu aşamada kullanılır. 
Öncelikle current_code string’de bulunan, kesin olasılıklı düğmeler ile elde edilmiş değerlerin adet sayısı sayılır (1 ile 6 arasındaki tüm değerler) ve dokunma sayacının değerinden çıkartılır. 
Eğer kalan sayaç değeri 0 dan büyük ise ve current_code string’i içerisinde olası ihtimalli düğmelerin temsil ettiği muhtemel braille noktalarını temsil eden 7 ve 8 değerleri mevcut ise , öncelikli olan 7 değerleri soldan sağa ele alınır. 
Current_code içindeki her bir 7 değeri, dokunma sayacının 1 azaltılması ile birlikte braille kodundaki sırasına göre bulunduğu konumun değerine çevrilir (Örneğin “007000” -> “003000”). 
Sayaç değeri 0 olana kadar bu işlem devam eder ve current_code içerisindeki tüm 7 değerleri çevrildi ise ve ikincil öncelikli olan 8 değerleri mevcut ise, dokunma sayacı 0 olana kadar yine aynı işlem yapılır. 
Dokunma sayacı 0 olduğunda, 7 ve 8 değeri ile temsil edilen olası noktalar hala daha kaldı ise, bu değerler 0’a çevrilir. 
(Örneğin “020078” -> “020000”)
Tüm bu işlemlerden sonra, betimlenen harfin braille kodunu sade şekilde elde etmek için current_code string’den tüm 0 lar kaldırılır (Örneğin “100406”->”146”). 
Elde edilen değer sadece betimlenen braille karakterinin kullanıcı hatalarından arındırılmış kodu olacaktır.

### 2.3.3 Yapılacak Girdinin Kararlaştırılması ve Girdinin Tamamlanması

Karakter betimlemesi işlendikten sonra elimizde yalın şekilde kullanıcı tarafından betimlenmek istenen braille karakterinin kodunu temsil eden değer kalacaktır. 
Bu değer, daha önce belirtilen bir veri tabanında (karakterlerin braille kodları ve ascii kodlarını içeren arrayler) eşleştirilir ve eşleştiği ascii kodu belirlenir. 
Eğer bu karakter bir belirteç ise (Büyük harf, rakam, ya da uygulamada kullanılan “ayarlar” belirteci) ilgili belirteç aktifleşir ve bir sonraki betimlenen karakter veya karakterleri ve bunların yapacağı girdileri etkiler ve değiştirebilir. 
Mesela bir önceki karakter numara belirteci ise bir sonraki ascii karakterinin numaralar arasındaki karşılığı kullanılır ve girdi işlemi bu ascii koduna göre yapılır.

Klavye algoritmasının çalışma aşamaları temel olarak şöyledir:
1) Bekleme durumundayken; kullanıcı ekranı kaydırarak tek aşamalı silme, boşluk veya giriş işlemlerinden birini yapabilir. Ya da ekrana dokunarak bir braille karakterini betimlemeye başlayabilir.
2) Kullanıcı ekrana dokunduğu an bir geri sayaç başlatılır. Geri sayım bitmeden dokunuşlar ile yapılan her betimleme aynı karakter için sayılır.
3) Geri sayaç bitene kadar ekrana dokunulmazsa karakter betimlemesi bitmiş demektir. Betimlenerek oluşturulan karakterin, betimlenmek istenen braille karakterine ait kodun bulunmasında kullanılacak değerleri kaydedilir.
4) Betimleme sırasında kullanıcı tarafından oluşturulan bu değer işlenir ve betimlenen karakterin yalın braille kodu ortaya çıkarılır.
5) Yazım sırasında aktif olan belirteçler de göz önünde bulundurularak braille kodu kullanılır. Eğer bir girdi yapılacak ise braille kodunun temsil ettiği karakterin karşılığı olan ascii kodu veri tabanından bulunur.
6) Bir braille karakteri için tüm işlemler tamamlanınca, klavye tekrar bekleme durumuna döner.

## 3. SONUÇLAR VE DEĞERLENDİRME

Sonuç olarak, geliştirilen ASB Braille klavyesi görme engelli bireyler için özel olarak geliştirilmiş, cihaza kurulumu yapıldıktan sonra, herhangi bir yazı alanı ile etkileşime girildiğinde girdi işlemi için klavye olarak kullanılabilir. 
Ekrana dokunularak verilen tuş komutlarının yanı sıra aşağı, yukarı, sağa ve sola kaydırma işlemleri ile farklı komutlar verilebiliyor.
Kullanıcı yazma esnasında ve yazdıktan sonra titreşim ve sesli geri bildirimler alınabiliyor. 
Yazma aşamasında dokunulan yerler braille kodundaki kadar tutarlı olmasa bile ve yanlış tuşlara basılsa dahi belirli bir düzeyde hata tolere edilebiliyor ve kullanıcıya daha rahat bir kullanım sunuyor.  
Tüm Türkçe karakterleri destekleniyor ve İngilizce seslendirmenin yanında Türkçe seslendirme de mevcut. 
Ayarlar menüsüne kolayca girip çıkılabiliyor ve yazma gecikmesi, titreşim ve seslendirme ile ilgili ayarlamalar yapılabiliyor.

<img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/Screenshot1.png" width="30%" alt="test1"> <img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/Screenshot2.png" width="30%" alt="test1"> <img src="https://github.com/AhmetSergen/ASB-Braille-Keyboard/blob/main/Images/Screenshot3.png" width="30%" alt="test1">

## LİSANS

"ASB Braille Keyboard" uygulaması "GNU General Public License 3.0" ile korunmaktadır.
Kar amacı gütmeyen bu projede ortaya çıkarılan "ASB Braille Keyboard" sanal klavye uygulaması, tamamen açık kaynak bir uygulamadır ve bu şekilde kalacaktır.

## KAYNAKLAR

[1]EyDer. 23 Mayıs 2020 tarihinde https://ey-der.com/ana-sayfa/turkiye-ve-dunyada-engelliler/ adresinden erişildi.<br>
[2]Wikipedia (2020). 23 Mayıs 2020 tarihinde https://en.wikipedia.org/wiki/Braille adresinden erişildi.<br>
[3]Maberley DA, Hollands H, Chuo J, Tam G, Konkal J, Roesch M, et al. (2006). "The prevalence of low vision and blindness in Canada". Eye. 20.<br>
[4]WHO (2012). “Global Data On Visual Impairment”. sf.6. Fig 2A.<br> 
[5]WHO (2012). “Global Data On Visual Impairment”. sf.6. Fig 2B.<br> 
[6]WHO (2012). “Global Data On Visual Impairment”. sf.5. Table 3.<br> 
[7]Royalblind. 24 Mayıs 2020 tarihinde https://www.royalblind.org/national-braille-week/about-braille/who-was-louis-braille/ adresinden erişildi.<br>
[8]PharmaBraille. 25 Mayıs 2020 tarihinde https://www.pharmabraille.com/pharmaceutical-braille/the-braille-alphabet/ adresinden erişildi.<br>
[9]PharmaBraille (2017). 25 Mayıs 2020 tarihinde https://www.pharmabraille.com/braille-codes/turkey-braille-code/ adresinden erişildi.<br>
[10]Wikipedia (2020). 26 Mayıs 2020 tarihinde https://en.wikipedia.org/wiki/Android_%28operating_system%29#cite_note-12 adresinden erişildi.<br>
[11]New Media Rights (2015). 26 Mayıs 2020 tarihinde https://www.newmediarights.org/open_source/new_media_rights_open_source_licensing_guide adresinden erişildi.<br>
[12]Wikipedia (2020). 26 Mayıs 2020 tarihinde https://en.wikipedia.org/wiki/Java_%28programming_language%29 adresinden erişilmiştir.<br>

<br><br>

# Kullanım Kılavuzu [TR]

## Kurulum

Uygulama APK dosyası ile mobil cihaza yüklenir.<br>
Uygulama listesinden "ASB Braille Keyboard" açılır. Kurulum ekranında iki düğme vardır:<br>
1. "Klavye ayarlarını aç": klavye listesinde "ASB Braille Keyboard" etkinleştirilir.<br>
2. "Klavye seç": geçerli klavye olarak seçilir.<br>
Her adım tamamlandığında yanında "Tamam" yazar. Ekranda klavyeyi denemek için bir yazı alanı da vardır.<br>
Ekranın aşağısındaki "Dersler" bölümünde bulunan "Braille karakterlerini öğren" düğmesi, klavyenin tanıdığı tüm karakterlerin tablosunu açar: harfler, Türkçe harfler, belirteçler, rakamlar, noktalama işaretleri ve iki hücreli işaretler, her biri nokta numaralarıyla altı noktalı bir hücre olarak çizilir. TalkBack her birini okur, örneğin "d, nokta 1 4 5".<br>
Altındaki "Braille alıştırma oyunu (görsel)" düğmesi, iki modlu küçük bir oyun açar. "Harfi bul" 10 kısa Braille kelimesi gösterir: çoğu tek harftir, aralarında büyük harfler, büyük harfli kelimeler, rakamlar ve noktalama işaretleri, gereken belirteçleriyle birlikte yer alır. Kelimeleri aralarında boşluk bırakarak sırayla yazıp "Kontrol et"e basın. "Braille'i bul" her seferinde bir harf ya da noktalama işareti gösterir: noktalarına dokunup "Gönder"e basın. Her cevap doğru ya da yanlış olarak işaretlenir, yanlış cevaplarda doğrusu gösterilir. "Türkçe karakterler" ayarı açıksa iki oyuna da ç, ğ, ı, ö, ş ve ü harfleri katılır.<br>
"Braille alıştırma oyunu (işitsel)" düğmesi görme engelliler için bir oyun açar. Oyun bir karakter (harf, rakam veya işaret) söyler, oyuncu da onu klavyeyle aynı altı bölgeye sahip bir Braille yüzeyinde, Braille noktalarıyla yazar; bu yüzden klavyenin etkin olması gerekmez. Yüzey klavye kadar büyüktür: tüm ekran (oyunun yazıları yüzeyin üst kısmına yazılır) ya da "Tam ekran klavye" kapalıysa ekranın alt %40'ı (yazılar yüzeyin üstünde kalır). Yazarken olduğu gibi, rakam için rakam belirteci, iki hücreli bir işaret için de iki hücresi gerekir. Oyun cevabın doğru olup olmadığını söyler; yanlış cevaptan sonra ne yazıldığını söyler ve yeniden sorar. Karakteri yeniden dinlemek için yukarı, geçmek için sağa, cevabı ve noktalarını dinlemek için sola (o ana kadar dokunulan noktalar silinir ve karakter artık ilk denemede doğru sayılmaz), oyundan çıkmak için aşağı kaydırın. Puan, 10 karakterden ilk denemede doğru yazılanları sayar.<br>
Bu işlemler cihazın ayarlarından da yapılabilir: "Dil ve Giriş" sekmesinde, "Ekran Klavyesi" sekmesinde, "Klavyeleri yönet" kısmında "ASB Braille Keyboard" aktif hale getirilir.
Herhangi bir yazı alanına odaklanıldığında "Klavye seç" tuşuna (genellikle klavye açıldığında ekranın alt köşesinde çıkar) basılarak "ASB Braille Keyboard" seçilebilir.

## Kullanım

Klavye kullanımda iken, yazılmak istenilen yazı Braille yazı sistemine uygun şekilde belirtilmelidir.<br>
Klavye telefon ekranını tam ekran olarak 3 satır ve 2 sütun olarak 6 bölgeye ayırır.<br>
Kurulum ekranındaki "Tam ekran klavye" anahtarı kapatılırsa klavye ekranın yalnızca alt %40'ını kaplar; böylece yazılan uygulama klavyenin üstünde görünür kalır.<br>
Bu bölgeler, Braille yazı sisteminde de olduğu gibi, sol üstten sol alta 1, 2, 3 ve sağ üstten sağ alta 4, 5, 6 numaraları ile temsil edilir.<br>
Yazılmak istenilen karakterin Braille kodunu klavyeye belirtilmesi işlemine "betimleme" adı verilir.<br>
Klavyede betimleme yapmak için, belirli bir süre içerisinde kullanılacak karakterin Braille kodunda bulunan kabartılmış noktalara denk gelecek şekilde ekrandaki bölgelere tek tek dokunulmalıdır.<br>
Kullanılacak karakterin kabartılmış noktalarının ekrana hangi sıra ile basıldığı fark etmez. Birden fazla parmakla birden fazla noktaya aynı anda da dokunulabilir.<br>
Karakter kaydırarak da yazılabilir: parmak karakterin noktalarından birinde bir an bekletilir (sistemin dokunup basılı tutma süresi kadar; klavye kısa bir titreşim verir), sonra diğer noktalarının üzerinden kaydırılıp kaldırılır. Parmağın girdiği her bölge, üzerinden yeniden geçilse bile bir kez dokunulmuş sayılır. Örneğin 1'de beklenip 2'ye, yeniden 1'in üzerinden 4'e kaydırılıp parmak kaldırılırsa 1, 2 ve 4 numaralı noktalar "f" harfini verir. Beklemeden yapılan hızlı bir kaydırma ise kaydırma komutudur (aşağıya bakın). Aynı karakterde dokunma ve kaydırma birlikte kullanılabilir.<br>
Bu noktaların mükemmel doğrulukta basılmasına gerek yoktur. İki bölge arasındaki sınıra yakın bir dokunuş belirsiz sayılır: bir bölgeye iki kez dokunulursa ve bu dokunuşlardan biri sınıra yakınsa, klavye komşu noktanın da kastedildiğini varsayar. (Bu "hata toleransı" kurulum ekranından kapatılabilir.)<br>
Tüm parmaklar ekrandan kaldırıldığında klavye sayacı belirli bir süreden geriye saymaya başlar; her yeni dokunuşta sayaç yeniden başlar. (Bu süre ayarlardan değiştirilebilir.)<br>
Bu sayaç süresi dolana kadar dokunulan tüm noktalar, aynı braille karakterine ait noktalar olacaktır.<br>
Süre dolduğunda klavye karakteri yazar ve titreşimli ve sesli geri dönüş yapar. (Ses ve titreşim ayarlardan kapatılabilir.)<br>
Klavyenin tanımadığı karakterler yazılmaz; klavye üç kısa titreşim verir ve "Bilinmeyen işaret" der.<br>

### Belirteçler

Braille yazı sisteminde olduğu gibi bazı karakterlerden önce belirteç kullanılmalıdır:<br>
Büyük harf: harften önce 6 numaralı nokta. İki kez 6: bir sonraki boşluğa veya satır başına kadar tüm kelime büyük harf yazılır.<br>
Rakamlar: 3456. Ardından gelen karakterler boşluk, giriş, rakam olmayan bir karakter veya harf belirteci (56) gelene kadar rakam olarak yazılır. Virgül (2) ve nokta (256) rakam modunu bozmaz.<br>
İki hücreli işaretler: 5 ve ardından 126 "(", 5 ve 345 ")", 456 ve 34 "/", 456 ve 16 "\", 3 ve 2356 tırnak işaretidir. Tek başına 3 kesme işaretidir.<br>

### Kaydırma komutları

Klavye ekranda açık iken, 4 farklı yöne kaydırma işlemi yapılarak farklı komutlar verilebilir:<br>
Yukarı kaydırarak giriş (enter) işlemi yapılır. Arama, gönder gibi kendi eylemi olan alanlarda o eylem yapılır. Girişten sonraki ilk harf büyük yazılır.<br>
Sağa kaydırarak boşluk bırakılır.<br>
Sola kaydırarak silme işlemi yapılır. Henüz betimlenmekte olan bir karakter varsa, silmek yerine o karakter iptal edilir. Silinen karakter seslendirilir.<br>
Sola kaydırıp parmağınızı ekranda tutarsanız, silme tuşunu basılı tutmak gibi karakterler tek tek silinmeye devam eder. Durdurmak için parmağınızı kaldırın ya da geri kaydırın. Bu silme işleminde karakterler tek tek seslendirilmez: parmağınızı kaldırdığınızda klavye "Silindi" der.<br>
İki parmakla birlikte sola kaydırarak imleçten önceki kelimenin tamamı, arkasındaki boşluklarla birlikte silinir. İmleçten hemen önce bir satır sonu varsa yalnızca o silinir. Klavye "Silindi" der ve tek bir uzun titreşim verir.<br>
Aşağı kaydırarak klavye kapatılır (gizlenir).<br>
Betimlenmekte olan bir karakter varsa boşluk, giriş veya kapatma komutundan önce yazılır.<br>
Her bir komut ile klavye ses ve titreşim ile geri bildirim verir.<br>

### Sesle yazma

Alt köşedeki mikrofon düğmesi, diğer klavyelerde olduğu gibi telefonun sesle yazma özelliğini (örneğin Google sesle yazma) başlatır. Konuşmayı bitirdiğinizde telefon Braille klavyesine geri döner.<br>
Yalnızca düğmenin üzerinde kalan bir dokunuş sayılır: oradan başlayan bir kaydırma yine kaydırmadır ve birden fazla parmakla yapılan dokunuşlarda düğme çalışmaz.<br>
Düğme şifre alanlarında gizlenir; böylece şifre asla yüksek sesle söylenmez. Kurulum ekranındaki "Mikrofon düğmesi" anahtarıyla kapatılabilir.<br>
Düğmenin köşesi de kurulum ekranından seçilir: sağ alt köşe, 6 numaralı noktanın bir kısmının üzerinde (varsayılan), ya da sol alt köşe, 3 numaralı noktanın bir kısmının üzerinde.<br>
Telefonun klavye ayarlarında hiçbir sesle yazma özelliği açık değilse klavye "Sesle yazma açık değil" der.<br>

### Ayarlar

Klavyenin ayarlar ekranına giriş yapabilmek için, tüm kabartma noktalarını içeren bir braille işareti (123456) betimlenmelidir.<br>
Bu zorsa, ayarlar ekranı bir parmak ekranda 6 saniye kıpırdatılmadan tutulduğunda da açılır. Bu dokunuşun noktaları yazılmaz. Yeniden 6 saniye tutmak, 123456 gibi, ayarlar ekranını kapatır.<br>
Ayarlar ekranına girildiğinde klavye ses ve titreşim ile geri bildirim verir.<br>
"Ayarlar menüsü açık" dedikten sonra klavye her noktanın ne yaptığını ve şu anki durumunu, örneğin "Nokta 1: titreşim, açık", ve menünün nasıl kapatılacağını söyler. Klavyeye herhangi bir dokunuş bunu hemen durdurur. Sesli geri bildirim kapalıyken de söylenir, çünkü onun nasıl yeniden açılacağını anlatır.<br>
Ayarlar açık iken ses ve titreşim açılıp kapatılabilir ve yazma gecikmesi ayarlanabilir. <br>
4 numaralı nokta sesli geri bildirimleri açar veya kapatır (her dokunuşta değiştirir).<br>
1 numaralı nokta titreşimleri açar veya kapatır (her dokunuşta değiştirir).<br>
3 numaralı nokta Türkçe karakterleri açar veya kapatır (her dokunuşta değiştirir).<br>
2 numaralı nokta yazma gecikmesini azaltır (betimlenen karakter daha hızlı girilir).<br>
5 numaralı nokta yazma gecikmesini arttırır (betimlenen karakter daha yavaş girilir).<br>
6 numaralı nokta mikrofon düğmesini gösterir veya gizler (her dokunuşta değiştirir). Düğme sağ alt köşedeyse 6 numaralı noktaya düğmenin dışından dokunun: düğmenin kendisine dokunmak sesle yazmayı başlatır.<br>
Klavye yeni durumu söyler, örneğin "Titreşim kapalı".<br>
Klavyenin ayarlar ekranından çıkış yapabilmek için, tüm kabartma noktalarını içeren bir braille işareti (123456) betimlenmelidir.<br>
Ayarlar ekranından çıkıldığında klavye ses ve titreşim ile geri bildirim verir.<br>
Ayarlar kaydedilir ve telefon yeniden başlatıldığında da korunur. Kurulum ekranından da değiştirilebilir; oradaki "Varsayılanlara sıfırla" düğmesi tüm ayarları klavye ilk kurulduğundaki haline döndürür.<br>

### Şifreler, diller ve TalkBack

Şifre alanlarında yazılan karakterler asla seslendirilmez; böylece çevredekiler şifreyi duyamaz. Titreşim açıksa her karakter yine titreşimle onaylanır.<br>
Klavyede İngilizce ve Türkçe Braille vardır. Dil, seslendirmenin dilini ve büyük harflerin nasıl yazılacağını belirler (Türkçede i, İ olur). ç, ğ, ı, ö, ş ve ü harfleri, iki dilde de "Türkçe karakterler" ayarıyla gelir: bu ayar kurulum ekranında bir anahtar, ayarlar menüsünde de 3 numaralı noktadır. Telefon Türkçe ise başta açıktır. Gereken diller cihaz ayarlarında klavyenin ayarlarından açılır ve diğer klavyelerde olduğu gibi sistemin klavye değiştirme düğmesiyle aralarında geçilir.<br>
Klavye TalkBack ile de çalışır: noktalar parmak kaldırıldığında kaydedilir.<br>
