package com.mehmetcengizakdag.okulum

import android.os.Bundle
import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import android.speech.tts.TextToSpeech
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.UtteranceProgressListener
import androidx.compose.ui.focus.focusable
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.BorderStroke
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlinx.coroutines.delay

private val Navy = Color(0xFF18345B)
private val Blue = Color(0xFF3478F6)
private val Sky = Color(0xFFEAF3FF)
private val Yellow = Color(0xFFFFD45E)
private val Green = Color(0xFF36B987)
private val Purple = Color(0xFF8A6CE0)
private val Pink = Color(0xFFFF7D9B)
private val PageBg = Color(0xFFF5F8FE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OkulumApp() }
    }
}

private enum class Section { HOME, READING, GAMES, QUIZ, ISLAMIC, REPORT, PARENT, PRESCHOOL, SCIENCE, ENGLISH, BILSEM }
private data class Story(val title: String, val level: String, val body: String, val question: String, val answer: String)
private data class Quiz(val subject: String, val question: String, val options: List<String>, val answer: Int, val hint: String)

private val stories = listOf(
    Story("Minik Arının Günü","Kolay","Minik arı sabah erkenden uyandı. Sarı çiçeklerin üzerine kondu. Çiçeklerden nektar topladı. Sonra kovanına dönüp arkadaşlarıyla bal yaptı.","Arı ne topladı?","Nektar"),
    Story("Paylaşmayı Seven Ece","Kolay","Ece parka giderken yanında iki elma götürdü. Arkadaşı Ali'nin acıktığını gördü. Elmasının birini Ali ile paylaştı. İkisi birlikte mutlu oldu.","Ece elmasını kiminle paylaştı?","Ali"),
    Story("Yağmur Sonrası","Kolay","Gece yağmur yağdı. Sabah güneş açtı. Bahçedeki yapraklarda su damlaları parlıyordu. Mert gökyüzünde rengârenk bir gökkuşağı gördü.","Mert gökyüzünde ne gördü?","Gökkuşağı"),
    Story("Kitap Kurdu","Orta","Zeynep her akşam yatmadan önce kitap okur. En sevdiği kitap hayvanları anlatır. Okudukça yeni bilgiler öğrenir ve öğrendiklerini ailesine anlatır.","Zeynep ne zaman kitap okur?","Akşam"),
    Story("Küçük Tohum","Orta","Can küçük bir tohumu toprağa ekti. Her gün suladı ve güneş almasını sağladı. Günler sonra topraktan yeşil bir filiz çıktı. Can çok sevindi.","Tohumdan önce ne çıktı?","Filiz"),
    Story("Bisiklet Günü","Orta","Deniz kaskını taktı, dizliklerini giydi. Babasıyla parka gitti. Önce yavaşça sürdü, sonra dengede kalmayı öğrendi. Eve dönerken çok mutluydu.","Deniz bisiklete binerken ne taktı?","Kask"),
    Story("Kayıp Eldiven","Orta","Soğuk bir kış sabahı Ela kırmızı eldivenini bulamadı. Odasını aradı, çantasına baktı. Sonunda eldivenin montunun cebinde olduğunu fark etti.","Eldiven nerede çıktı?","Montunun cebinde"),
    Story("Ormandaki Dostlar","Orta","Tavşan, sincap ve kirpi ormanda birlikte yaşardı. Bir gün kuvvetli rüzgâr küçük kuşun yuvasını düşürdü. Üç arkadaş dalları toplayıp yuvayı yeniden yaptı.","Arkadaşlar kime yardım etti?","Küçük kuşa"),
    Story("Dürüst Çocuk","İleri","Arda okul bahçesinde bir kalem buldu. Kalemin kime ait olduğunu bilmiyordu. Öğretmenine götürdü. Öğretmen sınıfa sorunca kalemin sahibi bulundu.","Arda kalemi kime verdi?","Öğretmenine"),
    Story("Denizleri Koruyalım","İleri","Sınıf gezisinde çocuklar sahilde plastik atıklar gördü. Öğretmenleri çöplerin deniz canlılarına zarar verebileceğini anlattı. Çocuklar eldiven takıp sahili temizledi.","Plastik atıklar kime zarar verebilir?","Deniz canlılarına"),
    Story("Sabırlı Bahçıvan","İleri","Ninem bahçeye domates fideleri dikti. Her gün toprağı kontrol etti, gerektiğinde suladı. Domateslerin büyümesi zaman aldı. Hasat günü sepetler kırmızı domateslerle doldu.","Domateslerin büyümesi için ne gerekiyordu?","Zaman ve bakım"),
    Story("Bilim Şenliği","İleri","Okulun bilim şenliğinde öğrenciler rüzgâr enerjisiyle çalışan küçük bir araç hazırladı. Araç, pervanesi döndüğünde hareket etti. Çocuklar deney yaparak enerji dönüşümünü öğrendi.","Araç hangi enerjiyle çalıştı?","Rüzgâr enerjisi"),
    Story("Küçük Astronot","Orta","Ada gece gökyüzünü izlemeyi severdi. Babası Ay'ın Dünya'nın doğal uydusu olduğunu anlattı. Ada teleskopla kraterleri inceledi.","Ay, Dünya'nın neyi olarak bilinir?","Doğal uydusu"),
    Story("Ortak Bahçe","Kolay","Mahalle çocukları boş bir alana sebze bahçesi kurdu. Kimi suladı, kimi yabani otları temizledi. Birlikte çalışınca güzel ürünler yetişti.","Çocuklar bahçeyi nasıl kurdu?","Birlikte çalışarak"),
    Story("Zaman Yolculuğu","İleri","Müze gezisinde öğretmen geçmişte mektupların nasıl ulaştırıldığını anlattı. Öğrenciler eski posta arabasını görünce şaşırdı.","Öğrenciler müzede ne gördü?","Eski posta arabası"),
    Story("Cesur Minik Kaplumbağa","Kolay","Minik kaplumbağa dereyi geçmekten korkuyordu. Annesi acele etmeden dikkatlice ilerlemesini söyledi. Kaplumbağa adım adım karşı kıyıya ulaştı.","Kaplumbağa dereyi nasıl geçti?","Dikkatlice ve adım adım"),
    Story("Paylaşılan Oyuncak","Kolay","Mina yeni oyuncağını arkadaşına gösterdi. Birlikte oynamayı teklif etti. İkisi sırayla oyuncağı kullandı ve eğlendi.","Çocuklar oyuncağı nasıl kullandı?","Sırayla"),
    Story("Kütüphane Günü","Orta","Sınıf kütüphaneye gitti. Her öğrenci ilgi duyduğu bir kitap seçti. Kütüphaneci kitapları temiz ve düzenli kullanmalarını hatırlattı.","Öğrenciler kitaplarını nereden seçti?","Kütüphaneden"),
    Story("Doğayı Dinle","İleri","Elif sabah yürüyüşünde kuş seslerini dinledi. Ağaçlarda yuvalar gördü. Öğretmeni yuvalara dokunmamalarını ve canlıları uzaktan gözlemlemelerini söyledi.","Elif canlıları nasıl gözlemlemeliydi?","Uzaktan ve zarar vermeden")
)

