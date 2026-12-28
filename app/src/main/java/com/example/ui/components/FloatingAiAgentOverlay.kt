package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiChatTurn
import com.example.ai.AiStudyRepository
import com.example.ui.AcademicCatalogState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private data class AiUiMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val isSample: Boolean = false
)

/**
 * Global draggable floating 24x7 AI Human-Robot companion overlay.
 * Can be smoothly dragged anywhere on screen (snaps gently to the nearest left/right edge)
 * and tapped to open the 24x7 AI chat panel backed by [AiStudyRepository].
 */
@Composable
fun FloatingAiAgentOverlay(
    aiRepository: AiStudyRepository,
    catalog: AcademicCatalogState,
    currentLanguage: String,
    studentName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var isChatOpen by remember { mutableStateOf(false) }
    var isThinking by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var autoSpeak by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("") }
    var nextMsgId by remember { mutableStateOf(2L) }

    val initialGreeting = remember(studentName, currentLanguage, aiRepository.isLiveAiConnected) {
        val safeName = studentName.ifBlank { if (currentLanguage == "bn") "বন্ধু" else "Student" }
        if (aiRepository.isLiveAiConnected) {
            if (currentLanguage == "bn") {
                "নমস্কার $safeName! আমি আপনার ২৪×৭ **ENVS / AEC® Live AI Human রোবট** 🤖\nযেকোনো প্রশ্ন করুন—পড়াশোনা, ENVS, AEC1, দর্শন, রাষ্ট্রবিজ্ঞান, অঙ্ক, ইংরেজি বা সাধারণ জ্ঞান—আমি সরাসরি লাইভ Gemini AI দিয়ে উত্তর দেব! আমাকে স্ক্রিনের যেকোনো পাশে টেনে সরিয়ে রাখতে পারেন।"
            } else {
                "Hi $safeName! I'm your 24×7 **ENVS / AEC® Live AI Human robot** 🤖\nAsk me anything—study notes, ENVS, AEC1, Philosophy, Political Science, coding, writing, or general questions—and I'll answer live with Gemini AI! Drag me to any side of your screen anytime."
            }
        } else {
            if (currentLanguage == "bn") {
                "নমস্কার $safeName! আমি আপনার ২৪×৭ **ENVS / AEC® AI Human রোবট** 🤖\nযেকোনো প্রশ্ন লিখুন বা আমাকে স্ক্রিনের যেকোনো পাশে টেনে সরিয়ে রাখুন।\n\n(নোট: লাইভ Gemini AI উত্তরের জন্য Firebase AI Logic প্রয়োজন; এখন নমুনা উত্তর ও আপনার অ্যাপের সংরক্ষিত নোট থেকে সাহায্য করছি।)"
            } else {
                "Hi $safeName! I'm your 24×7 **ENVS / AEC® AI Human robot** 🤖\nAsk me anything or drag me to any side of your screen.\n\n(Note: Live Gemini AI answers require Firebase AI Logic; currently using clearly labeled sample responses & your saved app notes.)"
            }
        }
    }

    val messages = remember {
        mutableStateListOf(
            AiUiMessage(
                id = 1L,
                isUser = false,
                text = initialGreeting,
                isSample = !aiRepository.isLiveAiConnected
            )
        )
    }

    // On-device TextToSpeech for optional AI voice read-aloud
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val loc = if (currentLanguage == "bn") Locale("bn", "IN") else Locale.US
                engine?.language = loc
                ttsEngine = engine
            }
        }
        onDispose {
            engine?.stop()
            engine?.shutdown()
        }
    }

    fun speakText(text: String) {
        val cleaned = text.replace("**", "").replace("*", "")
        val tts = ttsEngine ?: return
        isSpeaking = true
        tts.speak(cleaned.take(600), TextToSpeech.QUEUE_FLUSH, null, "ai_reply")
        scope.launch {
            kotlinx.coroutines.delay((cleaned.length * 45L).coerceIn(1800L, 12000L))
            isSpeaking = false
        }
    }

    fun searchLocalKnowledge(query: String): List<Pair<String, String>> {
        val tokens = query.lowercase()
            .split(Regex("[\\s,?.!;:\"'()•]+"))
            .filter { it.length >= 3 }
        if (tokens.isEmpty()) return emptyList()

        val matches = mutableListOf<Pair<Int, Pair<String, String>>>()
        catalog.approvedQuestions.forEach { q ->
            val hay = "${q.questionText} ${q.answerText} ${q.bnQuestion.orEmpty()} ${q.bnAnswer.orEmpty()}".lowercase()
            val score = tokens.count { it in hay }
            if (score > 0) {
                val title = q.questionText.take(110)
                val body = q.answerText.take(260)
                matches.add(score to (title to body))
            }
        }
        catalog.approvedMaterials.forEach { m ->
            val hay = "${m.title} ${m.summary} ${m.revisionSummary}".lowercase()
            val score = tokens.count { it in hay }
            if (score > 0) {
                matches.add(score to (m.title.take(110) to m.summary.take(260)))
            }
        }
        return matches.sortedByDescending { it.first }.take(3).map { it.second }
    }

    fun sendMessage(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isEmpty() || isThinking) return
        inputText = ""
        messages.add(AiUiMessage(id = nextMsgId++, isUser = true, text = query))
        isThinking = true
        val streamingMsgId = nextMsgId++
        var addedStreamingBubble = false
        scope.launch {
            val historyTurns = messages.dropLast(1).takeLast(8).map {
                AiChatTurn(isUser = it.isUser, text = it.text)
            }
            val snippets = searchLocalKnowledge(query)
            var latestReply = ""
            try {
                aiRepository.askAgentStream(
                    question = query,
                    history = historyTurns,
                    language = currentLanguage,
                    localKnowledgeSnippets = snippets
                ).collect { partial ->
                    latestReply = partial
                    if (!addedStreamingBubble) {
                        isThinking = false
                        addedStreamingBubble = true
                        messages.add(
                            AiUiMessage(
                                id = streamingMsgId,
                                isUser = false,
                                text = partial,
                                isSample = !aiRepository.isLiveAiConnected
                            )
                        )
                    } else {
                        val idx = messages.indexOfFirst { it.id == streamingMsgId }
                        if (idx >= 0) {
                            messages[idx] = messages[idx].copy(text = partial)
                        }
                    }
                }
                isThinking = false
                if (latestReply.isNotBlank() && autoSpeak) {
                    speakText(latestReply)
                }
            } catch (e: TimeoutCancellationException) {
                isThinking = false
                messages.add(
                    AiUiMessage(
                        id = nextMsgId++,
                        isUser = false,
                        text = if (currentLanguage == "bn") {
                            "উত্তর আসতে সময় বেশি লাগছে। অনুগ্রহ করে আবার চেষ্টা করুন।"
                        } else {
                            "Response timed out. Please try again."
                        },
                        isSample = false
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (err: Exception) {
                isThinking = false
                val errText = err.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Unable to reach AI right now. Please check your internet connection and try again."
                messages.add(
                    AiUiMessage(
                        id = nextMsgId++,
                        isUser = false,
                        text = errText,
                        isSample = false
                    )
                )
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val fabSizePx = with(density) { 68.dp.toPx() }
        val edgePadPx = with(density) { 10.dp.toPx() }
        val topInsetPx = WindowInsets.statusBars.getTop(density).toFloat() + with(density) { 68.dp.toPx() }
        val bottomInsetPx = WindowInsets.navigationBars.getBottom(density).toFloat() + with(density) { 104.dp.toPx() }

        val maxWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(fabSizePx + 20f)
        val maxHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(fabSizePx + topInsetPx + bottomInsetPx)

        val minX = edgePadPx
        val maxX = (maxWidthPx - fabSizePx - edgePadPx).coerceAtLeast(minX)
        val minY = topInsetPx.coerceAtMost(maxHeightPx - fabSizePx - edgePadPx)
        val maxY = (maxHeightPx - fabSizePx - bottomInsetPx).coerceAtLeast(minY)

        val offsetX = remember { Animatable(maxX) }
        val offsetY = remember { Animatable((maxY - with(density) { 64.dp.toPx() }).coerceIn(minY, maxY)) }
        var hasInitializedPos by remember { mutableStateOf(false) }

        LaunchedEffect(maxX, maxY) {
            if (!hasInitializedPos) {
                offsetX.snapTo(maxX)
                offsetY.snapTo((maxY - with(density) { 52.dp.toPx() }).coerceIn(minY, maxY))
                hasInitializedPos = true
            } else {
                offsetX.snapTo(offsetX.value.coerceIn(minX, maxX))
                offsetY.snapTo(offsetY.value.coerceIn(minY, maxY))
            }
        }

        // Draggable Floating AI Human-Robot Orb
        if (!isChatOpen) {
            Box(
                modifier = Modifier
                    .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                    .size(68.dp)
                    .pointerInput(minX, maxX, minY, maxY) {
                        detectDragGestures(
                            onDragEnd = {
                                val targetX = if (offsetX.value + fabSizePx / 2f < maxWidthPx / 2f) minX else maxX
                                scope.launch {
                                    offsetX.animateTo(
                                        targetValue = targetX,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    offsetX.snapTo((offsetX.value + dragAmount.x).coerceIn(minX, maxX))
                                    offsetY.snapTo((offsetY.value + dragAmount.y).coerceIn(minY, maxY))
                                }
                            }
                        )
                    }
                    .clip(CircleShape)
                    .clickable { isChatOpen = true }
                    .testTag("floating_ai_robot_button"),
                contentAlignment = Alignment.Center
            ) {
                AiHumanRobotAvatar(
                    size = 64.dp,
                    isThinking = isThinking,
                    isSpeaking = isSpeaking
                )
                // Live 24x7 emerald pill badge anchored at bottom center
                Surface(
                    color = Color(0xFF041438),
                    shape = RoundedCornerShape(99.dp),
                    border = BorderStroke(1.dp, Color(0xFF34D399)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF34D399))
                        )
                        Text(
                            text = "24×7",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFE57F),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Full 24x7 AI Human Chat Overlay Card
        AnimatedVisibility(
            visible = isChatOpen,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.92f, animationSpec = tween(220, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.92f, animationSpec = tween(160))
        ) {
            BackHandler { isChatOpen = false }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .imePadding()
                    .clickable(onClick = { isChatOpen = false }),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    color = Color.Transparent,
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(
                        1.6.dp,
                        Brush.linearGradient(
                            listOf(Color(0xFF00F5D4), Color(0xFFFFE57F), Color(0xFFFF5DB1), Color(0xFF818CF8))
                        )
                    ),
                    shadowElevation = 18.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .heightIn(min = 380.dp, max = 600.dp)
                        .padding(12.dp)
                        .clickable(enabled = false) {}
                        .testTag("ai_agent_chat_sheet")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF06163C), Color(0xFF0D1D52), Color(0xFF14113B))
                                )
                            )
                    ) {
                        // Premium AI Human Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF09235B), Color(0xFF1D1554), Color(0xFF09235B))
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AiHumanRobotAvatar(
                                size = 46.dp,
                                isThinking = isThinking,
                                isSpeaking = isSpeaking
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI Human • 24×7",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (aiRepository.isLiveAiConnected) Color(0xFF34D399) else Color(0xFFFBBF24))
                                    )
                                    Text(
                                        text = if (aiRepository.isLiveAiConnected) "Live Gemini Connected" else "Sample Mode • Drag Orb Anytime",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = Color(0xFFBAE6FD)
                                    )
                                }
                            }
                            IconButton(onClick = { autoSpeak = !autoSpeak }) {
                                Icon(
                                    imageVector = if (autoSpeak) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                    contentDescription = if (autoSpeak) "Disable Voice Read-Aloud" else "Enable Voice Read-Aloud",
                                    tint = if (autoSpeak) Color(0xFF34D399) else Color(0xFF94A3B8)
                                )
                            }
                            IconButton(onClick = {
                                messages.clear()
                                messages.add(
                                    AiUiMessage(
                                        id = nextMsgId++,
                                        isUser = false,
                                        text = initialGreeting,
                                        isSample = !aiRepository.isLiveAiConnected
                                    )
                                )
                            }) {
                                Icon(
                                    imageVector = Icons.Default.DeleteSweep,
                                    contentDescription = "Clear chat",
                                    tint = Color(0xFFFBCFE8)
                                )
                            }
                            IconButton(
                                onClick = { isChatOpen = false },
                                modifier = Modifier.testTag("close_ai_agent_chat")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Minimize AI Human",
                                    tint = Color.White
                                )
                            }
                        }

                        // Required transparent Firebase notice banner
                        if (!aiRepository.isLiveAiConnected) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF78350F).copy(alpha = 0.55f))
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color(0xFFFDE68A),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (currentLanguage == "bn") {
                                        "লাইভ Gemini AI উত্তর পেতে Firebase প্রয়োজন — এখন নমুনা উত্তর ও আপনার সংরক্ষিত নোট দেখানো হচ্ছে।"
                                    } else {
                                        "Live Gemini AI requires Firebase — currently showing clearly labeled sample responses & your saved notes."
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color(0xFFFEF3C7)
                                )
                            }
                        }

                        // Quick Prompt Chips
                        val quickPrompts = if (currentLanguage == "bn") {
                            listOf("ENVS প্রশ্ন", "AEC1 Break Break Break", "Philosophy নোট", "Political Science", "স্থিতিশীল উন্নয়ন কী?")
                        } else {
                            listOf("ENVS notes", "Break, Break, Break", "Philosophy Minor", "Political Science", "Study tips")
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            quickPrompts.forEach { chipText ->
                                Surface(
                                    color = Color(0xFF1E293B).copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(99.dp),
                                    border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .clickable { sendMessage(chipText) }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = chipText,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFE0F2FE)
                                        )
                                    }
                                }
                            }
                        }

                        // Chat Message List
                        val listState = rememberLazyListState()
                        LaunchedEffect(messages.size, isThinking) {
                            if (messages.isNotEmpty()) {
                                listState.animateScrollToItem(messages.lastIndex)
                            }
                        }

                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f, fill = true)
                                .fillMaxWidth()
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    Surface(
                                        color = if (msg.isUser) Color(0xFF2563EB) else Color(0xFF112255),
                                        shape = RoundedCornerShape(
                                            topStart = 18.dp,
                                            topEnd = 18.dp,
                                            bottomStart = if (msg.isUser) 18.dp else 4.dp,
                                            bottomEnd = if (msg.isUser) 4.dp else 18.dp
                                        ),
                                        border = BorderStroke(
                                            1.dp,
                                            if (msg.isUser) Color(0xFF93C5FD).copy(alpha = 0.65f) else Color(0xFF00F5D4).copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier.widthIn(max = 310.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (!msg.isUser && msg.isSample) {
                                                Surface(
                                                    color = Color(0xFF78350F).copy(alpha = 0.85f),
                                                    shape = RoundedCornerShape(99.dp)
                                                ) {
                                                    Text(
                                                        text = if (currentLanguage == "bn") "নমুনা উত্তর" else "Sample Response",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFFDE68A),
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = msg.text.replace("**", ""),
                                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                                color = Color.White
                                            )
                                            if (!msg.isUser) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    IconButton(
                                                        onClick = {
                                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                            cm.setPrimaryClip(ClipData.newPlainText("AI Answer", msg.text))
                                                            Toast.makeText(context, "Copied!", Toast.LENGTH_SHORT).show()
                                                        }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.ContentCopy,
                                                            contentDescription = "Copy answer",
                                                            tint = Color(0xFF93C5FD),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                    IconButton(onClick = { speakText(msg.text) }) {
                                                        Icon(
                                                            imageVector = Icons.Default.VolumeUp,
                                                            contentDescription = "Read answer aloud",
                                                            tint = Color(0xFF6EE7B7),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (isThinking) {
                                item(key = "typing_indicator") {
                                    TypingDotsBubble()
                                }
                            }
                        }

                        // Input Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF040E2A))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { inputText = it },
                                placeholder = {
                                    Text(
                                        text = if (currentLanguage == "bn") "যেকোনো প্রশ্ন লিখুন..." else "Ask anything 24×7...",
                                        color = Color(0xFF94A3B8),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(99.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF00F5D4),
                                    unfocusedBorderColor = Color(0xFF334155),
                                    focusedContainerColor = Color(0xFF0F1E4A),
                                    unfocusedContainerColor = Color(0xFF0F1E4A)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_agent_input_field")
                            )
                            Surface(
                                color = Color.Transparent,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF00F5D4), Color(0xFF38BDF8), Color(0xFFFF5DB1))
                                        )
                                    )
                                    .clickable(enabled = inputText.isNotBlank() && !isThinking) {
                                        sendMessage(inputText)
                                    }
                                    .testTag("ai_agent_send_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send question",
                                        tint = Color(0xFF041438),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TypingDotsBubble() {
    val inf = rememberInfiniteTransition(label = "ai_typing_dots")
    val p = inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dots_phase"
    ).value

    Surface(
        color = Color(0xFF112255),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF00F5D4).copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(0f, 0.33f, 0.66f).forEach { offset ->
                val active = ((p + offset) % 1f) < 0.5f
                Box(
                    modifier = Modifier
                        .size(if (active) 7.dp else 5.dp)
                        .clip(CircleShape)
                        .background(if (active) Color(0xFF00F5D4) else Color(0xFF64748B))
                )
            }
        }
    }
}
