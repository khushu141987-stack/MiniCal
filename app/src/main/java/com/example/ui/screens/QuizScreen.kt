package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.QuizDifficulty
import com.example.model.QuizOpFilter
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.StarCounterPill
import com.example.ui.components.ToyKeyButton
import com.example.ui.components.VisualCounterStage
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.BerryDeep
import com.example.ui.theme.GrapeDeep
import com.example.ui.theme.GrapeFun
import com.example.ui.theme.MangoDeep
import com.example.ui.theme.MangoPrimary
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SkyDeep
import com.example.ui.theme.SkyTertiary
import com.example.viewmodel.ZooCalcUiState
import kotlin.math.roundToInt

@Composable
fun QuizScreen(
    state: ZooCalcUiState,
    onSelectDifficulty: (QuizDifficulty) -> Unit,
    onSelectOpFilter: (QuizOpFilter) -> Unit,
    onTapCounter: (Int) -> Unit,
    onAnswer: (Int) -> Unit,
    onNextQuestion: () -> Unit,
    onOpenStickers: () -> Unit,
    onSpeakStory: (String) -> Unit,
    onBackToCalc: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToCalc() }

    val question = state.currentQuestion ?: return
    val wobbleX = remember { Animatable(0f) }
    val mascotScale by animateFloatAsState(
        targetValue = if (state.quizAnsweredCorrectly) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "mascotBounce"
    )

    LaunchedEffect(state.quizWobbleNonce) {
        if (state.quizWobbleNonce > 0) {
            listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
                wobbleX.animateTo(target, tween(45))
            }
        }
    }

    val choiceColors = listOf(
        SkyTertiary to SkyDeep,
        MangoPrimary to MangoDeep,
        GrapeFun to GrapeDeep,
        BerryAccent to BerryDeep
    )

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.quiz_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.currentStreak > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = BerryAccent.copy(alpha = 0.16f),
                            border = BorderStroke(1.5.dp, BerryAccent.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = stringResource(R.string.quiz_streak_label),
                                    tint = BerryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${state.currentStreak}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BerryDeep
                                )
                            }
                        }
                    }
                    StarCounterPill(stars = state.stars, onClick = onOpenStickers)
                }
            }

            // Difficulty Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuizDifficulty.entries.forEach { diff ->
                    val selected = state.quizDifficulty == diff
                    Surface(
                        onClick = { onSelectDifficulty(diff) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MintSecondary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.5.dp,
                            if (selected) MintDeep else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("quiz_diff_${diff.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = diff.emoji, fontSize = 14.sp)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = diff.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Operation Filter Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuizOpFilter.entries.forEach { filter ->
                    val selected = state.quizOpFilter == filter
                    Surface(
                        onClick = { onSelectOpFilter(filter) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) SkyTertiary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.5.dp,
                            if (selected) SkyDeep else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("quiz_op_${filter.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Mascot Speech Bubble Card
            Surface(
                onClick = { onSpeakStory(question.storyText) },
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(2.dp, MangoPrimary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().testTag("quiz_story_card")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_mascot_buddy),
                        contentDescription = stringResource(R.string.cd_mascot),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .scale(mascotScale)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF8EE))
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = question.storyText,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = state.quizMessage,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (state.quizAnsweredCorrectly) MintDeep else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Visual Puzzle Stage
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.5.dp, question.buddy.accentColor.copy(alpha = 0.35f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(wobbleX.value.roundToInt(), 0) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "${question.left}  ${question.operator.symbol}  ${question.right}  =  ${if (state.quizAnsweredCorrectly) question.correctAnswer else "?"}",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )

                    VisualCounterStage(
                        firstNumber = question.left.toDouble(),
                        secondNumber = question.right.toDouble(),
                        operator = question.operator,
                        resultNumber = if (state.quizAnsweredCorrectly) question.correctAnswer.toDouble() else null,
                        buddy = question.buddy,
                        category = state.category,
                        countedIndices = state.quizCountedIndices,
                        onTapToken = onTapCounter,
                        friendlyError = null,
                        showHeroWhenEmpty = false,
                        modifier = Modifier.fillMaxWidth().height(170.dp)
                    )
                }
            }

            // 2x2 Big Bouncy Answer Buttons
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val rows = question.choices.chunked(2)
                rows.forEachIndexed { rowIndex, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth().height(72.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { colIndex, choice ->
                            val idx = rowIndex * 2 + colIndex
                            val isWrong = choice in state.quizWrongAttempts
                            val isCorrectRevealed = state.quizAnsweredCorrectly && choice == question.correctAnswer
                            val (bg, lip) = when {
                                isCorrectRevealed -> MintSecondary to MintDeep
                                isWrong -> Color(0xFFB5A9BF) to Color(0xFF8C7E98)
                                else -> choiceColors[idx % choiceColors.size]
                            }
                            ToyKeyButton(
                                text = choice.toString(),
                                leadingEmoji = if (isCorrectRevealed) "⭐" else null,
                                containerColor = bg,
                                lipColor = lip,
                                contentColor = Color.White,
                                fontSize = 30.sp,
                                enabled = !isWrong && (!state.quizAnsweredCorrectly || isCorrectRevealed),
                                onClick = { onAnswer(choice) },
                                testTag = "quiz_choice_$choice",
                                modifier = Modifier.weight(1f).fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Next Puzzle Button when solved
            AnimatedVisibility(
                visible = state.quizAnsweredCorrectly,
                enter = fadeIn() + scaleIn()
            ) {
                Surface(
                    onClick = onNextQuestion,
                    shape = RoundedCornerShape(24.dp),
                    color = MintSecondary,
                    border = BorderStroke(2.dp, MintDeep),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .testTag("quiz_next_button")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${stringResource(R.string.quiz_correct_badge)}  •  ${stringResource(R.string.quiz_next_button)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        ConfettiBurstOverlay(triggerNonce = state.quizConfettiNonce)
    }
}
