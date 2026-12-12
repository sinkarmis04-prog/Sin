package com.sin.music

import android.content.ComponentName
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import java.util.concurrent.Executor

class MainActivity : ComponentActivity() {
    private var controller by mutableStateOf<MediaController?>(null)
    private var song by mutableStateOf("Choose your music")
    private var playing by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val token = SessionToken(this, ComponentName(this, MusicService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()

        future.addListener({
            controller = future.get()
        }, Executor { it.run() })

        setContent {
            SINApp(
                song = song,
                playing = playing,
                onPick = { playSong(it) },
                onPlayPause = {
                    controller?.let {
                        if (it.isPlaying) it.pause() else it.play()
                        playing = it.isPlaying
                    }
                }
            )
        }
    }

    private fun playSong(uri: Uri) {
        controller?.let {
            song = uri.lastPathSegment ?: "Local Music"
            it.setMediaItem(MediaItem.fromUri(uri))
            it.prepare()
            it.play()
            playing = true
        }
    }

    override fun onDestroy() {
        controller?.release()
        controller = null
        super.onDestroy()
    }
}

@Composable
fun SINApp(
    song: String,
    playing: Boolean,
    onPick: (Uri) -> Unit,
    onPlayPause: () -> Unit
) {
    val bg = Color(0xFF080A10)
    val accent = Color(0xFFB9C9FF)

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onPick) }

    MaterialTheme(colorScheme = darkColorScheme(primary = accent)) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(Color(0xFF263553), Color(0xFF101522), bg)
                )
            ).padding(22.dp)
        ) {
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("SIN", color = Color.White, fontSize = 32.sp,
                        fontWeight = FontWeight.Black, letterSpacing = 5.sp)
                    Text("MUSIC EXPERIENCE", color = accent, fontSize = 10.sp,
                        letterSpacing = 3.sp)

                    Spacer(Modifier.height(38.dp))

                    Text("Discover", color = Color.White, fontSize = 32.sp,
                        fontWeight = FontWeight.Bold)
                    Text("Your music, your atmosphere.",
                        color = Color.White.copy(alpha = .6f))

                    Spacer(Modifier.height(25.dp))

                    GlassCard {
                        Text("YOUR LIBRARY", color = accent, fontSize = 11.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("Music from your device", color = Color.White,
                            fontSize = 19.sp, fontWeight = FontWeight.Bold)
                        Text("Import your audio files.",
                            color = Color.White.copy(alpha = .6f))
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = {
                            picker.launch(arrayOf("audio/*"))
                        }) {
                            Text("+  Add music")
                        }
                    }
                }

                GlassCard {
                    Text("NOW PLAYING", color = accent, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(song, color = Color.White, fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, maxLines = 1)
                    Text("Local audio", color = Color.White.copy(alpha = .6f))
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = onPlayPause,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        shape = CircleShape
                    ) {
                        Text(if (playing) "Ⅱ  PAUSE" else "▶  PLAY")
                    }
                }

                Text(
                    "SIN  •  MADE FOR MUSIC",
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Color.White.copy(alpha = .4f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .background(Color.White.copy(alpha = .08f),
                RoundedCornerShape(28.dp))
            .border(1.dp, Color.White.copy(alpha = .15f),
                RoundedCornerShape(28.dp))
            .padding(22.dp),
        content = content
    )
}
