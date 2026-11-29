package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SurveyCatalog
import com.example.ui.SurveyUiState
import com.example.ui.components.AspectStepChipsRow
import com.example.ui.components.RatingOptionCard
import com.example.ui.components.SurveyStepHeader

@Composable
fun QuestionnaireScreen(
    state: SurveyUiState,
    onSelectAspect: (Int) -> Unit,
    onSelectScore: (aspectId: String, score: Int) -> Unit,
    onPrevious: () -> Unit,
    onNextOrReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onPrevious)

    val aspects = SurveyCatalog.aspects
    val aspect = aspects[state.currentAspectIndex]
    val selectedScore = state.answers[aspect.id]
    val progress = 0.25f + (0.65f * (state.answeredCount.toFloat() / aspects.size.toFloat()))
    val isLastAspect = state.currentAspectIndex == aspects.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SurveyStepHeader(
                stepTitle = "Penilaian Pelayanan",
                stepSubtitle = "Langkah 2 dari 3 • Terjawab ${state.answeredCount} dari ${aspects.size} Aspek",
                progressFraction = progress,
                onBackClick = onPrevious
            )

            AspectStepChipsRow(
                total = aspects.size,
                currentIndex = state.currentAspectIndex,
                answeredKeys = state.answers.keys,
                onSelectIndex = onSelectAspect
            )

            AnimatedContent(
                targetState = aspect,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "aspectCard"
            ) { currentAspect ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                    text = "${currentAspect.code} • Aspek ${currentAspect.number}/${aspects.size}",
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
                                    text = state.serviceUnit,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Text(
                            text = currentAspect.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = currentAspect.question,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = currentAspect.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // 4 Rating Options (displayed 4 -> 1 or 1 -> 4; 4 -> 1 feels natural and fast!)
                        for (score in 4 downTo 1) {
                            val label = currentAspect.labels.getOrElse(score - 1) { "Skor $score" }
                            RatingOptionCard(
                                score = score,
                                label = label,
                                isSelected = selectedScore == score,
                                onClick = { onSelectScore(currentAspect.id, score) }
                            )
                        }
                    }
                }
            }

            // Navigation Footer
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
                        text = if (state.currentAspectIndex == 0) "Data Diri" else "Sebelumnya",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                val canContinue = selectedScore != null && (!isLastAspect || state.allAspectsAnswered)
                val nextButtonText = when {
                    isLastAspect && state.allAspectsAnswered -> "Tinjau & Kirim"
                    isLastAspect && !state.allAspectsAnswered -> "Lengkapi Aspek"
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
                        imageVector = if (isLastAspect && canContinue) {
                            Icons.Default.FactCheck
                        } else {
                            Icons.AutoMirrored.Filled.ArrowForward
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
