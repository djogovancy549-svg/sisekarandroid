package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SurveyQuestionItem
import com.example.ui.QuestionnaireViewMode
import com.example.ui.SurveyUiState
import com.example.ui.components.AspectStepChipsRow
import com.example.ui.components.RatingOptionCard
import com.example.ui.components.SurveyStepHeader
import com.example.ui.theme.Rating1Color
import com.example.ui.theme.Rating2Color
import com.example.ui.theme.Rating3Color
import com.example.ui.theme.Rating4Color

@Composable
fun QuestionnaireScreen(
    state: SurveyUiState,
    onViewModeChange: (QuestionnaireViewMode) -> Unit,
    onSelectAspect: (Int) -> Unit,
    onSelectScore: (questionId: String, score: Int) -> Unit,
    onPrevious: () -> Unit,
    onNextOrReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onPrevious)

    val questions = state.activeQuestions
    if (questions.isEmpty()) return

    val safeIndex = state.currentAspectIndex.coerceIn(0, questions.lastIndex)
    val currentQuestion = questions[safeIndex]
    val selectedScore = state.answers[currentQuestion.id]
    val progress = 0.25f + (0.65f * (state.answeredCount.toFloat() / questions.size.toFloat()))
    val isLastQuestion = safeIndex == questions.lastIndex
    var incompleteWarning by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SurveyStepHeader(
                stepTitle = "Penilaian Pelayanan",
                stepSubtitle = "Langkah 2 dari 3 • Terjawab ${state.answeredCount} dari ${questions.size} Soal",
                progressFraction = progress,
                onBackClick = onPrevious
            )

            // Control Bar: Unit info & Mode Toggle (Mode Fokus vs Daftar Lengkap)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.resolvedServiceUnit,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${state.answeredCount} / ${questions.size} terjawab",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ViewModeChip(
                            label = "Fokus",
                            icon = Icons.Default.GridView,
                            selected = state.questionnaireViewMode == QuestionnaireViewMode.CARDS,
                            onClick = { onViewModeChange(QuestionnaireViewMode.CARDS) },
                            tag = "view_mode_cards"
                        )
                        ViewModeChip(
                            label = "Semua",
                            icon = Icons.AutoMirrored.Filled.ViewList,
                            selected = state.questionnaireViewMode == QuestionnaireViewMode.LIST,
                            onClick = { onViewModeChange(QuestionnaireViewMode.LIST) },
                            tag = "view_mode_list"
                        )
                    }
                }
            }

            if (state.questionnaireViewMode == QuestionnaireViewMode.CARDS) {
                AspectStepChipsRow(
                    questionIds = questions.map { it.id },
                    currentIndex = safeIndex,
                    answeredKeys = state.answers.keys,
                    onSelectIndex = onSelectAspect
                )

                AnimatedContent(
                    targetState = currentQuestion,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "aspectCard"
                ) { q ->
                    SingleQuestionCard(
                        question = q,
                        totalQuestions = questions.size,
                        serviceUnitLabel = state.resolvedServiceUnit,
                        selectedScore = state.answers[q.id],
                        onSelectScore = { score ->
                            incompleteWarning = null
                            onSelectScore(q.id, score)
                        }
                    )
                }

                // Navigation Footer for Focus Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("questionnaire_prev_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (safeIndex == 0) "Data Diri" else "Sebelumnya",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    val canContinue = selectedScore != null && (!isLastQuestion || state.allAspectsAnswered)
                    val nextButtonText = when {
                        isLastQuestion && state.allAspectsAnswered -> "Tinjau & Kirim"
                        isLastQuestion && !state.allAspectsAnswered -> "Lengkapi Soal"
                        else -> "Selanjutnya"
                    }

                    Button(
                        onClick = onNextOrReview,
                        enabled = selectedScore != null,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(54.dp)
                            .testTag("questionnaire_next_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = nextButtonText,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isLastQuestion && canContinue) {
                                Icons.Default.FactCheck
                            } else {
                                Icons.AutoMirrored.Filled.ArrowForward
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                // Full-List Mode (All questions displayed vertically with compact 4-column emoji tiles)
                questions.forEach { q ->
                    CompactQuestionTileCard(
                        question = q,
                        selectedScore = state.answers[q.id],
                        onSelectScore = { score ->
                            incompleteWarning = null
                            onSelectScore(q.id, score)
                        }
                    )
                }

                AnimatedVisibility(visible = incompleteWarning != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = incompleteWarning.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onPrevious,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("questionnaire_prev_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Data Diri", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = {
                            if (state.allAspectsAnswered) {
                                incompleteWarning = null
                                onNextOrReview()
                            } else {
                                val missingCount = questions.count { state.answers[it.id] == null }
                                incompleteWarning = "Mohon lengkapi $missingCount pertanyaan yang belum dipilih nilainya."
                            }
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(54.dp)
                            .testTag("questionnaire_next_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Tinjau & Kirim", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.FactCheck,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ViewModeChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        shape = RoundedCornerShape(9.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SingleQuestionCard(
    question: SurveyQuestionItem,
    totalQuestions: Int,
    serviceUnitLabel: String,
    selectedScore: Int?,
    onSelectScore: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${question.targetPoint.uppercase()} • Soal ${question.number}/$totalQuestions",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = serviceUnitLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Text(
                text = question.aspek,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = question.uraian,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = question.hint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            question.options.sortedByDescending { it.value }.forEach { opt ->
                RatingOptionCard(
                    score = opt.value,
                    label = opt.label,
                    emoji = opt.emoji,
                    isSelected = selectedScore == opt.value,
                    onClick = { onSelectScore(opt.value) }
                )
            }
        }
    }
}

@Composable
private fun CompactQuestionTileCard(
    question: SurveyQuestionItem,
    selectedScore: Int?,
    onSelectScore: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (selectedScore != null) 1.5.dp else 1.dp,
            color = if (selectedScore != null) MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${question.number}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = question.aspek,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = question.uraian,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    color = if (selectedScore != null) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (selectedScore != null) "Nilai $selectedScore" else "Belum",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selectedScore != null) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onTertiaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // 4-Column Compact Emoji Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                question.options.forEach { opt ->
                    val isSelected = selectedScore == opt.value
                    val accent = when (opt.value) {
                        1 -> Rating1Color
                        2 -> Rating2Color
                        3 -> Rating3Color
                        else -> Rating4Color
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 82.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectScore(opt.value) }
                            .testTag("compact_q${question.number}_opt_${opt.value}"),
                        color = if (isSelected) accent else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) accent else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = opt.emoji, fontSize = 20.sp)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${opt.value}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Black
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Text(
                                text = opt.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
