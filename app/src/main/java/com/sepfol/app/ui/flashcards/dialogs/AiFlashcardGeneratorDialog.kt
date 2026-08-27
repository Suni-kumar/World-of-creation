package com.sepfol.app.ui.flashcards.dialogs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.ai.client.generativeai.GenerativeModel
import com.sepfol.app.domain.model.FlashCard
import com.sepfol.app.ui.components.GlassCard
import com.sepfol.app.ui.components.TagPill
import com.sepfol.app.ui.theme.RadiusL
import com.sepfol.app.ui.theme.RadiusM
import com.sepfol.app.ui.theme.RadiusS
import com.sepfol.app.ui.theme.SepFolTheme
import com.sepfol.app.ui.theme.SpacingL
import com.sepfol.app.ui.theme.SpacingM
import com.sepfol.app.ui.theme.SpacingS
import com.sepfol.app.ui.theme.SpacingXL
import com.sepfol.app.ui.theme.SpacingXS
import com.sepfol.app.ui.theme.SpacingXXS
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class GeneratedCardDraft(
    val id: String = UUID.randomUUID().toString(),
    var question: String,
    var answer: String,
    val tags: List<String>
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiFlashcardGeneratorDialog(
    apiKey: String,
    onDismiss: () -> Unit,
    onSaveDeck: (deckName: String, paletteIndex: Int, cards: List<GeneratedCardDraft>) -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val isDark = SepFolTheme.colors.isDark

    var inputText by remember { mutableStateOf("") }
    var deckTitle by remember { mutableStateOf("") }
    var cardCount by remember { mutableFloatStateOf(10f) }
    var isGenerating by remember { mutableStateOf(false) }
    var generationError by remember { mutableStateOf<String?>(null) }
    val generatedCards = remember { mutableStateListOf<GeneratedCardDraft>() }
    var step by remember { mutableIntStateOf(0) } // 0: Input Form, 1: Preview & Edit

    val infiniteTransition = rememberInfiniteTransition(label = "ai_pulse")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_glow"
    )

    fun runGeneration() {
        if (inputText.isBlank()) return
        isGenerating = true
        generationError = null

        coroutineScope.launch {
            try {
                val targetCount = cardCount.toInt().coerceIn(3, 30)
                val cards = if (apiKey.isNotBlank()) {
                    generateWithGeminiSdk(
                        apiKey = apiKey,
                        content = inputText.trim(),
                        count = targetCount
                    )
                } else {
                    generateWithLocalHeuristics(
                        content = inputText.trim(),
                        count = targetCount
                    )
                }

                if (cards.isNotEmpty()) {
                    generatedCards.clear()
                    generatedCards.addAll(cards)
                    if (deckTitle.isBlank()) {
                        deckTitle = generateSmartDeckTitle(inputText)
                    }
                    step = 1
                } else {
                    // Fallback to local heuristic if SDK produced empty results
                    val fallbackCards = generateWithLocalHeuristics(inputText.trim(), targetCount)
                    generatedCards.clear()
                    generatedCards.addAll(fallbackCards)
                    if (deckTitle.isBlank()) {
                        deckTitle = generateSmartDeckTitle(inputText)
                    }
                    step = 1
                }
            } catch (e: Exception) {
                // Seamlessly fallback to local heuristic extractor
                val fallbackCards = generateWithLocalHeuristics(inputText.trim(), cardCount.toInt().coerceIn(3, 30))
                if (fallbackCards.isNotEmpty()) {
                    generatedCards.clear()
                    generatedCards.addAll(fallbackCards)
                    if (deckTitle.isBlank()) {
                        deckTitle = generateSmartDeckTitle(inputText)
                    }
                    step = 1
                } else {
                    generationError = "Could not parse cards from text. Please add more details."
                }
            } finally {
                isGenerating = false
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SepFolTheme.colors.surface,
        shape = RoundedCornerShape(topStart = RadiusL, topEnd = RadiusL),
        modifier = modifier
            .fillMaxHeight(0.92f)
            .testTag("ai_flashcard_generator_dialog")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = SpacingL)
                .padding(bottom = SpacingXL)
        ) {
            // Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(RadiusM))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF6366F1), Color(0xFFA855F7))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(SpacingS))
                    Column {
                        Text(
                            text = if (step == 0) "AI Flashcard Generator" else "Review & Ingest Deck",
                            color = SepFolTheme.colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (apiKey.isNotBlank()) "Powered by Gemini AI" else "Offline Smart Heuristic Parser",
                            color = if (apiKey.isNotBlank()) Color(0xFF818CF8) else SepFolTheme.colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_ai_gen_dialog")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = SepFolTheme.colors.textSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(SpacingM))

            if (step == 0) {
                // Step 0: Input Prompt and Configuration
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SpacingM)
                ) {
                    item {
                        Text(
                            text = "Paste your lecture notes, syllabus concepts, textbook excerpts, or topic outline below. The AI will extract high-yield questions, answers, and smart tags.",
                            color = SepFolTheme.colors.textSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            label = { Text("Study Text / Topic Notes") },
                            placeholder = {
                                Text(
                                    "e.g., Photosynthesis converts light energy into chemical energy. Light reactions take place in the thylakoid membranes where chlorophyll absorbs light and splits water molecules (photolysis) to release O2 and produce ATP/NADPH. The Calvin Cycle occurs in the stroma where CO2 is fixed by RuBisCO into G3P.",
                                    color = SepFolTheme.colors.textMuted,
                                    fontSize = 12.sp
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .testTag("ai_input_text_field"),
                            shape = RoundedCornerShape(RadiusM),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SepFolTheme.colors.primary,
                                unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                                focusedTextColor = SepFolTheme.colors.textPrimary,
                                unfocusedTextColor = SepFolTheme.colors.textPrimary,
                                focusedContainerColor = SepFolTheme.colors.glassFill,
                                unfocusedContainerColor = SepFolTheme.colors.glassFill
                            )
                        )
                    }

                    item {
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = SpacingM
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Target Card Count",
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${cardCount.toInt()} Cards",
                                        color = SepFolTheme.colors.primary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(SpacingXS))

                                Slider(
                                    value = cardCount,
                                    onValueChange = { cardCount = it },
                                    valueRange = 3f..25f,
                                    steps = 21,
                                    colors = SliderDefaults.colors(
                                        thumbColor = SepFolTheme.colors.primary,
                                        activeTrackColor = SepFolTheme.colors.primary
                                    ),
                                    modifier = Modifier.testTag("ai_card_count_slider")
                                )
                            }
                        }
                    }

                    if (generationError != null) {
                        item {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                backgroundColor = Color(0x15EF4444),
                                borderColor = Color(0xFFEF4444).copy(alpha = 0.4f),
                                contentPadding = SpacingM
                            ) {
                                Text(
                                    text = generationError ?: "",
                                    color = Color(0xFFEF4444),
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    if (isGenerating) {
                        item {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                backgroundColor = SepFolTheme.colors.primary.copy(alpha = 0.12f * pulseGlow),
                                borderColor = SepFolTheme.colors.primary.copy(alpha = 0.6f * pulseGlow),
                                contentPadding = SpacingL
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = SepFolTheme.colors.primary,
                                        strokeWidth = 2.5.dp
                                    )
                                    Spacer(modifier = Modifier.width(SpacingM))
                                    Text(
                                        text = "Synthesizing concepts & generating smart cards...",
                                        color = SepFolTheme.colors.textPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                Button(
                    onClick = { runGeneration() },
                    enabled = inputText.trim().isNotBlank() && !isGenerating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_ai_generation_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SepFolTheme.colors.primary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(RadiusM)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(SpacingS))
                    Text(
                        text = if (isGenerating) "Synthesizing..." else "Generate Flashcards",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            } else {
                // Step 1: Preview & Edit Deck
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SpacingM)
                ) {
                    item {
                        OutlinedTextField(
                            value = deckTitle,
                            onValueChange = { deckTitle = it },
                            label = { Text("New Deck Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generated_deck_title_input"),
                            shape = RoundedCornerShape(RadiusM),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SepFolTheme.colors.primary,
                                unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                                focusedTextColor = SepFolTheme.colors.textPrimary,
                                unfocusedTextColor = SepFolTheme.colors.textPrimary
                            )
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Generated Cards (${generatedCards.size})",
                                color = SepFolTheme.colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )

                            TextButton(
                                onClick = { step = 0 },
                                modifier = Modifier.testTag("back_to_prompt_btn")
                            ) {
                                Text("Re-generate", color = SepFolTheme.colors.primary, fontSize = 12.sp)
                            }
                        }
                    }

                    itemsIndexed(generatedCards, key = { _, card -> card.id }) { index, card ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generated_card_preview_$index"),
                            contentPadding = SpacingM
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Card #${index + 1}",
                                        color = SepFolTheme.colors.textMuted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    IconButton(
                                        onClick = { generatedCards.removeAt(index) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Remove card",
                                            tint = Color(0xFFEF4444),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(SpacingXS))

                                OutlinedTextField(
                                    value = card.question,
                                    onValueChange = { card.question = it },
                                    label = { Text("Front (Question)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(RadiusS),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SepFolTheme.colors.primary,
                                        unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                                        focusedTextColor = SepFolTheme.colors.textPrimary,
                                        unfocusedTextColor = SepFolTheme.colors.textPrimary
                                    )
                                )

                                Spacer(modifier = Modifier.height(SpacingS))

                                OutlinedTextField(
                                    value = card.answer,
                                    onValueChange = { card.answer = it },
                                    label = { Text("Back (Answer)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(RadiusS),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SepFolTheme.colors.primary,
                                        unfocusedBorderColor = SepFolTheme.colors.glassBorder,
                                        focusedTextColor = SepFolTheme.colors.textPrimary,
                                        unfocusedTextColor = SepFolTheme.colors.textPrimary
                                    )
                                )

                                if (card.tags.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(SpacingS))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(SpacingXS),
                                        verticalArrangement = Arrangement.spacedBy(SpacingXS)
                                    ) {
                                        card.tags.forEach { tag ->
                                            TagPill(tag = tag)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(SpacingM))

                Button(
                    onClick = {
                        val validCards = generatedCards.filter { it.question.isNotBlank() && it.answer.isNotBlank() }
                        if (validCards.isNotEmpty()) {
                            onSaveDeck(
                                if (deckTitle.isNotBlank()) deckTitle.trim() else "AI Generated Deck",
                                0,
                                validCards
                            )
                        }
                    },
                    enabled = generatedCards.any { it.question.isNotBlank() && it.answer.isNotBlank() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("save_ai_deck_to_vault_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF10B981),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(RadiusM)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Save,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(SpacingS))
                    Text(
                        text = "Save Deck to Vault (${generatedCards.size} Cards)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

private suspend fun generateWithGeminiSdk(
    apiKey: String,
    content: String,
    count: Int
): List<GeneratedCardDraft> = withContext(Dispatchers.IO) {
    val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey
    )

    val prompt = """
        You are an expert study assistant. Create exactly $count high-yield flashcards from the following text.
        Return ONLY valid JSON formatted as a JSON Array of objects with keys:
        - "question": clear, testable question or prompt
        - "answer": concise, accurate explanation or answer
        - "tags": array of 1-3 relevant hashtag strings (e.g. ["#Biology", "#Cells"])

        Text:
        $content
    """.trimIndent()

    val response = model.generateContent(prompt)
    val responseText = response.text ?: ""
    parseFlashcardsJson(responseText)
}

private fun parseFlashcardsJson(raw: String): List<GeneratedCardDraft> {
    val cleanJson = raw
        .substringAfter("[", "")
        .let { if (it.isNotEmpty()) "[$it" else raw }
        .substringBeforeLast("]", "")
        .let { if (it.isNotEmpty()) "$it]" else raw }

    val results = mutableListOf<GeneratedCardDraft>()
    try {
        val jsonArray = JSONArray(cleanJson)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val question = obj.optString("question", "").trim()
            val answer = obj.optString("answer", "").trim()
            val tagsArray = obj.optJSONArray("tags")
            val tags = mutableListOf<String>()
            if (tagsArray != null) {
                for (j in 0 until tagsArray.length()) {
                    val tag = tagsArray.optString(j, "").trim()
                    if (tag.isNotEmpty()) {
                        tags.add(if (tag.startsWith("#")) tag else "#$tag")
                    }
                }
            }
            if (question.isNotEmpty() && answer.isNotEmpty()) {
                results.add(
                    GeneratedCardDraft(
                        question = question,
                        answer = answer,
                        tags = if (tags.isEmpty()) listOf("#Concept") else tags
                    )
                )
            }
        }
    } catch (_: Exception) {
        // Fallback to text parsing
    }
    return results
}

private fun generateWithLocalHeuristics(
    content: String,
    count: Int
): List<GeneratedCardDraft> {
    val cards = mutableListOf<GeneratedCardDraft>()
    val lines = content.lines().map { it.trim() }.filter { it.isNotBlank() }

    // 1. Definition / Key-Value split (Term: Definition or Term - Definition)
    for (line in lines) {
        if (cards.size >= count) break
        val split = when {
            line.contains(":") -> line.split(":", limit = 2)
            line.contains(" - ") -> line.split(" - ", limit = 2)
            line.contains(" = ") -> line.split(" = ", limit = 2)
            else -> null
        }

        if (split != null && split.size == 2) {
            val q = split[0].trim().removePrefix("- ").removePrefix("* ").trim()
            val a = split[1].trim()
            if (q.length in 3..100 && a.length in 5..300) {
                cards.add(
                    GeneratedCardDraft(
                        question = "What is $q?",
                        answer = a,
                        tags = listOf("#KeyTerms")
                    )
                )
            }
        }
    }

    // 2. Sentence breakdown for remaining count
    if (cards.size < count) {
        val sentences = content.split(Regex("(?<=[.!?])\\s+"))
            .map { it.trim() }
            .filter { it.length in 25..250 }

        for (s in sentences) {
            if (cards.size >= count) break
            if (cards.any { it.answer.contains(s.take(20)) }) continue

            cards.add(
                GeneratedCardDraft(
                    question = "Explain the significance: \"${s.take(60)}...\"",
                    answer = s,
                    tags = listOf("#Recall", "#StudyNotes")
                )
            )
        }
    }

    // Fallback if very short text
    if (cards.isEmpty() && content.isNotBlank()) {
        cards.add(
            GeneratedCardDraft(
                question = "Core Concept Summary",
                answer = content.take(300),
                tags = listOf("#Summary")
            )
        )
    }

    return cards
}

private fun generateSmartDeckTitle(content: String): String {
    val firstLine = content.lines().firstOrNull { it.isNotBlank() } ?: "Study Deck"
    val clean = firstLine.removePrefix("#").removePrefix("-").trim()
    return if (clean.length in 3..35) clean else "${clean.take(30)}..."
}