private val quizzes = listOf(
    Quiz("Türkçe","'Kalem' kelimesi kaç hecedir?",listOf("1","2","3","4"),1,"Ka-lem diye ayır."),
    Quiz("Türkçe","Hangisi bir meyvedir?",listOf("Havuç","Elma","Patates","Marul"),1,"Ağaçta yetişebilen meyveyi düşün."),
    Quiz("Türkçe","'Güzel' kelimesinin zıt anlamlısı hangisidir?",listOf("Hoş","Çirkin","İyi","Neşeli"),1,"Anlamı olumlu olmayan kelimeyi bul."),
    Quiz("Türkçe","Hangisi özel isimdir?",listOf("şehir","masa","Ankara","kitap"),2,"Şehir adı büyük harfle başlar."),
    Quiz("Türkçe","Cümle sonunda hangisi kullanılır?",listOf("Nokta","Virgül","Kesme","Tire"),0,"Tamamlanan cümlenin sonuna konur."),
    Quiz("Matematik","7 + 5 kaç eder?",listOf("10","11","12","13"),2,"7'nin üzerine 5 say."),
    Quiz("Matematik","15 - 6 kaç eder?",listOf("7","8","9","10"),2,"15'ten 6 çıkar."),
    Quiz("Matematik","4 x 3 kaç eder?",listOf("7","10","12","14"),2,"3 tane 4'ü topla."),
    Quiz("Matematik","Bir düzine kaç tanedir?",listOf("10","12","20","24"),1,"Düzine 12'dir."),
    Quiz("Matematik","30 sayısının yarısı kaçtır?",listOf("10","12","15","20"),2,"30'u iki eşit parçaya böl."),
    Quiz("Fen","Bitkiler büyümek için hangisine ihtiyaç duyar?",listOf("Güneş ışığı","Plastik","Cam","Metal"),0,"Bitkiler ışıkla besin üretir."),
    Quiz("Fen","Dünya'nın doğal uydusu hangisidir?",listOf("Güneş","Mars","Ay","Venüs"),2,"Gece gökyüzünde görürüz."),
    Quiz("Fen","Suyun donmuş hâli nedir?",listOf("Buhar","Buz","Yağmur","Sis"),1,"Çok soğukta oluşur."),
    Quiz("Fen","Hangi duyu organımızla sesleri duyarız?",listOf("Göz","Kulak","Burun","Dil"),1,"Başımızın iki yanında bulunur."),
    Quiz("Fen","Hangisi canlıdır?",listOf("Taş","Masa","Kedi","Kalem"),2,"Nefes alır ve beslenir."),
    Quiz("İngilizce","'Cat' kelimesinin Türkçesi nedir?",listOf("Köpek","Kedi","Kuş","Balık"),1,"Miyav der."),
    Quiz("İngilizce","'Red' hangi renktir?",listOf("Mavi","Yeşil","Kırmızı","Sarı"),2,"Domatesin rengi."),
    Quiz("İngilizce","'One' hangi sayıdır?",listOf("1","2","3","4"),0,"İlk sayı."),
    Quiz("İngilizce","'Good morning' ne demektir?",listOf("İyi geceler","Günaydın","Hoşça kal","Teşekkürler"),1,"Sabah selamlaşması."),
    Quiz("İngilizce","'Apple' ne demektir?",listOf("Armut","Muz","Elma","Portakal"),2,"Kırmızı veya yeşil olabilir."),
    Quiz("Dikkat","Hangisi diğerlerinden farklıdır?",listOf("Kare","Üçgen","Daire","Muz"),3,"Üçü geometrik şekildir."),
    Quiz("Dikkat","Diziyi tamamla: 2, 4, 6, ...",listOf("7","8","9","10"),1,"İkişer artıyor."),
    Quiz("Dikkat","Bir haftada kaç gün vardır?",listOf("5","6","7","8"),2,"Pazartesiden pazara say."),
    Quiz("Dikkat","Hangisi gece gökyüzünde görülür?",listOf("Yıldız","Çimen","Deniz","Ağaç"),0,"Parlak küçük noktalar."),
    Quiz("Dikkat","Kış mevsiminden sonra hangisi gelir?",listOf("Sonbahar","Yaz","İlkbahar","Kış"),2,"Çiçekler açmaya başlar."),
    Quiz("İslami Bilgi","Müslümanların kutsal kitabı hangisidir?",listOf("Kur'an-ı Kerim","Atlas","Sözlük","Roman"),0,"Allah'ın kelamıdır."),
    Quiz("İslami Bilgi","Günde kaç vakit namaz vardır?",listOf("3","4","5","6"),2,"Sabah, öğle, ikindi, akşam, yatsı."),
    Quiz("İslami Bilgi","Ramazan ayında hangi ibadet yapılır?",listOf("Oruç","Hac","Kurban","Zekât"),0,"İmsak ile iftar arasında tutulur."),
    Quiz("İslami Bilgi","Peygamberimizin adı nedir?",listOf("Hz. Musa","Hz. İsa","Hz. Muhammed","Hz. İbrahim"),2,"Son peygamberdir."),
    Quiz("İslami Bilgi","Yemekten önce ne yapmak güzeldir?",listOf("Şükretmek ve besmele çekmek","Bağırmak","İsraf etmek","Oyunu bırakmamak"),0,"Yemeğe Allah'ın adıyla başlanır."),
    Quiz("Türkçe","'Kitaplık' kelimesi hangi kelimeden türemiştir?",listOf("Kitap","Kalem","Defter","Okul"),0,"Kök kelimeyi bul."),
    Quiz("Türkçe","Hangisi çoğul isimdir?",listOf("Çocuk","Çocuklar","Çocukluk","Çocuksu"),1,"Birden fazla varlığı anlatır."),
    Quiz("Matematik","Bir saatte kaç dakika vardır?",listOf("30","45","60","90"),2,"Saatin dakika karşılığını düşün."),
    Quiz("Matematik","8 x 5 kaç eder?",listOf("35","40","45","48"),1,"Beşer beşer sekiz kez say."),
    Quiz("Matematik","100'den 25 çıkarılırsa kaç kalır?",listOf("65","70","75","85"),2,"100 - 20 - 5."),
    Quiz("Fen","Suyun sıvı hâli nerede bulunur?",listOf("Denizlerde","Bulutlarda sadece","Taşlarda","Metal içinde"),0,"Dünya yüzeyinin büyük kısmını kaplar."),
    Quiz("Fen","Dünya'da gece ve gündüz nasıl oluşur?",listOf("Ay döndüğü için","Dünya kendi ekseninde döndüğü için","Güneş söndüğü için","Bulutlar hareket ettiği için"),1,"Dünya'nın dönüş hareketini düşün."),
    Quiz("Fen","Hangi canlı fotosentez yapar?",listOf("Kedi","Çam ağacı","Balık","Karınca"),1,"Yeşil bitkiler ışık kullanır."),
    Quiz("İngilizce","'Book' kelimesinin anlamı nedir?",listOf("Kitap","Kalem","Masa","Kapı"),0,"Okumak için kullanılır."),
    Quiz("İngilizce","'Blue' hangi renktir?",listOf("Kırmızı","Mavi","Sarı","Siyah"),1,"Gökyüzünün açık havadaki rengi."),
    Quiz("İngilizce","'Thank you' ne demektir?",listOf("Merhaba","Lütfen","Teşekkür ederim","Güle güle"),2,"Minnettarlık bildirir."),
    Quiz("Dikkat","Diziyi tamamla: 1, 3, 5, 7, ...",listOf("8","9","10","11"),1,"Tek sayılar ikişer artıyor."),
    Quiz("Dikkat","Hangisi diğerlerinden farklıdır?",listOf("Ocak","Şubat","Pazartesi","Mart"),2,"Üçü ay, biri haftanın günü."),
    Quiz("Dikkat","Ali Ece'den uzun; Ece Can'dan uzun. En kısa kimdir?",listOf("Ali","Ece","Can","Bilinemez"),2,"İki karşılaştırmayı birleştir."),
    Quiz("İslami Bilgi","İslam'ın şartlarından biri hangisidir?",listOf("Namaz kılmak","Her gün oyun oynamak","Geç yatmak","Yarış kazanmak"),0,"Beş temel şarttan biridir."),
    Quiz("İslami Bilgi","Ramazan Bayramı hangi aydan sonra kutlanır?",listOf("Şevval","Ramazan","Muharrem","Recep"),1,"Oruç ayının bitiminde kutlanır."),
    Quiz("Matematik","Yarım saat kaç dakikadır?",listOf("15","20","30","40"),2,"Bir saatin yarısı."),
    Quiz("Fen","Mıknatıs hangisini çekebilir?",listOf("Tahta kaşık","Demir çivi","Plastik bardak","Kâğıt"),1,"Demir manyetik bir metaldir."),
    Quiz("Türkçe","Hangisi soru cümlesidir?",listOf("Bugün hava güzel.","Nereye gidiyorsun?","Kapıyı kapat.","Ne güzel gün."),1,"Cevap bekleyen cümleyi bul.")
)

