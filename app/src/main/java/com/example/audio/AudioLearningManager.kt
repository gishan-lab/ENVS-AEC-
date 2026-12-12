package com.example.audio

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

data class AudioSegment(
    val label: String,
    val text: String
)

data class AudioPlaybackState(
    val isReady: Boolean = false,
    val isSpeaking: Boolean = false,
    val currentIndex: Int = 0,
    val totalSegments: Int = 0,
    val currentLabel: String = "",
    val speechRate: Float = 1.0f,
    val statusNote: String? = null
)

class AudioLearningManager(context: Context) {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var segments: List<AudioSegment> = emptyList()
    private var activeLanguage: AppLanguage = AppLanguage.ENGLISH
    private var autoAdvanceToken = 0

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                val ready = status == TextToSpeech.SUCCESS
                _state.value = _state.value.copy(
                    isReady = ready,
                    statusNote = if (ready) null else "Text-to-Speech voice engine unavailable on this device."
                )
            }
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}

                override fun onDone(utteranceId: String?) {
                    val token = autoAdvanceToken
                    mainHandler.post {
                        if (token == autoAdvanceToken && _state.value.isSpeaking) {
                            val nextIdx = _state.value.currentIndex + 1
                            if (nextIdx < segments.size) {
                                speakAtIndex(nextIdx)
                            } else {
                                _state.value = _state.value.copy(
                                    isSpeaking = false,
                                    currentLabel = "Completed listening"
                                )
                            }
                        }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    mainHandler.post {
                        _state.value = _state.value.copy(
                            isSpeaking = false,
                            statusNote = "Unable to play audio for this section."
                        )
                    }
                }
            })
        } catch (_: Exception) {
            _state.value = AudioPlaybackState(
                isReady = false,
                statusNote = "Text-to-Speech engine unavailable."
            )
        }
    }

    fun playSegments(
        newSegments: List<AudioSegment>,
        language: AppLanguage,
        startIndex: Int = 0
    ) {
        val cleaned = newSegments.filter { it.text.isNotBlank() }
        if (cleaned.isEmpty()) {
            _state.value = _state.value.copy(statusNote = "Nothing readable to play in this section.")
            return
        }
        segments = cleaned
        activeLanguage = language
        val safeStart = startIndex.coerceIn(0, segments.lastIndex)
        speakAtIndex(safeStart)
    }

    private fun speakAtIndex(index: Int) {
        val engine = tts
        if (engine == null || !_state.value.isReady) {
            _state.value = _state.value.copy(
                isSpeaking = false,
                statusNote = "Device TTS voice not initialized yet."
            )
            return
        }
        val seg = segments.getOrNull(index) ?: return
        val locale = when (activeLanguage) {
            AppLanguage.ENGLISH -> Locale("en", "IN")
            AppLanguage.BENGALI -> Locale("bn", "IN")
            AppLanguage.HINDI -> Locale("hi", "IN")
        }
        val langResult = engine.setLanguage(locale)
        val note = if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.ENGLISH)
            "Device lacks ${activeLanguage.nativeLabel} TTS voice pack; using default voice."
        } else null

        engine.setSpeechRate(_state.value.speechRate)
        autoAdvanceToken++
        val utteranceId = "audio_seg_${autoAdvanceToken}_$index"
        _state.value = _state.value.copy(
            isSpeaking = true,
            currentIndex = index,
            totalSegments = segments.size,
            currentLabel = seg.label,
            statusNote = note
        )
        // Split very long passages into 3500-char safe chunks if needed; TextToSpeech max is ~4000 chars
        val chunks = seg.text.chunked(3200)
        chunks.forEachIndexed { chunkIdx, chunk ->
            val mode = if (chunkIdx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val uid = if (chunkIdx == chunks.lastIndex) utteranceId else "${utteranceId}_part_$chunkIdx"
            engine.speak(chunk, mode, null, uid)
        }
    }

    fun stop() {
        autoAdvanceToken++
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _state.value = _state.value.copy(isSpeaking = false)
    }

    fun next() {
        if (segments.isEmpty()) return
        val nextIdx = (_state.value.currentIndex + 1).coerceAtMost(segments.lastIndex)
        speakAtIndex(nextIdx)
    }

    fun previous() {
        if (segments.isEmpty()) return
        val prevIdx = (_state.value.currentIndex - 1).coerceAtLeast(0)
        speakAtIndex(prevIdx)
    }

    fun cycleSpeed() {
        val rates = listOf(0.75f, 1.0f, 1.25f, 1.5f)
        val curIdx = rates.indexOfFirst { kotlin.math.abs(it - _state.value.speechRate) < 0.05f }
        val nextRate = rates[(curIdx + 1) % rates.size]
        _state.value = _state.value.copy(speechRate = nextRate)
        if (_state.value.isSpeaking) {
            speakAtIndex(_state.value.currentIndex)
        }
    }

    fun release() {
        autoAdvanceToken++
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }
}

