package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Buddy
import com.example.model.ZooCatalog
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.LemonDeep
import com.example.ui.theme.LemonStar
import com.example.ui.theme.MangoPrimary
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSecondary
import com.example.viewmodel.ZooCalcUiState

@Composable
fun StickerBookScreen(
    state: ZooCalcUiState,
    onTapBuddyFact: (Buddy) -> Unit,
    onGoToQuiz: () -> Unit,
    onBackToCalc: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBackToCalc() }

    var inspectedBuddy by remember { mutableStateOf<Buddy?>(null) }
    val unlockedCount = ZooCatalog.allBuddies.count { state.stars >= it.requiredStars }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Celebration Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sticker_banner),
                    contentDescription = stringResource(R.string.cd_sticker_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xBB2E2640))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sticker_book_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "$unlockedCount of ${ZooCatalog.allBuddies.size} friends collected!",
                        style = MaterialTheme.typography.labelLarge,
                        color = LemonStar
                    )
                }
            }

            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadgeCard(
                    icon = Icons.Rounded.Star,
                    iconTint = LemonDeep,
                    label = stringResource(R.string.stat_stars),
                    value = state.stars.toString(),
                    bgColor = LemonStar.copy(alpha = 0.25f),
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = MintDeep,
                    label = stringResource(R.string.stat_solved),
                    value = state.totalSolved.toString(),
                    bgColor = MintSecondary.copy(alpha = 0.2f),
                    modifier = Modifier.weight(1f)
                )
                StatBadgeCard(
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconTint = BerryAccent,
                    label = stringResource(R.string.stat_best_streak),
                    value = state.bestStreak.toString(),
                    bgColor = BerryAccent.copy(alpha = 0.16f),
                    modifier = Modifier.weight(1f)
                )
            }

            // Stickers Grid (3 per row)
            ZooCatalog.allBuddies.chunked(3).forEach { rowBuddies ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowBuddies.forEach { buddy ->
                        val unlocked = state.stars >= buddy.requiredStars
                        StickerCard(
                            buddy = buddy,
                            currentStars = state.stars,
                            unlocked = unlocked,
                            onClick = {
                                if (unlocked) {
                                    onTapBuddyFact(buddy)
                                    inspectedBuddy = buddy
                                } else {
                                    onGoToQuiz()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(3 - rowBuddies.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Play to earn more CTA
            Button(
                onClick = onGoToQuiz,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MangoPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("stickers_play_cta")
            ) {
                Icon(imageVector = Icons.Rounded.Star, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = "Play Adventure to Earn Stars!",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    inspectedBuddy?.let { buddy ->
        AlertDialog(
            onDismissRequest = { inspectedBuddy = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(buddy.softColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = buddy.emoji, fontSize = 42.sp)
                    }
                    Text(
                        text = buddy.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "\"${buddy.soundWord}\"",
                        style = MaterialTheme.typography.labelLarge,
                        color = buddy.accentColor
                    )
                }
            },
            text = {
                Text(
                    text = buddy.funFact,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = { inspectedBuddy = null },
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = buddy.accentColor)
                ) {
                    Text(stringResource(R.string.close_button), color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun StatBadgeCard(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StickerCard(
    buddy: Buddy,
    currentStars: Int,
    unlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = if (buddy.requiredStars == 0) 1f else {
        (currentStars.toFloat() / buddy.requiredStars).coerceIn(0f, 1f)
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = if (unlocked) 2.dp else 1.5.dp,
            color = if (unlocked) buddy.accentColor.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = if (unlocked) 3.dp else 0.dp,
        modifier = modifier.testTag("sticker_card_${buddy.id}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) buddy.softColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = buddy.emoji,
                    fontSize = 32.sp,
                    modifier = Modifier.alpha(if (unlocked) 1f else 0.28f)
                )
                if (!unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked sticker",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = buddy.name,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            if (unlocked) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = buddy.accentColor.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "Tap fact!",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = buddy.accentColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        color = MangoPrimary,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Text(
                        text = "$currentStars/${buddy.requiredStars} ⭐",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