private val islamicLessons = listOf(
    "Besmele: Güzel bir işe başlarken 'Bismillahirrahmanirrahim' deriz.",
    "Selamlaşma: Birbirimize 'Selamün aleyküm' diyerek güzel dilekte bulunuruz.",
    "Doğruluk: Her zaman doğruyu söylemek güven oluşturur.",
    "Merhamet: İnsanlara, hayvanlara ve doğaya şefkatle davranırız.",
    "Paylaşmak: Sahip olduklarımızı ihtiyaç sahipleriyle paylaşırız.",
    "Temizlik: Temiz olmak hem bedenimiz hem çevremiz için önemlidir.",
    "Şükür: Sahip olduğumuz nimetler için Allah'a teşekkür ederiz.",
    "Anne-babaya saygı: Ailemize nazik ve saygılı davranırız.",
    "Yardımlaşma: Zor durumda olanlara gücümüz yettiğince yardım ederiz.",
    "İsraftan kaçınma: Yiyecekleri, suyu ve zamanı dikkatli kullanırız."
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OkulumApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("okulum_progress_v2", 0) }
    var section by remember { mutableStateOf(Section.HOME) }
    var stars by remember { mutableIntStateOf(prefs.getInt("stars", 0)) }
    var completed by remember { mutableIntStateOf(prefs.getInt("completed", 0)) }
    var correct by remember { mutableIntStateOf(prefs.getInt("correct", 0)) }
    var attempts by remember { mutableIntStateOf(prefs.getInt("attempts", 0)) }
    var childName by remember { mutableStateOf(prefs.getString("childName", "Küçük Kaşif") ?: "Küçük Kaşif") }

    fun record(ok: Boolean) {
        attempts += 1
        completed += 1
        if (ok) { correct += 1; stars += 1 }
        prefs.edit().putInt("stars", stars).putInt("completed", completed)
            .putInt("correct", correct).putInt("attempts", attempts).apply()
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Blue, secondary = Purple, background = PageBg)) {
        Scaffold(
            containerColor = PageBg,
            topBar = {
                if (section != Section.HOME) TopAppBar(
                    title = { Column { Text("OKULUM", fontWeight = FontWeight.Black, color = Navy, letterSpacing = 1.5.sp); Text("Keşfet • Öğren • Başar", fontSize = 11.sp, color = Blue) } },
                    navigationIcon = { Text("🌟", modifier = Modifier.padding(start = 14.dp), fontSize = 27.sp) },
                    actions = { Surface(color = Color(0xFFFFF2C7), shape = CircleShape) { Text("⭐ $stars", modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Navy, fontWeight = FontWeight.Bold) }; Spacer(Modifier.width(12.dp)) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFEAF7FF))
                )
            },
            bottomBar = {
                if (section != Section.HOME) NavigationBar(containerColor = Color(0xFFEAF7FF), contentColor = Color(0xFF075DBB)) {
                    NavigationBarItem(selected = section == Section.HOME, onClick = { section = Section.HOME }, icon = { Icon(Icons.Default.Home, null) }, label = { Text("Ana sayfa") })
                    NavigationBarItem(selected = section == Section.READING, onClick = { section = Section.READING }, icon = { Icon(Icons.Default.MenuBook, null) }, label = { Text("Oku") })
                    NavigationBarItem(selected = section == Section.GAMES, onClick = { section = Section.GAMES }, icon = { Icon(Icons.Default.SportsEsports, null) }, label = { Text("Oyun") })
                    NavigationBarItem(selected = section == Section.REPORT, onClick = { section = Section.REPORT }, icon = { Icon(Icons.Default.Insights, null) }, label = { Text("Rapor") })
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (section) {
                    Section.HOME -> HomeScreen(childName, stars, completed) { section = it }
                    Section.READING -> ReadingScreen { record(it) }
                    Section.GAMES -> GamesScreen { record(it) }
                    Section.QUIZ -> QuizScreen { record(it) }
                    Section.ISLAMIC -> IslamicScreen()
                    Section.PRESCHOOL -> LearningHubScreen("Okul Öncesi", "Renkler, şekiller, sayılar ve günlük yaşam becerileri.", preschoolLessons) { record(true) }
                    Section.SCIENCE -> LearningHubScreen("Bilim ve Keşif", "Doğa, uzay, canlılar ve güvenli mini etkinlikler.", scienceLessons) { record(true) }
                    Section.ENGLISH -> LearningHubScreen("İngilizce Dünyası", "Günlük kelimeleri ve kısa cümleleri öğren.", englishLessons) { record(true) }
                    Section.BILSEM -> LearningHubScreen("BİLSEM Zihin Atölyesi", "Dikkat, örüntü, mantık ve problem çözme.", bilsemLessons) { record(true) }
                    Section.REPORT -> ReportScreen(completed, correct, attempts, stars)
                    Section.PARENT -> ParentScreen(childName, { childName = it; prefs.edit().putString("childName", it).apply() }, completed, correct, attempts)
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(name: String, stars: Int, completed: Int, open: (Section) -> Unit) {
    val tiles = listOf(
        Triple("Okuma Atölyesi","📖","Hikâyeler • anlama"), Triple("Heceleme ve Sesli Okuma","🔤","Renkli hece • ses"),
        Triple("Matematik Dünyası","🧮","Sayılar • işlemler"), Triple("Eğitici Oyunlar","🎮","Hafıza • dikkat"),
        Triple("Bilim ve Keşif","🔬","Uzay • doğa • canlılar"), Triple("BİLSEM Zihin Gelişimi","🧠","Mantık • örüntü"),
        Triple("İslami Eğitim","🕌","Dua • güzel ahlak"), Triple("Değerler Eğitimi","💚","Paylaşma • saygı"),
        Triple("İngilizce","🇬🇧","İlk kelimeler"), Triple("Okul Öncesi","🏡","Temel kavramlar"),
        Triple("Hikâyeler ve Masallar","📚","Okuma zamanı"), Triple("Gelişim Raporu","📊","İlerleme • başarı"),
        Triple("Ebeveyn Paneli","👨‍👩‍👧","Çocuk profili"), Triple("İlkokul 1. Sınıf","🎓","Ders etkinlikleri")
    )
    val destinations = listOf(Section.READING,Section.READING,Section.QUIZ,Section.GAMES,Section.SCIENCE,Section.BILSEM,Section.ISLAMIC,Section.ISLAMIC,Section.ENGLISH,Section.PRESCHOOL,Section.READING,Section.REPORT,Section.PARENT,Section.QUIZ)
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF70D4FF),Color(0xFFE8F8FF),Color(0xFFBCEBFF)))),
        contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        item {
            Card(shape=RoundedCornerShape(27.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF0878D8)),elevation=CardDefaults.cardElevation(7.dp)) {
                Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF0789F4),Color(0xFF164DC4),Color(0xFF713BC7)))).padding(15.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("🌈 OKULUM",color=Color.White,fontSize=29.sp,fontWeight=FontWeight.Black,letterSpacing=1.sp)
                            Text("Eğlenerek Öğren, Başarılı Ol!",color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Bold)
                        }
                        Text("🧒",fontSize=48.sp)
                    }
                    Spacer(Modifier.height(9.dp))
                    Row(horizontalArrangement=Arrangement.spacedBy(7.dp),verticalAlignment=Alignment.CenterVertically) {
                        Surface(color=Color(0xFFFFD84D),shape=RoundedCornerShape(14.dp)){Text("⭐ $stars Yıldız",color=Navy,fontWeight=FontWeight.Black,modifier=Modifier.padding(9.dp))}
                        Surface(color=Color.White,shape=RoundedCornerShape(14.dp)){Text("👦 $name",color=Navy,fontWeight=FontWeight.Bold,modifier=Modifier.padding(9.dp))}
                    }
                    Text("Merhaba $name! Bugün yeni şeyler keşfedelim.",color=Color.White,fontWeight=FontWeight.ExtraBold,fontSize=17.sp,modifier=Modifier.padding(top=9.dp))
                }
            }
        }
        item {
            Card(onClick={open(Section.READING)},shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFFFE59A)),elevation=CardDefaults.cardElevation(5.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text("🏆",fontSize=34.sp)
                    Column(Modifier.weight(1f).padding(horizontal=9.dp)) {
                        Text("BUGÜNÜN GÖREVİ",color=Navy,fontWeight=FontWeight.Black,fontSize=12.sp)
                        Text("3 Etkinlik Tamamla",color=Navy,fontWeight=FontWeight.ExtraBold,fontSize=17.sp)
                        Text("Bir hikâye oku, oyun oyna, soru çöz.",color=Color(0xFF765A19),fontSize=11.sp)
                    }
                    Button(onClick={open(Section.READING)},colors=ButtonDefaults.buttonColors(containerColor=Color(0xFFFFB900))){Text("Hemen Başla",color=Navy,fontWeight=FontWeight.Black)}
                }
            }
        }
        item { Text("🎨 Öğrenme Dünyası",color=Color(0xFF073F8D),fontSize=20.sp,fontWeight=FontWeight.Black) }
        items(tiles.indices.step(2).toList()) { i ->
            Row(horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                HomeTile(tiles[i].first,tiles[i].second,tiles[i].third,i,Modifier.weight(1f).height(118.dp)){open(destinations[i])}
                HomeTile(tiles[i+1].first,tiles[i+1].second,tiles[i+1].third,i+1,Modifier.weight(1f).height(118.dp)){open(destinations[i+1])}
            }
        }
        item {
            Card(shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Color.White),elevation=CardDefaults.cardElevation(5.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("📊 Gelişim Raporu",color=Navy,fontSize=18.sp,fontWeight=FontWeight.Black,modifier=Modifier.weight(1f))
                        Text("⭐ $stars",color=Color(0xFFB87900),fontWeight=FontWeight.Black)
                    }
                    Text("$completed etkinlik tamamlandı",color=Color(0xFF4A6078),fontSize=12.sp)
                    LinearProgressIndicator(progress={(completed.coerceAtMost(10)/10f)},modifier=Modifier.fillMaxWidth().padding(top=8.dp),color=Color(0xFF22B875),trackColor=Color(0xFFDCEEFF))
                    OutlinedButton(onClick={open(Section.REPORT)},modifier=Modifier.fillMaxWidth()){Text("Ayrıntılı Gelişim Raporu")}
                }
            }
        }
        item {
            Card(onClick={open(Section.PARENT)},shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFFDCEEFF))) {
                Row(Modifier.fillMaxWidth().padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text("👨‍👩‍👧",fontSize=32.sp)
                    Column(Modifier.weight(1f).padding(start=12.dp)){Text("Ebeveyn Paneli",color=Navy,fontWeight=FontWeight.Black,fontSize=17.sp);Text("Çocuk profili, ilerleme ve aile rehberi",color=Color(0xFF49627B),fontSize=11.sp)}
                    Icon(Icons.Default.ChevronRight,null,tint=Blue)
                }
            }
        }
        item { Text("🦉 Her gün biraz öğren, her gün biraz geliş!",color=Navy,fontWeight=FontWeight.ExtraBold,modifier=Modifier.padding(8.dp)) }
    }
}

