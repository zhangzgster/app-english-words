package com.example.picturewords

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import java.util.*

data class Word(val id: String, val title: String, val category: String, val image: Int = 0)

val green = Color(0xFF31584A)
val cream = Color(0xFFF7F4EC)

val data = listOf(
    "Body parts" to listOf("head", "hair", "eye", "ear", "nose", "mouth", "neck", "shoulder", "arm", "elbow", "hand", "finger", "leg", "knee", "foot", "toe", "tongue"),
    "Clothes" to listOf("T-shirt", "shirt", "sweater", "hoodie", "jacket", "coat", "dress", "skirt", "pants", "jeans", "shorts", "socks"),
    "Footwear" to listOf("sneakers", "boots", "sandals", "slippers"),
    "Accessories" to listOf("hat", "cap", "scarf", "gloves", "belt", "glasses", "watch", "bag")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContent { PictureWordsApp() }
    }
}

@Composable
fun PictureWordsApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = context.getSharedPreferences("progress", 0)
    var category by remember { mutableStateOf(0) }
    var words by remember { mutableStateOf(data[0].second) }
    var revealed by remember { mutableStateOf(setOf<String>()) }
    var mastered by remember { mutableStateOf(prefs.getStringSet("mastered", emptySet()) ?: emptySet()) }
    var onlyUnmastered by remember { mutableStateOf(false) }
    var focus by remember { mutableStateOf(false) }
    val tts = remember { TextToSpeech(context) {} }
    val visible = words.filter { !onlyUnmastered || it !in mastered }

    MaterialTheme(colorScheme = lightColorScheme(background = cream, primary = green)) {
        Surface(color = cream) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp)
            ) {
                Text(
                    "Picture Words",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = green,
                    modifier = Modifier.padding(top = 22.dp)
                )
                Text(
                    "A little practice, every day.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Text(
                    "See it. Think it. Say it.",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = green,
                    modifier = Modifier.padding(top = 28.dp)
                )
                Text(
                    "Learn English through pictures.",
                    color = Color.DarkGray
                )
                Row(
                    Modifier.padding(vertical = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    data.forEachIndexed { index, (name, list) ->
                        FilterChip(
                            selected = category == index,
                            onClick = {
                                category = index
                                words = list
                                revealed = emptySet()
                            },
                            label = { Text(name) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "${mastered.count { it in words }} / ${words.size} mastered",
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = {
                        words = words.shuffled()
                        revealed = emptySet()
                    }) {
                        Text("⇄ Shuffle")
                    }
                }
                LinearProgressIndicator(
                    progress = {
                        if (words.isEmpty()) 0f
                        else mastered.count { it in words }.toFloat() / words.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    color = green
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Unmastered only", modifier = Modifier.weight(1f))
                    Switch(
                        checked = onlyUnmastered,
                        onCheckedChange = { onlyUnmastered = it }
                    )
                    TextButton(onClick = { focus = true }) {
                        Text("Focus practice")
                    }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(visible) { word ->
                        Card(
                            word = word,
                            open = revealed.contains(word),
                            known = word in mastered,
                            onReveal = {
                                revealed = if (word in revealed) revealed - word else revealed + word
                            },
                            onSpeak = {
                                tts.speak(word, TextToSpeech.QUEUE_FLUSH, null, "word")
                            },
                            onLearn = {
                                val n = if (word in mastered) mastered - word else mastered + word
                                mastered = n
                                prefs.edit().putStringSet("mastered", n).apply()
                            }
                        )
                    }
                }
            }
        }
        if (focus) {
            AlertDialog(
                onDismissRequest = { focus = false },
                confirmButton = {
                    TextButton(onClick = { focus = false }) {
                        Text("Close")
                    }
                },
                title = { Text("Focus practice") },
                text = {
                    Text("Use the cards one at a time in the main grid. Tap a card to reveal the word, then listen and mark it mastered.")
                }
            )
        }
    }
}

@Composable
fun Card(
    word: String,
    open: Boolean,
    known: Boolean,
    onReveal: () -> Unit,
    onSpeak: () -> Unit,
    onLearn: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clickable { onReveal() }
                    .background(Color(0xFFE7EEE7)),
                contentAlignment = Alignment.Center
            ) {
                val id = word.lowercase().replace("-", "").replace(" ", "")
                val context = androidx.compose.ui.platform.LocalContext.current
                val rid = context.resources.getIdentifier(id, "drawable", context.packageName)
                if (rid > 0) {
                    SubcomposeAsyncImage(
                        model = rid,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        error = {
                            Text("◈", fontSize = 48.sp, color = green)
                        }
                    )
                } else {
                    Text("◈", fontSize = 48.sp, color = green)
                }
            }
            Column(Modifier.padding(12.dp)) {
                Text(
                    text = if (open) word else "Ready to check?",
                    fontWeight = FontWeight.Bold,
                    color = green
                )
                Text(
                    text = if (open) "Tap the speaker to listen" else "Tap to reveal",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onSpeak, enabled = open) {
                        Icon(Icons.Default.VolumeUp, "Listen")
                    }
                    IconButton(onClick = onLearn, enabled = open) {
                        Icon(
                            imageVector = if (known) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = "Mastered",
                            tint = if (known) green else Color.Gray
                        )
                    }
                }
            }
        }
    }
}
