package com.example.myapplication.presentation.quiz

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.myapplication.core.image.ImageUrlBuilder
import com.example.myapplication.domain.model.QuizAnswer
import org.koin.compose.viewmodel.koinViewModel

private val ACTION_BUTTON_COLOR = Color(0xFF6A1B9A)
private val LIGHT_PURPLE_BUTTON_COLOR = Color(0xFFF3E5F5)

private const val QUESTION_ANIMATION_DURATION = 550
private const val BUTTON_COLOR_ANIMATION_DURATION = 180
private const val ANSWER_COLOR_ANIMATION_DURATION = 260

@Composable
fun QuizScreen(
    onBack: () -> Unit,
    viewModel: QuizViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    var showAbandonDialog by remember { mutableStateOf(false) }

    if (showAbandonDialog) {
        AlertDialog(
            onDismissRequest = {
                showAbandonDialog = false
            },
            title = {
                Text("Odustati od kviza?")
            },
            text = {
                Text("Trenutni napredak neće biti sačuvan.")
            },
            confirmButton = {
                PurpleHoverOutlinedButton(
                    text = "Odustani",
                    onClick = {
                        showAbandonDialog = false
                        viewModel.abandonQuiz()
                        onBack()
                    }
                )
            },
            dismissButton = {
                PurpleHoverOutlinedButton(
                    text = "Nastavi kviz",
                    onClick = {
                        showAbandonDialog = false
                    }
                )
            }
        )
    }

    when {
        state.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        state.error != null && state.questions.isEmpty() -> {
            QuizErrorContent(
                error = state.error.orEmpty(),
                onRetry = {
                    viewModel.startQuiz()
                },
                onBack = onBack
            )
        }

        state.isFinished -> {
            QuizResultContent(
                score = state.score,
                correctAnswers = state.correctAnswers,
                incorrectAnswers = state.incorrectAnswers,
                usedTimeSeconds = 60 - state.timeLeftSeconds,
                onRestart = {
                    viewModel.startQuiz()
                },
                onBack = onBack
            )
        }

        else -> {
            val question = state.currentQuestion

            if (question == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nema pitanja.")
                }
                return
            }

            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                val contentMaxWidth = if (maxWidth > 900.dp) {
                    760.dp
                } else {
                    maxWidth
                }

                val posterWidth = if (maxWidth > 700.dp) {
                    230.dp
                } else {
                    190.dp
                }

                val posterHeight = if (maxWidth > 700.dp) {
                    330.dp
                } else {
                    270.dp
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = contentMaxWidth)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .animateContentSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Kviz",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            PurpleHoverOutlinedButton(
                                text = "Odustani",
                                onClick = {
                                    showAbandonDialog = true
                                }
                            )
                        }

                        Text(
                            text = "Pitanje ${state.questionNumber}/10   Vreme: ${state.timeLeftSeconds}s",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Crossfade(
                            targetState = question,
                            animationSpec = tween(durationMillis = QUESTION_ANIMATION_DURATION)
                        ) { animatedQuestion ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = animatedQuestion.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                val imageUrl = ImageUrlBuilder.poster(animatedQuestion.imagePath)

                                if (imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = imageUrl,
                                        contentDescription = animatedQuestion.title,
                                        modifier = Modifier
                                            .width(posterWidth)
                                            .height(posterHeight)
                                            .clip(MaterialTheme.shapes.medium),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                animatedQuestion.answers.forEach { answer ->
                                    QuizAnswerButton(
                                        answer = answer,
                                        selectedAnswerId = state.selectedAnswerId,
                                        showAnswerResult = state.showAnswerResult,
                                        onClick = {
                                            viewModel.selectAnswer(answer)
                                        }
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
private fun QuizErrorContent(
    error: String,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val contentMaxWidth = if (maxWidth > 700.dp) {
            520.dp
        } else {
            maxWidth
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = contentMaxWidth)
                    .fillMaxWidth()
                    .animateContentSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Kviz",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )

                PurpleHoverOutlinedButton(
                    text = "Pokušaj ponovo",
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth()
                )

                PurpleHoverOutlinedButton(
                    text = "Nazad",
                    onClick = onBack,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PurpleHoverOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    lightPurpleDefault: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val isActive = isHovered || isPressed

    val inactiveContainerColor = if (lightPurpleDefault) {
        LIGHT_PURPLE_BUTTON_COLOR
    } else {
        MaterialTheme.colorScheme.surface
    }

    val containerColor by animateColorAsState(
        targetValue = if (isActive) {
            ACTION_BUTTON_COLOR
        } else {
            inactiveContainerColor
        },
        animationSpec = tween(durationMillis = BUTTON_COLOR_ANIMATION_DURATION)
    )

    val contentColor by animateColorAsState(
        targetValue = if (isActive) {
            Color.White
        } else {
            ACTION_BUTTON_COLOR
        },
        animationSpec = tween(durationMillis = BUTTON_COLOR_ANIMATION_DURATION)
    )

    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        interactionSource = interactionSource,
        border = BorderStroke(
            width = 1.dp,
            color = ACTION_BUTTON_COLOR
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Text(text)
    }
}

@Composable
private fun QuizAnswerButton(
    answer: QuizAnswer,
    selectedAnswerId: String?,
    showAnswerResult: Boolean,
    onClick: () -> Unit
) {
    val isCorrectAnswer = showAnswerResult && answer.isCorrect
    val isWrongSelectedAnswer = showAnswerResult && selectedAnswerId == answer.id && !answer.isCorrect

    val markText = when {
        isCorrectAnswer -> "✓"
        isWrongSelectedAnswer -> "✕"
        else -> ""
    }

    val markColor = when {
        isCorrectAnswer -> Color(0xFF2E7D32)
        isWrongSelectedAnswer -> Color(0xFFC62828)
        else -> MaterialTheme.colorScheme.onSurface
    }

    val containerColor by animateColorAsState(
        targetValue = when {
            isCorrectAnswer -> Color(0xFFE8F5E9)
            isWrongSelectedAnswer -> Color(0xFFFFEBEE)
            else -> MaterialTheme.colorScheme.surface
        },
        animationSpec = tween(durationMillis = ANSWER_COLOR_ANIMATION_DURATION)
    )

    val borderColor by animateColorAsState(
        targetValue = when {
            isCorrectAnswer -> Color(0xFF2E7D32)
            isWrongSelectedAnswer -> Color(0xFFC62828)
            else -> MaterialTheme.colorScheme.outline
        },
        animationSpec = tween(durationMillis = ANSWER_COLOR_ANIMATION_DURATION)
    )

    OutlinedButton(
        onClick = onClick,
        enabled = !showAnswerResult,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        border = BorderStroke(
            width = 1.dp,
            color = borderColor
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = containerColor,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = answer.text,
                modifier = Modifier.weight(1f)
            )

            if (markText.isNotEmpty()) {
                Text(
                    text = markText,
                    color = markColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun QuizResultContent(
    score: Double,
    correctAnswers: Int,
    incorrectAnswers: Int,
    usedTimeSeconds: Int,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val cardMaxWidth = if (maxWidth > 700.dp) {
            520.dp
        } else {
            maxWidth
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .widthIn(max = cardMaxWidth)
                    .fillMaxWidth()
                    .animateContentSize(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Rezultat kviza",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text("Rezultat: $score / 100")
                    Text("Tačni odgovori: $correctAnswers")
                    Text("Netačni odgovori: $incorrectAnswers")
                    Text("Potrošeno vreme: ${usedTimeSeconds}s")

                    PurpleHoverOutlinedButton(
                        text = "Pokreni ponovo",
                        onClick = onRestart,
                        modifier = Modifier.fillMaxWidth(),
                        lightPurpleDefault = true
                    )

                    PurpleHoverOutlinedButton(
                        text = "Nazad",
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth(),
                        lightPurpleDefault = true
                    )
                }
            }
        }
    }
}