@Composable
private fun HomeTile(title: String, emoji: String, subtitle: String, index: Int, modifier: Modifier = Modifier, click: () -> Unit) {
    val colors = listOf(Color(0xFFE1F0FF), Color(0xFFFFE5EF), Color(0xFFE5F7E9), Color(0xFFECE6FF), Color(0xFFFFF0D3), Color(0xFFDDF5F5))
    val accents = listOf(Color(0xFF1768C5), Color(0xFFC83D7A), Color(0xFF27834C), Color(0xFF6749B9), Color(0xFFB36A10), Color(0xFF16858A))
    var focused by remember { mutableStateOf(false) }
    Card(
        onClick = click,
        modifier = modifier.height(128.dp).onFocusChanged { focused = it.isFocused },
        shape = RoundedCornerShape(21.dp),
        border = if (focused) BorderStroke(3.dp, Color(0xFFFFB900)) else null,
        colors = CardDefaults.cardColors(containerColor = colors[index % colors.size]),
        elevation = CardDefaults.cardElevation(defaultElevation = if (focused) 9.dp else 2.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(11.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color.White.copy(alpha = .88f), shape = RoundedCornerShape(13.dp), modifier = Modifier.size(43.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 25.sp) }
                }
                Spacer(Modifier.weight(1f))
                Icon(Icons.Default.ChevronRight, null, tint = accents[index % accents.size])
            }
            Column {
                Text(title, color = Navy, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 16.sp, maxLines = 2)
                Text(subtitle, color = Color(0xFF52647A), fontSize = 10.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun StatPill(text: String) {
    Surface(color = Color.White.copy(alpha = .18f), shape = CircleShape) { Text(text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)) }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, emoji: String, tint: Color, accent: Color, click: () -> Unit) {
    Card(onClick = click, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = tint)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = Color.White, shape = RoundedCornerShape(17.dp), modifier = Modifier.size(58.dp)) { Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 31.sp) } }
            Column(Modifier.weight(1f).padding(start = 13.dp)) {
                Text(title, color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text(subtitle, color = Color(0xFF5D6C82), fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = accent)
        }
    }
}