@Composable
fun rememberAudioLearningManager(): AudioLearningManager {
    val context = LocalContext.current
    val manager = remember(context) { AudioLearningManager(context) }
    DisposableEffect(manager) {
        onDispose { manager.release() }
    }
    return manager
}

@Composable
fun AudioLearningPlayerBar(
    title: String,
    segments: List<AudioSegment>,
    language: AppLanguage,
    manager: AudioLearningManager,
    onPlaybackStarted: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val playback by manager.state.collectAsState()

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A2463)),
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth().testTag("audio_learning_bar")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = Color(0xFFF7C331),
                        shape = CircleShape,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (playback.isSpeaking) Icons.Default.GraphicEq else Icons.Default.Headphones,
                                contentDescription = "Audio Learning",
                                tint = Color(0xFF071D4E),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                playback.isSpeaking -> "Speaking (${playback.currentIndex + 1}/${playback.totalSegments}): ${playback.currentLabel}"
                                playback.currentLabel.isNotBlank() -> playback.currentLabel
                                else -> "Audio Learning • Text-to-Speech (${language.nativeLabel})"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD6E4FF),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                AssistChip(
                    onClick = { manager.cycleSpeed() },
                    label = {
                        Text(
                            text = "${playback.speechRate}x",
                            color = Color(0xFFF7C331),
                            fontWeight = FontWeight.Bold
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Color(0xFF143B8F)
                    ),
                    border = null
                )
            }

            if (playback.totalSegments > 0 && playback.isSpeaking) {
                LinearProgressIndicator(
                    progress = { (playback.currentIndex + 1).toFloat() / playback.totalSegments.coerceAtLeast(1) },
                    color = Color(0xFFF7C331),
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = { manager.previous() },
                    enabled = playback.isSpeaking && playback.currentIndex > 0,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous audio section")
                }

                Button(
                    onClick = {
                        if (playback.isSpeaking) {
                            manager.stop()
                        } else {
                            onPlaybackStarted()
                            manager.playSegments(segments, language)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (playback.isSpeaking) Color(0xFFD93025) else Color(0xFFF7C331),
                        contentColor = if (playback.isSpeaking) Color.White else Color(0xFF071D4E)
                    ),
                    modifier = Modifier.weight(1f).height(44.dp).testTag("audio_play_stop_button")
                ) {
                    Icon(
                        imageVector = if (playback.isSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (playback.isSpeaking) "Stop Audio" else "Listen Aloud",
                        fontWeight = FontWeight.Bold
                    )
                }

                FilledTonalIconButton(
                    onClick = { manager.next() },
                    enabled = playback.isSpeaking && playback.currentIndex < playback.totalSegments - 1,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next audio section")
                }
            }

            playback.statusNote?.let { note ->
                Text(
                    text = note,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFE082)
                )
            }
        }
    }
}
