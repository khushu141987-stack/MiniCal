package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.VoiceOverOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Buddy
import com.example.model.BuddyCategory
import com.example.model.CalcOperator
import com.example.model.ZooCatalog
import com.example.ui.components.ConfettiBurstOverlay
import com.example.ui.components.StarCounterPill
import com.example.ui.components.ToyKeyButton
import com.example.ui.components.VisualCounterStage
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.BerryDeep
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.GrapeDeep
import com.example.ui.theme.GrapeFun
import com.example.ui.theme.KeyWhiteBottom
import com.example.ui.theme.MangoDeep
import com.example.ui.theme.MangoPrimary
import com.example.ui.theme.MintDeep
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.SkyDeep
import com.example.ui.theme.SkyTertiary
import com.example.viewmodel.ZooCalcUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    state: ZooCalcUiState,
    onDigit: (Int) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (CalcOperator) -> Unit,
    onEquals: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onTapCounter: (Int) -> Unit,
    onSelectCategory: (BuddyCategory) -> Unit,
    onSelectBuddy: (Buddy) -> Unit,
    onSurpriseStory: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenStickers: () -> Unit,
    onLoadHistory: (com.example.model.HistoryEntry) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHistory by remember { mutableStateOf(false) }
    val resultScale by animateFloatAsState(
        targetValue = if (state.resultText != null) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "resultPopScale"
    )

    val numBg = if (state.darkMode) Color(0xFF3A3256) else Color.White
    val numLip = if (state.darkMode) Color(0xFF231D38) else KeyWhiteBottom
    val numInk = if (state.darkMode) Color(0xFFFFF5E8) else CocoaInk

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = state.selectedBuddy.emoji,
                        fontSize = 26.sp
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    StarCounterPill(stars = state.stars, onClick = onOpenStickers)
                    IconButton(
                        onClick = onToggleVoice,
                        modifier = Modifier.testTag("toggle_voice_button")
                    ) {
                        Icon(
                            imageVector = if (state.voiceEnabled) Icons.Rounded.RecordVoiceOver else Icons.Rounded.VoiceOverOff,
                            contentDescription = if (state.voiceEnabled) stringResource(R.string.voice_on) else stringResource(R.string.voice_off),
                            tint = if (state.voiceEnabled) SkyTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("toggle_sound_button")
                    ) {
                        Icon(
                            imageVector = if (state.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = if (state.soundEnabled) stringResource(R.string.sound_on) else stringResource(R.string.sound_off),
                            tint = if (state.soundEnabled) MintSecondary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = { showHistory = true },
                        modifier = Modifier.testTag("open_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = stringResource(R.string.history_title),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Category Pills + Theme Toggle Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BuddyCategory.entries.forEach { cat ->
                    val selected = state.category == cat
                    Surface(
                        onClick = { onSelectCategory(cat) },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MangoPrimary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = 1.5.dp,
                            color = if (selected) MangoDeep else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("category_chip_${cat.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = cat.emoji, fontSize = 15.sp)
                            Spacer(modifier = Modifier.size(4.dp))
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onToggleDarkMode,
                    modifier = Modifier.testTag("toggle_theme_button")
                ) {
                    Icon(
                        imageVector = if (state.darkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (state.darkMode) "Switch to sunny theme" else "Switch to bedtime theme",
                        tint = if (state.darkMode) Color(0xFFFFD166) else MangoDeep,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Scrollable Buddy Avatar Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ZooCatalog.buddiesFor(state.category).forEach { buddy ->
                    val isSelected = state.selectedBuddy.id == buddy.id
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) buddy.accentColor.copy(alpha = 0.22f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) buddy.accentColor else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onSelectBuddy(buddy) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("buddy_chip_${buddy.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = buddy.emoji, fontSize = 19.sp)
                            Text(
                                text = buddy.name,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Display & Interactive Visual Counter Stage Card
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.5.dp, state.selectedBuddy.accentColor.copy(alpha = 0.35f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.05f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top expression / story line
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            if (state.storyBanner != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = state.selectedBuddy.softColor,
                                    modifier = Modifier.align(Alignment.Start)
                                ) {
                                    Text(
                                        text = "✨ ${state.storyBanner}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CocoaInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            } else if (state.expressionDisplay.isNotEmpty()) {
                                Text(
                                    text = state.expressionDisplay,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Text(
                                text = if (state.friendlyError != null) "Oops!" else state.activeNumberDisplay,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = when {
                                        state.activeNumberDisplay.length > 7 -> 32.sp
                                        state.activeNumberDisplay.length > 5 -> 40.sp
                                        else -> 48.sp
                                    }
                                ),
                                color = if (state.friendlyError != null) BerryAccent else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .scale(resultScale)
                                    .testTag("calculator_display")
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Interactive Counting Stage
                        VisualCounterStage(
                            firstNumber = state.firstNumber,
                            secondNumber = state.secondNumber,
                            operator = state.operator,
                            resultNumber = state.resultNumber,
                            buddy = state.selectedBuddy,
                            category = state.category,
                            countedIndices = state.countedIndices,
                            onTapToken = onTapCounter,
                            friendlyError = state.friendlyError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                    }

                    ConfettiBurstOverlay(triggerNonce = state.celebrationNonce)
                }
            }

            // Chunky 3D Toy Keypad
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.22f)
                    .padding(bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1: C, ⌫, Story, ÷
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ToyKeyButton(
                        text = "C",
                        containerColor = BerryAccent,
                        lipColor = BerryDeep,
                        contentColor = Color.White,
                        onClick = onClear,
                        testTag = "key_clear",
                        contentDescriptionText = "Clear calculator",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    ToyKeyButton(
                        text = "⌫",
                        containerColor = BerryAccent.copy(alpha = 0.85f),
                        lipColor = BerryDeep,
                        contentColor = Color.White,
                        onClick = onBackspace,
                        testTag = "key_backspace",
                        contentDescriptionText = "Delete last digit",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    ToyKeyButton(
                        text = "Story",
                        leadingEmoji = "🎲",
                        containerColor = GrapeFun,
                        lipColor = GrapeDeep,
                        contentColor = Color.White,
                        fontSize = 15.sp,
                        onClick = onSurpriseStory,
                        testTag = "key_story",
                        contentDescriptionText = "Surprise math story",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                    ToyKeyButton(
                        text = "÷",
                        containerColor = SkyTertiary,
                        lipColor = SkyDeep,
                        contentColor = Color.White,
                        fontSize = 30.sp,
                        onClick = { onOperator(CalcOperator.DIVIDE) },
                        testTag = "key_divide",
                        contentDescriptionText = "Divide",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                }

                // Row 2: 7 8 9 ×
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(7, 8, 9).forEach { d ->
                        ToyKeyButton(
                            text = d.toString(),
                            containerColor = numBg,
                            lipColor = numLip,
                            contentColor = numInk,
                            onClick = { onDigit(d) },
                            testTag = "key_$d",
                            modifier = Modifier.weight(1f).fillMaxSize()
                        )
                    }
                    ToyKeyButton(
                        text = "×",
                        containerColor = MangoPrimary,
                        lipColor = MangoDeep,
                        contentColor = Color.White,
                        fontSize = 30.sp,
                        onClick = { onOperator(CalcOperator.MULTIPLY) },
                        testTag = "key_multiply",
                        contentDescriptionText = "Multiply",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                }

                // Row 3: 4 5 6 -
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(4, 5, 6).forEach { d ->
                        ToyKeyButton(
                            text = d.toString(),
                            containerColor = numBg,
                            lipColor = numLip,
                            contentColor = numInk,
                            onClick = { onDigit(d) },
                            testTag = "key_$d",
                            modifier = Modifier.weight(1f).fillMaxSize()
                        )
                    }
                    ToyKeyButton(
                        text = "-",
                        containerColor = BerryAccent,
                        lipColor = BerryDeep,
                        contentColor = Color.White,
                        fontSize = 32.sp,
                        onClick = { onOperator(CalcOperator.SUBTRACT) },
                        testTag = "key_subtract",
                        contentDescriptionText = "Minus",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                }

                // Row 4: 1 2 3 +
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 2, 3).forEach { d ->
                        ToyKeyButton(
                            text = d.toString(),
                            containerColor = numBg,
                            lipColor = numLip,
                            contentColor = numInk,
                            onClick = { onDigit(d) },
                            testTag = "key_$d",
                            modifier = Modifier.weight(1f).fillMaxSize()
                        )
                    }
                    ToyKeyButton(
                        text = "+",
                        containerColor = MintSecondary,
                        lipColor = MintDeep,
                        contentColor = Color.White,
                        fontSize = 30.sp,
                        onClick = { onOperator(CalcOperator.ADD) },
                        testTag = "key_add",
                        contentDescriptionText = "Plus",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    )
                }

                // Row 5: 0 (wide), ., = (wide mango!)
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ToyKeyButton(
                        text = "0",
                        containerColor = numBg,
                        lipColor = numLip,
                        contentColor = numInk,
                        onClick = { onDigit(0) },
                        testTag = "key_0",
                        modifier = Modifier.weight(1.3f).fillMaxSize()
                    )
                    ToyKeyButton(
                        text = ".",
                        containerColor = numBg,
                        lipColor = numLip,
                        contentColor = numInk,
                        onClick = onDecimal,
                        testTag = "key_decimal",
                        contentDescriptionText = "Decimal point",
                        modifier = Modifier.weight(0.75f).fillMaxSize()
                    )
                    ToyKeyButton(
                        text = "=",
                        leadingEmoji = "✨",
                        containerColor = MangoPrimary,
                        lipColor = MangoDeep,
                        contentColor = Color.White,
                        fontSize = 30.sp,
                        onClick = onEquals,
                        testTag = "key_equals",
                        contentDescriptionText = "Equals",
                        modifier = Modifier.weight(1.95f).fillMaxSize()
                    )
                }
            }
        }
    }

    if (showHistory) {
        ModalBottomSheet(
            onDismissRequest = { showHistory = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.history_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (state.history.isNotEmpty()) {
                        TextButton(onClick = onClearHistory) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Clear history",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Clear")
                        }
                    }
                }

                if (state.history.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MangoPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = stringResource(R.string.history_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(state.history) { entry ->
                            Surface(
                                onClick = {
                                    onLoadHistory(entry)
                                    showHistory = false
                                },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surface),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = entry.buddyEmoji, fontSize = 20.sp)
                                        }
                                        Text(
                                            text = entry.expression,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "= ${entry.result}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MangoDeep,
                                        fontWeight = FontWeight.Bold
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