@Composable
private fun PageTitle(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 5.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0878D8)),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF0789F4), Color(0xFF164DC4), Color(0xFF713BC7))))
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Black)
                Text(subtitle, color = Color.White.copy(alpha = .9f), fontSize = 12.sp)
            }
            Text("⭐", fontSize = 28.sp)
        }
    }
}

@Composable
private fun ReadingScreen(onComplete: (Boolean) -> Unit) {
    val context = LocalContext.current
    var index by remember { mutableIntStateOf(0) }
    var syllables by remember { mutableStateOf(true) }
    var emphasizeSyllables by remember { mutableStateOf(false) }
    val animatedSyllableScale by animateFloatAsState(targetValue = if (emphasizeSyllables) 1.22f else 1f, label = "syllable-emphasis")
    var scale by remember { mutableFloatStateOf(1f) }
    var speed by remember { mutableFloatStateOf(1f) }
    var answer by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    var recorded by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    var ttsStatus by remember { mutableStateOf("Ses motoru hazırlanıyor…") }
    val ttsRef = remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            val active = engine
            if (status == TextToSpeech.SUCCESS && active != null) {
                active.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                val language = active.setLanguage(Locale.forLanguageTag("tr-TR"))
                ttsReady = language != TextToSpeech.LANG_MISSING_DATA &&
                    language != TextToSpeech.LANG_NOT_SUPPORTED
                ttsStatus = if (ttsReady) "Türkçe seslendirme hazır" else
                    "Türkçe ses paketi bu cihazda yüklü değil. Android Metin Okuma ayarlarından Türkçe ses yükleyin."
                active.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) { ttsStatus = "Seslendiriliyor…" }
                    override fun onDone(utteranceId: String?) { ttsStatus = "Seslendirme tamamlandı" }
                    override fun onError(utteranceId: String?) { ttsStatus = "Seslendirme hatası. Ses motorunu ve medya sesini kontrol edin." }
                })
            } else {
                ttsReady = false
                ttsStatus = "Cihazda çalışan bir metin okuma motoru bulunamadı."
            }
        }
        ttsRef.value = engine
        onDispose {
            engine?.stop()
            engine?.shutdown()
            ttsRef.value = null
            ttsReady = false
        }
    }
    val tts = ttsRef.value
    val story = stories[index]
    LazyColumn(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF70D4FF), Color(0xFFE8F8FF), Color(0xFFBCEBFF)))), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageTitle("📚 Okuma Atölyesi","Seviyene uygun hikâyeyi seç, oku ve anla.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = syllables, onClick = { syllables = true }, label = { Text("Renkli hece") })
                FilterChip(selected = !syllables, onClick = { syllables = false }, label = { Text("Normal metin") })
                FilterChip(selected = emphasizeSyllables, onClick = { emphasizeSyllables = !emphasizeSyllables }, label = { Text("Hece büyüt") })
                Spacer(Modifier.weight(1f))
                Text("${index + 1}/${stories.size}", color = Blue, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Text(story.level.uppercase(), color = Purple, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text(story.title, color = Navy, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(vertical = 8.dp))
                    Text(if (syllables) colorfulSyllables(story.body, animatedSyllableScale) else AnnotatedString(story.body), color = Navy, fontSize = (20 * scale).sp, lineHeight = (33 * scale).sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(12.dp))
                    Text("Yazı boyutu", color = Navy, fontWeight = FontWeight.Bold)
                    Slider(value = scale, onValueChange = { scale = it }, valueRange = .8f..1.5f)
                    Text("Seslendirme hızı: ${"%.1f".format(speed)}x", color = Navy, fontWeight = FontWeight.Bold)
                    Slider(value = speed, onValueChange = { speed = it }, valueRange = .6f..1.5f)
                    Text(ttsStatus, color = if (ttsReady) Green else Color(0xFF9A5A00), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = {
                            val engine = ttsRef.value
                            if (engine != null && ttsReady) {
                                engine.setSpeechRate(speed)
                                val params = Bundle().apply {
                                    putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
                                }
                                engine.speak(story.body, TextToSpeech.QUEUE_FLUSH, params, "okulum-story-${index}")
                            } else {
                                ttsStatus = "Türkçe ses hazır değil. Android Metin Okuma ayarlarından Türkçe ses yükleyin."
                            }
                        },
                        enabled = ttsReady,
                        modifier = Modifier.fillMaxWidth()
                    ) { Icon(Icons.Default.VolumeUp, null); Spacer(Modifier.width(8.dp)); Text(if (ttsReady) "Hikâyeyi seslendir" else "Ses hazırlanıyor") }
                    OutlinedButton(onClick = { ttsRef.value?.stop(); ttsStatus = "Seslendirme durduruldu" }, modifier = Modifier.fillMaxWidth()) { Text("Seslendirmeyi durdur") }
                    if (!ttsReady) {
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA))
                                }.onFailure {
                                    ttsStatus = "Ses paketi yükleme ekranı açılamadı. Cihazın Metin Okuma ayarlarını kontrol edin."
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Türkçe ses paketini yükle") }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Sky)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Anlama sorusu", color = Navy, fontWeight = FontWeight.ExtraBold)
                    Text(story.question, color = Navy, modifier = Modifier.padding(vertical = 8.dp))
                    OutlinedTextField(value = answer, onValueChange = { answer = it; feedback = "" }, label = { Text("Cevabını yaz") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Button(onClick = {
                        val ok = answer.trim().equals(story.answer, true)
                        feedback = if (ok) "Harika! Doğru cevap ⭐" else "Bir kez daha düşün. İpucu: metni tekrar oku."
                        if (!recorded) { onComplete(ok); recorded = true }
                    }, modifier = Modifier.fillMaxWidth(), enabled = answer.isNotBlank()) { Text("Cevabımı kontrol et") }
                    if (feedback.isNotBlank()) Text(feedback, color = if (feedback.startsWith("Harika")) Green else Purple, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { index = (index - 1).coerceAtLeast(0); answer = ""; feedback = ""; ttsRef.value?.stop() }, modifier = Modifier.weight(1f)) { Text("Önceki") }
                Button(onClick = { index = (index + 1) % stories.size; answer = ""; feedback = ""; recorded = false; ttsRef.value?.stop() }, modifier = Modifier.weight(1f)) { Text("Sonraki hikâye") }
            }
        }
    }
}

