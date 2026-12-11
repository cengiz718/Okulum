package com.mehmetcengizakdag.okulum

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlinx.coroutines.delay

private val Ink = Color(0xFF172B4D)
private val Teal = Color(0xFF13A89E)
private val Canvas = Color(0xFFF5F7FB)
private val Violet = Color(0xFF8064D8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { OkulumApp() }
    }
}

private enum class Page { HOME, READING, GAME, REPORT, PARENT }
private data class Tile(val title: String, val icon: String, val tint: Color, val page: Page)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OkulumApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("okulum_progress", 0) }
    var page by remember { mutableStateOf(Page.HOME) }
    var completed by remember { mutableIntStateOf(prefs.getInt("completed", 0)) }
    var correct by remember { mutableIntStateOf(prefs.getInt("correct", 0)) }
    var attempts by remember { mutableIntStateOf(prefs.getInt("attempts", 0)) }
    var stars by remember { mutableIntStateOf(prefs.getInt("stars", 0)) }

    fun record(answerCorrect: Boolean) {
        attempts++
        completed++
        if (answerCorrect) { correct++; stars++ }
        prefs.edit().putInt("completed", completed).putInt("correct", correct)
            .putInt("attempts", attempts).putInt("stars", stars).apply()
    }

    MaterialTheme(colorScheme = lightColorScheme(primary = Teal, secondary = Violet, background = Canvas)) {
        Scaffold(
            containerColor = Canvas,
            topBar = {
                TopAppBar(
                    title = { Text("OKULUM", color = Ink, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.4.sp) },
                    navigationIcon = { Text("🌟", modifier = Modifier.padding(start = 16.dp), fontSize = 23.sp) },
                    actions = { Text("⭐ $stars", modifier = Modifier.padding(end = 18.dp), color = Ink, fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
                )
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (page) {
                    Page.HOME -> HomeScreen(stars, completed) { page = it }
                    Page.READING -> ReadingScreen({ page = Page.HOME }) { record(true) }
                    Page.GAME -> MemoryGameScreen({ page = Page.HOME }) { record(it) }
                    Page.REPORT -> ReportScreen({ page = Page.HOME }, completed, correct, attempts, stars)
                    Page.PARENT -> ParentScreen { page = Page.HOME }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(stars: Int, completed: Int, open: (Page) -> Unit) {
    val tiles = listOf(
        Tile("Okuma ve Türkçe", "📚", Color(0xFFE1F4F1), Page.READING),
        Tile("Renkli Heceleme", "🔤", Color(0xFFECE8FF), Page.READING),
        Tile("Eğitici Oyunlar", "🎮", Color(0xFFFFF0DB), Page.GAME),
        Tile("BİLSEM ve Zekâ", "🧠", Color(0xFFE4EEFF), Page.GAME),
        Tile("Dikkat ve Hafıza", "🧩", Color(0xFFFFE8ED), Page.GAME),
        Tile("Matematik", "🔢", Color(0xFFE7F5DF), Page.GAME),
        Tile("Gelişim Raporları", "📈", Color(0xFFE2F2F8), Page.REPORT),
        Tile("Ebeveyn Paneli", "👨‍👩‍👦", Color(0xFFF1EAFB), Page.PARENT)
    )
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(14.dp))
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Merhaba, küçük kaşif!", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Bugün yeni şeyler keşfetmeye hazır mısın?", color = Color.White.copy(alpha = .86f))
                    Spacer(Modifier.height(12.dp))
                    Text("⭐ $stars yıldız  •  ✓ $completed etkinlik", color = Color(0xFFFFD66B), fontWeight = FontWeight.Bold)
                }
                Text("🦊", fontSize = 54.sp)
            }
        }
        Text("Öğrenme dünyan", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 14.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 145.dp),
            contentPadding = PaddingValues(bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(tiles) { _, tile ->
                Card(
                    onClick = { open(tile.page) },
                    modifier = Modifier.height(126.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = tile.tint)
                ) {
                    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Text(tile.icon, fontSize = 32.sp)
                        Text(tile.title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadingScreen(back: () -> Unit, completed: () -> Unit) {
    val context = LocalContext.current
    var speed by remember { mutableFloatStateOf(1f) }
    var syllables by remember { mutableStateOf(true) }
    var textScale by remember { mutableFloatStateOf(1f) }
    val passage = "Ali topu aldı. Ece ile bahçede oyun oynadı. Birlikte çok eğlendiler."
    val tts = remember { TextToSpeech(context) {} }
    DisposableEffect(Unit) { onDispose { tts.stop(); tts.shutdown() } }

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        BackHeader("Okuma ve Heceleme", back)
        Card(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("🌈 Okuma zamanı", color = Teal, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Renkli hece görünümü", modifier = Modifier.weight(1f), color = Ink)
                    Switch(checked = syllables, onCheckedChange = { syllables = it })
                }
                Text(
                    if (syllables) "A-li  to-pu  al-dı.  E-ce  i-le  bah-çe-de  o-yun  oy-na-dı." else passage,
                    color = Ink, fontSize = (22 * textScale).sp, lineHeight = (34 * textScale).sp, fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))
                Text("Yazı boyutu", color = Ink)
                Slider(value = textScale, onValueChange = { textScale = it }, valueRange = .8f..1.5f)
                Text("Seslendirme hızı: %.1fx".format(speed), color = Ink)
                Slider(value = speed, onValueChange = { speed = it }, valueRange = .6f..1.5f)
                Button(
                    onClick = {
                        tts.language = Locale("tr", "TR")
                        tts.setSpeechRate(speed)
                        tts.speak(passage, TextToSpeech.QUEUE_FLUSH, null, "okulum-reading")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Metni seslendir")
                }
                OutlinedButton(onClick = { tts.stop() }, modifier = Modifier.fillMaxWidth()) { Text("Seslendirmeyi durdur") }
                Button(onClick = completed, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Violet)) {
                    Text("Okumayı tamamladım")
                }
            }
        }
    }
}

@Composable
private fun MemoryGameScreen(back: () -> Unit, answer: (Boolean) -> Unit) {
    val cards = listOf("🍎", "🚀", "🐱", "🌈", "🍎", "🚀", "🐱", "🌈")
    var first by remember { mutableIntStateOf(-1) }
    var second by remember { mutableIntStateOf(-1) }
    var matched by remember { mutableStateOf(setOf<Int>()) }
    var message by remember { mutableStateOf("Aynı iki resmi bul!") }

    LaunchedEffect(second) {
        if (first >= 0 && second >= 0) {
            delay(750)
            val isMatch = cards[first] == cards[second]
            answer(isMatch)
            if (isMatch) {
                matched = matched + first + second
                message = "Harika! Eşleştirdin. ⭐"
            } else {
                message = "Bir kez daha dene!"
            }
            first = -1
            second = -1
        }
    }

    Column(Modifier.fillMaxSize().padding(18.dp)) {
        BackHeader("Hafıza Oyunu", back)
        Text(message, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(4), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(cards) { index, symbol ->
                val visible = index == first || index == second || index in matched
                Card(
                    onClick = {
                        if (!visible && matched.size < cards.size && second == -1) {
                            if (first == -1) first = index else second = index
                        }
                    },
                    modifier = Modifier.aspectRatio(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (visible) Color(0xFFE1F4F1) else Ink)
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(if (visible) symbol else "❔", fontSize = 29.sp)
                    }
                }
            }
        }
        if (matched.size == cards.size) Text("Tebrikler! Oyunu tamamladın. 🏆", color = Teal, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
        TextButton(onClick = { first = -1; second = -1; matched = emptySet(); message = "Aynı iki resmi bul!" }) { Text("Yeniden başla") }
    }
}

@Composable
private fun ReportScreen(back: () -> Unit, completed: Int, correct: Int, attempts: Int, stars: Int) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        BackHeader("Gelişim Raporu", back)
        Text("Bu cihazda kaydedilen etkinlikler", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 14.dp))
        MetricCard("Tamamlanan etkinlik", completed.toString(), "📚")
        MetricCard("Doğru cevap", correct.toString(), "✅")
        MetricCard("Kazanılan yıldız", stars.toString(), "⭐")
        MetricCard("Doğru cevap oranı", if (attempts == 0) "Henüz veri yok" else "%${correct * 100 / attempts}", "📊")
        Text("Rapor yalnızca kaydedilmiş etkinlik verilerini gösterir. Veri olmayan alanlar boş bırakılır.", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun ParentScreen(back: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        BackHeader("Ebeveyn Paneli", back)
        Text("Ebeveyn alanı", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp))
        Text("Bu başlangıç sürümünde ebeveyn paneli bilgilendirme ekranıdır. PIN koruması, yaş ve sınıf ayarları, günlük süre sınırı ve PDF raporu sonraki geliştirme aşamasında eklenecektir.", color = Ink, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun MetricCard(label: String, value: String, emoji: String) {
    Card(Modifier.fillMaxWidth().padding(vertical = 5.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 26.sp)
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text(label, color = Ink)
                Text(value, color = Teal, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BackHeader(title: String, back: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = back) { Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = Ink) }
        Text(title, color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
    }
}
