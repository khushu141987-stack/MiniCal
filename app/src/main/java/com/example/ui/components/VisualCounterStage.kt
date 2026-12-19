package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Buddy
import com.example.model.BuddyCategory
import com.example.model.CalcOperator
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.MangoPrimary
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SkyTertiary
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisualCounterStage(
    firstNumber: Double?,
    secondNumber: Double?,
    operator: CalcOperator?,
    resultNumber: Double?,
    buddy: Buddy,
    category: BuddyCategory,
    countedIndices: Map<Int, Int>,
    onTapToken: (Int) -> Unit,
    friendlyError: String?,
    modifier: Modifier = Modifier,
    showHeroWhenEmpty: Boolean = true
) {
    val firstInt = firstNumber?.takeIf { it >= 0 && it % 1.0 == 0.0 }?.roundToInt()
    val secondInt = secondNumber?.takeIf { it >= 0 && it % 1.0 == 0.0 }?.roundToInt()
    val resultInt = resultNumber?.takeIf { it >= 0 && it % 1.0 == 0.0 }?.roundToInt()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        if (friendlyError != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                Text(text = "🐘😅", fontSize = 36.sp)
                Text(
                    text = friendlyError,
                    style = MaterialTheme.typography.titleMedium,
                    color = BerryAccent,
                    textAlign = TextAlign.Center
                )
            }
            return@Box
        }

        if (firstInt == null && showHeroWhenEmpty) {
            val heroRes = if (category == BuddyCategory.ANIMALS) {
                R.drawable.img_hero_safari
            } else {
                R.drawable.img_hero_orchard
            }
            val heroDesc = if (category == BuddyCategory.ANIMALS) {
                stringResource(R.string.cd_hero_safari)
            } else {
                stringResource(R.string.cd_hero_orchard)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(128.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = heroRes),
                    contentDescription = heroDesc,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(128.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0x992E2640))
                            )
                        )
                )
                Text(
                    text = stringResource(R.string.calc_empty_prompt),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    textAlign = TextAlign.Center
                )
            }
            return@Box
        }

        AnimatedContent(
            targetState = Triple(firstInt, secondInt, operator),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "counterStageAnim"
        ) { (a, b, op) ->
            when {
                a == null -> {
                    Text(
                        text = "${buddy.emoji}  ${stringResource(R.string.tap_to_count_hint)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Single operand display
                op == null || b == null -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SmartBuddyGroup(
                            count = a,
                            buddy = buddy,
                            startIndex = 0,
                            countedIndices = countedIndices,
                            onTapToken = onTapToken
                        )
                        if (op != null) {
                            OperatorBadge(op)
                        }
                    }
                }

                // Addition visual: Group A + Group B (or all bouncing together on result!)
                op == CalcOperator.ADD -> {
                    val total = a + b
                    if (total > 24) {
                        BigNumberVisual(
                            a = a,
                            b = b,
                            op = op,
                            result = resultInt ?: total,
                            buddy = buddy
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                repeat(a) { i ->
                                    BuddyToken(
                                        emoji = buddy.emoji,
                                        accentColor = buddy.accentColor,
                                        softColor = buddy.softColor,
                                        countBadge = countedIndices[i],
                                        onClick = { onTapToken(i) },
                                        tokenSize = 38.dp
                                    )
                                }
                                OperatorBadge(op)
                                repeat(b) { j ->
                                    val idx = a + j
                                    BuddyToken(
                                        emoji = buddy.emoji,
                                        accentColor = MintSecondary,
                                        softColor = MintSecondary.copy(alpha = 0.14f),
                                        countBadge = countedIndices[idx],
                                        onClick = { onTapToken(idx) },
                                        tokenSize = 38.dp
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.tap_to_count_hint),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Subtraction visual: A buddies where B are gently crossed out
                op == CalcOperator.SUBTRACT -> {
                    if (a > 24 || b > a) {
                        BigNumberVisual(
                            a = a,
                            b = b,
                            op = op,
                            result = resultInt,
                            buddy = buddy
                        )
                    } else {
                        val remaining = (a - b).coerceAtLeast(0)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                repeat(a) { i ->
                                    val isRemoved = i >= remaining
                                    BuddyToken(
                                        emoji = buddy.emoji,
                                        accentColor = buddy.accentColor,
                                        softColor = buddy.softColor,
                                        countBadge = if (isRemoved) null else countedIndices[i],
                                        faded = isRemoved,
                                        onClick = { if (!isRemoved) onTapToken(i) },
                                        tokenSize = 38.dp
                                    )
                                }
                            }
                            Text(
                                text = "$b ${buddy.pluralName} hopped away! Tap the rest!",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Multiplication visual: Cozy baskets of buddies!
                op == CalcOperator.MULTIPLY -> {
                    if (a in 1..6 && b in 1..6 && a * b <= 25) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                var runningIdx = 0
                                repeat(a) { basketIdx ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MangoPrimary.copy(alpha = 0.12f),
                                        border = BorderStroke(1.5.dp, MangoPrimary.copy(alpha = 0.45f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            repeat(b) {
                                                val tokenIdx = runningIdx++
                                                BuddyToken(
                                                    emoji = buddy.emoji,
                                                    accentColor = buddy.accentColor,
                                                    softColor = Color.White,
                                                    countBadge = countedIndices[tokenIdx],
                                                    onClick = { onTapToken(tokenIdx) },
                                                    tokenSize = 30.dp
                                                )
                                            }
                                        }
                                    }
                                    if (basketIdx < a - 1) {
                                        // implicit spacing via FlowRow
                                    }
                                }
                            }
                            Text(
                                text = "$a baskets × $b ${buddy.pluralName} each",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        BigNumberVisual(a = a, b = b, op = op, result = resultInt ?: (a * b), buddy = buddy)
                    }
                }

                // Division visual: Share into baskets!
                op == CalcOperator.DIVIDE -> {
                    if (b in 1..6 && a in 1..24) {
                        val perBasket = a / b
                        val remainder = a % b
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                var idx = 0
                                repeat(b) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = SkyTertiary.copy(alpha = 0.12f),
                                        border = BorderStroke(1.5.dp, SkyTertiary.copy(alpha = 0.45f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (perBasket == 0) {
                                                Text(text = "0", fontSize = 14.sp, color = SkyTertiary)
                                            } else {
                                                repeat(perBasket) {
                                                    val tokenIdx = idx++
                                                    BuddyToken(
                                                        emoji = buddy.emoji,
                                                        accentColor = SkyTertiary,
                                                        softColor = Color.White,
                                                        countBadge = countedIndices[tokenIdx],
                                                        onClick = { onTapToken(tokenIdx) },
                                                        tokenSize = 30.dp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Text(
                                text = if (remainder == 0) {
                                    "$perBasket ${buddy.pluralName} in each of $b baskets!"
                                } else {
                                    "$perBasket in each basket, $remainder left over!"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        BigNumberVisual(a = a, b = b, op = op, result = resultInt, buddy = buddy)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartBuddyGroup(
    count: Int,
    buddy: Buddy,
    startIndex: Int,
    countedIndices: Map<Int, Int>,
    onTapToken: (Int) -> Unit
) {
    if (count == 0) {
        Text(
            text = "0 ${buddy.pluralName} (empty basket!)",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }
    if (count > 20) {
        val tens = count / 10
        val ones = count % 10
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (tens > 0) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = buddy.softColor,
                    border = BorderStroke(1.5.dp, buddy.accentColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "$tens×📦10 ${buddy.emoji}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
            if (ones > 0) {
                Text(
                    text = "+ $ones ${buddy.emoji}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        return
    }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        repeat(count) { i ->
            val idx = startIndex + i
            BuddyToken(
                emoji = buddy.emoji,
                accentColor = buddy.accentColor,
                softColor = buddy.softColor,
                countBadge = countedIndices[idx],
                onClick = { onTapToken(idx) },
                tokenSize = 38.dp
            )
        }
    }
}

@Composable
private fun OperatorBadge(op: CalcOperator) {
    val bg = when (op) {
        CalcOperator.ADD -> MintSecondary
        CalcOperator.SUBTRACT -> BerryAccent
        CalcOperator.MULTIPLY -> MangoPrimary
        CalcOperator.DIVIDE -> SkyTertiary
    }
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(bg)
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = op.symbol,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun BigNumberVisual(
    a: Int,
    b: Int,
    op: CalcOperator,
    result: Int?,
    buddy: Buddy
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = buddy.softColor,
        border = BorderStroke(1.5.dp, buddy.accentColor.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = buddy.emoji, fontSize = 28.sp)
            Text(
                text = if (result != null) {
                    "$a ${op.symbol} $b = $result ${buddy.pluralName}!"
                } else {
                    "Whoa, big basket of ${buddy.pluralName}!"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