private fun colorfulSyllables(text: String, syllableScale: Float): AnnotatedString = buildAnnotatedString {
    val palette = listOf(Color(0xFF3478F6), Color(0xFFE46B38), Color(0xFF269B72), Color(0xFF8A6CE0))
    val words = text.split(" ")
    words.forEachIndexed { wi, word ->
        val parts = splitSyllables(word)
        parts.forEachIndexed { pi, part ->
            pushStyle(SpanStyle(color = palette[pi % palette.size], fontWeight = FontWeight.Bold, fontSize = (20 * syllableScale).sp))
            append(part)
            pop()
            if (pi < parts.lastIndex) append("·")
        }
        if (wi < words.lastIndex) append(" ")
    }
}

private fun splitSyllables(word: String): List<String> {
    val vowels = "aeıioöuüAEIİOÖUÜ"
    if (word.length < 4 || word.any { !it.isLetter() }) return listOf(word)
    val parts = mutableListOf<String>()
    var start = 0
    for (i in 1 until word.length) {
        if (word[i] in vowels && word[i - 1] !in vowels && i - start > 1) {
            parts.add(word.substring(start, i))
            start = i
        }
    }
    parts.add(word.substring(start))
    return parts
}


private val preschoolLessons = listOf(
    "🎨 Renkleri tanı: Kırmızı, sarı, mavi ve yeşil nesneleri çevrende bul.",
    "🔺 Şekilleri keşfet: Daire, kare, üçgen ve dikdörtgenin kenarlarını karşılaştır.",
    "🔢 1'den 10'a say: Oyuncaklarını sayarak sayı ile miktar ilişkisini öğren.",
    "↔️ Büyük ve küçük: Nesneleri boyutlarına göre sırala.",
    "📏 Uzun ve kısa: İki nesneyi karşılaştır ve hangisinin uzun olduğunu söyle.",
    "🧩 Parça-bütün: Yapbozlarla parçaların bütünü nasıl oluşturduğunu keşfet.",
    "🐾 Hayvanlar: Evcil ve yabani hayvanları yaşam alanlarına göre ayır.",
    "🍎 Sağlıklı beslenme: Meyve, sebze, su ve dengeli öğünlerin önemini öğren.",
    "🧼 Öz bakım: El yıkama ve diş fırçalama alışkanlıklarını çalış.",
    "🕒 Günlük rutin: Sabah, öğle, akşam ve gece kavramlarını sırala.",
    "🙂 Duygular: Mutlu, üzgün, şaşkın ve kızgın hisleri tanı.",
    "🚦 Güvenli yaşam: Trafik ışıklarını öğren; karşıdan karşıya yetişkinle geç."
)
private val scienceLessons = listOf(
    "🌱 Bitkiler: Bitkiler suya, ışığa ve uygun toprağa ihtiyaç duyar. Bir tohumu yetişkinle gözlemle.",
    "🦋 Yaşam döngüsü: Kelebeğin yumurta, tırtıl, koza ve kelebek aşamalarını öğren.",
    "🌍 Dünya ve uzay: Dünya'nın Güneş çevresindeki hareketini ve Ay'ın doğal uydu oluşunu keşfet.",
    "💧 Suyun hâlleri: Su buz, sıvı su ve su buharı hâlinde bulunabilir.",
    "🧲 Mıknatıs: Mıknatısın bazı metalleri çektiğini yetişkin gözetiminde gözlemle.",
    "🌈 Işık ve renk: Gökkuşağının renklerini tanı ve ışığın önemini öğren.",
    "🌦️ Hava olayları: Yağmur, kar, rüzgâr ve güneşli havayı gözlemleyip günlük tut.",
    "♻️ Geri dönüşüm: Kâğıt, cam, metal ve plastiğin ayrı toplanmasını öğren.",
    "🫁 İnsan vücudu: Kalp, akciğer, beyin ve duyu organlarının temel görevlerini keşfet.",
    "🔊 Ses: Seslerin titreşimle oluştuğunu ve kulağımızla duyduğumuzu öğren.",
    "🪨 Maddeler: Katı, sıvı ve gaz maddelerin günlük örneklerini bul.",
    "🧪 Güvenli deney: Buzun suda erimesini yetişkinle gözlemle. Sıcak veya kimyasal madde kullanma."
)
private val englishLessons = listOf(
    "🐱 CAT — Kedi. I see a cat. — Bir kedi görüyorum.",
    "🐶 DOG — Köpek. The dog is happy. — Köpek mutlu.",
    "🍎 APPLE — Elma. I like apples. — Elmaları severim.",
    "🔴 RED — Kırmızı. It is red. — O kırmızı.",
    "🔵 BLUE — Mavi. The sky is blue. — Gökyüzü mavidir.",
    "🟡 YELLOW — Sarı. A yellow sun. — Sarı bir güneş.",
    "1️⃣ ONE — Bir. 2️⃣ TWO — İki. 3️⃣ THREE — Üç.",
    "👋 HELLO — Merhaba. GOODBYE — Hoşça kal.",
    "🙏 PLEASE — Lütfen. THANK YOU — Teşekkür ederim.",
    "📚 BOOK — Kitap. PEN — Kalem. BAG — Çanta.",
    "👨‍👩‍👧 MOTHER — Anne. FATHER — Baba. FAMILY — Aile.",
    "🌞 SUN — Güneş. 🌙 MOON — Ay. ⭐ STAR — Yıldız.",
    "🐦 BIRD — Kuş. 🐟 FISH — Balık. 🐰 RABBIT — Tavşan.",
    "🏠 HOUSE — Ev. SCHOOL — Okul. DOOR — Kapı.",
    "😊 HAPPY — Mutlu. SAD — Üzgün. BIG — Büyük. SMALL — Küçük."
)
private val bilsemLessons = listOf(
    "🔢 Örüntü: 2, 4, 6, 8, __. Kuralı bul ve sıradaki sayıyı söyle: 10.",
    "🔺 Şekil dizisi: Daire, kare, daire, kare, __. Sıradaki şekil dairedir.",
    "🧠 Mantık: Bütün kuşların kanadı vardır. Serçe kuştur. Serçenin neyi vardır? Kanadı.",
    "👀 Görsel dikkat: Bir resimdeki farklılıkları bulmak için önce büyük, sonra küçük ayrıntıları incele.",
    "🧩 Parça-bütün: Yapboz parçalarını kenar ve renklerine göre eşleştir.",
    "📏 Sıralama: 3, 7, 2, 9 sayılarını küçükten büyüğe sırala: 2, 3, 7, 9.",
    "🔍 Sınıflandırma: Elma, armut, muz ve kalem arasından farklı olanı bul: Kalem.",
    "🧮 Problem: 3 kuşun yanına 2 kuş daha geldi. Toplam kaç kuş oldu? 5.",
    "🧭 Yön bulma: Sağ, sol, ön ve arka kavramlarıyla nesnelerin yerini tarif et.",
    "🗣️ Sözel akıl yürütme: Kalem yazmak için kullanılır; makas ne için kullanılır? Kesmek için.",
    "🎯 Tahmin: Bir olayın sonucunu söylemeden önce verilen ipuçlarını değerlendir.",
    "💡 Alternatif düşünme: Bir kutuyu oyuncakları toplamak dışında hangi güvenli amaçlarla kullanabilirsin?"
)
@Composable
private fun LearningHubScreen(title: String, subtitle: String, lessons: List<String>, onComplete: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("okulum_learning", 0) }
    val progressKey = "completed_" + title.hashCode()
    var opened by remember { mutableIntStateOf(-1) }
    var completed by remember { mutableStateOf(prefs.getStringSet(progressKey, mutableSetOf<String>())?.mapNotNull { it.toIntOrNull() }?.toSet() ?: emptySet()) }
    LazyColumn(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF70D4FF), Color(0xFFE8F8FF), Color(0xFFBCEBFF)))), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { PageTitle(title, subtitle) }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F1FF))) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("🏅", fontSize = 30.sp)
                    Column(Modifier.padding(start = 10.dp)) {
                        Text("Öğrenme ilerlemesi", color = Navy, fontWeight = FontWeight.ExtraBold)
                        Text("${completed.size}/${lessons.size} etkinlik tamamlandı", color = Color(0xFF52647A), fontSize = 12.sp)
                    }
                }
            }
        }
        items(lessons.indices.toList()) { i ->
            Card(onClick = { opened = if (opened == i) -1 else i }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (i in completed) Color(0xFFE4F7EC) else Color.White)) {
                Column(Modifier.fillMaxWidth().padding(15.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (i in completed) "✅" else "📘", fontSize = 22.sp)
                        Text("Etkinlik ${i + 1}", color = Navy, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(start = 10.dp))
                        Icon(if (opened == i) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Blue)
                    }
                    if (opened == i) {
                        Text(lessons[i], color = Navy, fontSize = 15.sp, lineHeight = 23.sp, modifier = Modifier.padding(top = 12.dp))
                        Button(onClick = { if (i !in completed) { completed = completed + i; prefs.edit().putStringSet(progressKey, completed.map { it.toString() }.toSet()).apply(); onComplete() } }, modifier = Modifier.fillMaxWidth(), enabled = i !in completed) {
                            Text(if (i in completed) "Tamamlandı" else "Etkinliği tamamladım")
                        }
                    }
                }
            }
        }
        item { Text("İçerikler çocuğun yaşına ve gelişim düzeyine göre yetişkin rehberliğiyle uygulanmalıdır.", color = Color.Gray, fontSize = 11.sp) }
    }
}

@Composable
private fun GamesScreen(onAnswer: (Boolean) -> Unit) {
    var game by remember { mutableIntStateOf(0) }
    var first by remember { mutableIntStateOf(-1) }
    var second by remember { mutableIntStateOf(-1) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var message by remember { mutableStateOf("Aynı iki resmi bul!") }
    var taps by remember { mutableIntStateOf(0) }
    val cards = listOf("🍎","🚀","🐱","🌈","🐸","⚽","🍎","🚀","🐱","🌈","🐸","⚽")
    LaunchedEffect(second) {
        if (first >= 0 && second >= 0) {
            delay(650)
            val ok = cards[first] == cards[second]
            onAnswer(ok)
            if (ok) { matched = matched + first + second; message = "Süpersin! Eşleşme buldun ⭐" } else message = "Tekrar dene, başarabilirsin!"
            first = -1; second = -1
        }
    }
    LazyColumn(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF70D4FF), Color(0xFFE8F8FF), Color(0xFFBCEBFF)))), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageTitle("🎮 Oyun Bahçesi","Hafızanı, dikkatini ve düşünme becerini geliştir.") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = game == 0, onClick = { game = 0 }, label = { Text("Hafıza") })
                FilterChip(selected = game == 1, onClick = { game = 1 }, label = { Text("Mini görevler") })
            }
        }
        if (game == 0) {
            item { Text(message, color = Navy, fontWeight = FontWeight.Bold) }
            item {
                LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.height(340.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(cards) { i, symbol ->
                        val visible = i == first || i == second || i in matched
                        Card(onClick = { if (!visible && second == -1) { taps++; if (first == -1) first = i else second = i } }, modifier = Modifier.aspectRatio(1f), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (visible) Color(0xFFE3F4FF) else Blue)) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(if (visible) symbol else "❔", fontSize = 30.sp) }
                        }
                    }
                }
            }
            item { Text("Bulunan çift: ${matched.size / 2}/6  •  Hamle: $taps", color = Navy, fontWeight = FontWeight.Bold) }
            item { if (matched.size == cards.size) Text("🏆 Harika! Tüm kartları eşleştirdin.", color = Green, fontWeight = FontWeight.ExtraBold) }
            item { OutlinedButton(onClick = { first = -1; second = -1; matched = emptySet(); taps = 0; message = "Aynı iki resmi bul!" }, modifier = Modifier.fillMaxWidth()) { Text("Oyunu yeniden başlat") } }
        } else {
            item { MiniTask("🔺 Şekil avcısı","Üç kenarı olan şekil hangisidir?",listOf("Daire","Üçgen","Kare"),1,onAnswer) }
            item { MiniTask("🔢 Sayı dizisi","5, 10, 15, ... sıradaki sayı?",listOf("16","18","20"),2,onAnswer) }
            item { MiniTask("🎨 Renk bilgisi","Mavi ve sarı karışınca hangi renk oluşur?",listOf("Yeşil","Mor","Turuncu"),0,onAnswer) }
            item { MiniTask("🐾 Hayvanlar","Hangisi yumurtlayarak çoğalır?",listOf("Kedi","Tavuk","Köpek"),1,onAnswer) }
        }
    }
}

@Composable
private fun MiniTask(title: String, question: String, options: List<String>, answer: Int, onAnswer: (Boolean) -> Unit) {
    var selected by remember { mutableIntStateOf(-1) }
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(15.dp)) {
            Text(title, color = Purple, fontWeight = FontWeight.ExtraBold)
            Text(question, color = Navy, modifier = Modifier.padding(vertical = 8.dp))
            options.forEachIndexed { i, option ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { selected = i }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected == i, onClick = { selected = i })
                    Text(option, color = Navy)
                }
            }
            Button(onClick = { if (selected >= 0) onAnswer(selected == answer) }, enabled = selected >= 0, modifier = Modifier.fillMaxWidth()) { Text("Kontrol et") }
        }
    }
}

@Composable
private fun QuizScreen(onAnswer: (Boolean) -> Unit) {
    var category by remember { mutableStateOf("Tümü") }
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var checked by remember { mutableStateOf(false) }
    val categories = listOf("Tümü","Türkçe","Matematik","Fen","İngilizce","Dikkat","İslami Bilgi")
    val filtered = quizzes.filter { category == "Tümü" || it.subject == category }
    val q = filtered[index.coerceIn(0, filtered.lastIndex)]
    LazyColumn(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF70D4FF), Color(0xFFE8F8FF), Color(0xFFBCEBFF)))), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageTitle("🧠 Bilgi ve Zekâ","Farklı alanlarda soruları çöz, yeni bilgiler öğren.") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                categories.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { c -> FilterChip(selected = category == c, onClick = { category = c; index = 0; selected = -1; checked = false }, label = { Text(c, fontSize = 11.sp) }) }
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "${q.subject} • Soru ${index + 1}/${filtered.size}",
                        color = Purple, fontWeight = FontWeight.Bold, fontSize = 14.sp
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFEAF5FF),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text(
                            text = q.question,
                            color = Navy,
                            fontSize = when {
                                q.question.length > 115 -> 17.sp
                                q.question.length > 75 -> 18.sp
                                else -> 21.sp
                            },
                            lineHeight = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            softWrap = true,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp)
                        )
                    }
                    q.options.forEachIndexed { i, option ->
                        val bg = if (checked && i == q.answer) Color(0xFFDDF7E9) else if (selected == i) Sky else PageBg
                        Surface(
                            color = bg,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                .clickable(enabled = !checked) { selected = i }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected == i, onClick = { if (!checked) selected = i })
                                Text(
                                    text = option,
                                    color = Navy,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    lineHeight = 21.sp,
                                    softWrap = true,
                                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                                )
                            }
                        }
                    }
                    if (checked) Text(if (selected == q.answer) "Doğru cevap! ⭐" else "Doğru cevap: ${q.options[q.answer]}", color = if (selected == q.answer) Green else Pink, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                    if (checked) Text("İpucu: ${q.hint}", color = Color(0xFF64748B), fontSize = 12.sp)
                    Button(onClick = {
                        if (!checked && selected >= 0) { checked = true; onAnswer(selected == q.answer) }
                        else if (checked) { index = (index + 1) % filtered.size; selected = -1; checked = false }
                    }, enabled = checked || selected >= 0, modifier = Modifier.fillMaxWidth()) { Text(if (checked) "Sonraki soru" else "Cevabı kontrol et") }
                }
            }
        }
    }
}

@Composable
private fun IslamicScreen() {
    LazyColumn(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF70D4FF), Color(0xFFE8F8FF), Color(0xFFBCEBFF)))), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { PageTitle("🌙 Değerler ve İslami Eğitim","Güzel ahlakı, paylaşmayı ve temel bilgileri öğren.") }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F7ED))) {
                Column(Modifier.padding(16.dp)) {
                    Text("🤲 Güzel davranışlar", color = Navy, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("Doğruluk • Merhamet • Saygı • Temizlik • Yardımlaşma", color = Color(0xFF386B57), modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
        items(islamicLessons.size) { i ->
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(listOf("📿","🤝","💚","🐾","🎁","🧼","🌼","👨‍👩‍👧","🫶","💧")[i], fontSize = 28.sp)
                    Text(islamicLessons[i], color = Navy, modifier = Modifier.padding(start = 12.dp))
                }
            }
        }
        item {
            Text("Not: Bu bölüm çocuklara yönelik temel değerler eğitimi içindir. Ayrıntılı dinî hükümler için aile ve öğretmen rehberliği esas alınmalıdır.", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Composable
private fun ReportScreen(completed: Int, correct: Int, attempts: Int, stars: Int) {
    val context = LocalContext.current
    val rate = if (attempts == 0) 0 else correct * 100 / attempts
    LazyColumn(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF70D4FF), Color(0xFFE8F8FF), Color(0xFFBCEBFF)))), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageTitle("📈 Gelişim Raporu","Bu cihazda kaydedilen öğrenme ilerlemesi.") }
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.horizontalGradient(listOf(Blue, Purple))).padding(20.dp)) {
                Column {
                    Text("Genel başarı", color = Color.White.copy(alpha = .85f))
                    Text("%$rate", color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Black)
                    LinearProgressIndicator(progress = { rate / 100f }, modifier = Modifier.fillMaxWidth(), color = Yellow, trackColor = Color.White.copy(alpha = .25f))
                }
            }
        }
        item { ReportMetric("Tamamlanan etkinlik", completed.toString(), "📚", Sky) }
        item { ReportMetric("Doğru cevap", correct.toString(), "✅", Color(0xFFE3F7ED)) }
        item { ReportMetric("Toplam deneme", attempts.toString(), "🎯", Color(0xFFFFF0D7)) }
        item { ReportMetric("Kazanılan yıldız", stars.toString(), "⭐", Color(0xFFFFF4CC)) }
        item {
            Button(onClick = {
                val reportText = "OKULUM GELİŞİM RAPORU\nTamamlanan etkinlik: $completed\nDoğru cevap: $correct\nToplam deneme: $attempts\nBaşarı oranı: %$rate\nYıldız: $stars"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Okulum gelişim raporu")
                    putExtra(Intent.EXTRA_TEXT, reportText)
                }
                context.startActivity(Intent.createChooser(sendIntent, "Gelişim raporunu paylaş"))
            }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Share, null)
                Spacer(Modifier.width(8.dp))
                Text("Gelişim raporunu paylaş")
            }
        }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Gelişim önerisi", color = Navy, fontWeight = FontWeight.ExtraBold)
                    Text(if (attempts == 0) "İlk etkinliğini tamamla; gelişim grafiğin burada oluşmaya başlayacak." else if (rate >= 80) "Harika ilerliyorsun! Yeni seviyelerde etkinlikler çözmeye devam et." else "Her gün kısa tekrarlar yap. Yanlış cevaplarını yeniden çalışmak öğrenmeni güçlendirir.", color = Color(0xFF64748B), modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}

@Composable
private fun ReportMetric(label: String, value: String, emoji: String, tint: Color) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = tint)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 30.sp)
            Column(Modifier.weight(1f).padding(start = 14.dp)) { Text(label, color = Navy); Text(value, color = Navy, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold) }
        }
    }
}

@Composable
private fun ParentScreen(name: String, onName: (String) -> Unit, completed: Int, correct: Int, attempts: Int) {
    var edited by remember(name) { mutableStateOf(name) }
    LazyColumn(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF70D4FF), Color(0xFFE8F8FF), Color(0xFFBCEBFF)))), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageTitle("👨‍👩‍👧 Ebeveyn Paneli","Çocuğunuzun öğrenme deneyimini takip edin.") }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Text("Öğrenci bilgisi", color = Navy, fontWeight = FontWeight.ExtraBold)
                    OutlinedTextField(value = edited, onValueChange = { edited = it }, label = { Text("Çocuğun adı") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Button(onClick = { onName(edited.ifBlank { "Küçük Kaşif" }) }, modifier = Modifier.fillMaxWidth()) { Text("Bilgileri kaydet") }
                }
            }
        }
        item { ReportMetric("Tamamlanan etkinlik", completed.toString(), "📚", Sky) }
        item { ReportMetric("Doğru cevap", correct.toString(), "✅", Color(0xFFE3F7ED)) }
        item { ReportMetric("Deneme", attempts.toString(), "🎯", Color(0xFFFFF0D7)) }
        item {
            Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFECE7FF))) {
                Column(Modifier.padding(16.dp)) {
                    Text("Ebeveyn rehberi", color = Navy, fontWeight = FontWeight.ExtraBold)
                    Text("• Kısa ve düzenli çalışma araları verin.\n• Çabayı övün, hataları öğrenme fırsatı görün.\n• Ekran kullanımını yaşa uygun sürelerle sınırlandırın.\n• Çocuğunuzla birlikte kitap okuyun.", color = Navy, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}
