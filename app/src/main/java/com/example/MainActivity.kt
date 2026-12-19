package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.KidsSoundEngine
import com.example.data.KidsPrefsRepository
import com.example.model.AppTab
import com.example.ui.components.ToyBackground
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.StickerBookScreen
import com.example.ui.theme.MangoDeep
import com.example.ui.theme.MangoPrimary
import com.example.ui.theme.MangoSoft
import com.example.ui.theme.ZooCalcTheme
import com.example.viewmodel.ZooCalcViewModel

class MainActivity : ComponentActivity() {
    private lateinit var soundEngine: KidsSoundEngine
    private lateinit var viewModel: ZooCalcViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        soundEngine = KidsSoundEngine(applicationContext)
        val prefs = KidsPrefsRepository(applicationContext)
        viewModel = ViewModelProvider(
            this,
            ZooCalcViewModel.Factory(prefs, soundEngine)
        )[ZooCalcViewModel::class.java]

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            ZooCalcTheme(darkTheme = state.darkMode) {
                ZooCalcApp(
                    viewModel = viewModel,
                    state = state
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::soundEngine.isInitialized) {
            soundEngine.release()
        }
    }
}

@Composable
private fun ZooCalcApp(
    viewModel: ZooCalcViewModel,
    state: com.example.viewmodel.ZooCalcUiState
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        ToyBackground(darkMode = state.darkMode) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail) {
                        ZooBottomNavigationBar(
                            activeTab = state.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        ZooNavigationRail(
                            activeTab = state.activeTab,
                            onSelectTab = viewModel::selectTab
                        )
                    }

                    Crossfade(
                        targetState = state.activeTab,
                        label = "tabTransition",
                        modifier = Modifier.weight(1f).fillMaxSize()
                    ) { tab ->
                        when (tab) {
                            AppTab.CALC -> CalculatorScreen(
                                state = state,
                                onDigit = viewModel::onDigit,
                                onDecimal = viewModel::onDecimalPoint,
                                onOperator = viewModel::onOperator,
                                onEquals = viewModel::onEquals,
                                onClear = viewModel::onClear,
                                onBackspace = viewModel::onBackspace,
                                onTapCounter = viewModel::onTapCounterToken,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectBuddy = viewModel::selectBuddy,
                                onSurpriseStory = viewModel::triggerSurpriseStory,
                                onToggleSound = viewModel::toggleSound,
                                onToggleVoice = viewModel::toggleVoice,
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onOpenStickers = { viewModel.selectTab(AppTab.STICKERS) },
                                onLoadHistory = viewModel::loadHistoryEntry,
                                onClearHistory = viewModel::clearHistory
                            )

                            AppTab.PLAY -> QuizScreen(
                                state = state,
                                onSelectDifficulty = viewModel::setQuizDifficulty,
                                onSelectOpFilter = viewModel::setQuizOpFilter,
                                onTapCounter = viewModel::onTapQuizCounterToken,
                                onAnswer = viewModel::submitQuizAnswer,
                                onNextQuestion = viewModel::generateNextQuestion,
                                onOpenStickers = { viewModel.selectTab(AppTab.STICKERS) },
                                onSpeakStory = viewModel::speakText,
                                onBackToCalc = { viewModel.selectTab(AppTab.CALC) }
                            )

                            AppTab.STICKERS -> StickerBookScreen(
                                state = state,
                                onTapBuddyFact = viewModel::speakBuddyFact,
                                onGoToQuiz = { viewModel.selectTab(AppTab.PLAY) },
                                onBackToCalc = { viewModel.selectTab(AppTab.CALC) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Celebrate newly unlocked animal/fruit sticker!
    state.newlyUnlockedBuddy?.let { buddy ->
        AlertDialog(
            onDismissRequest = viewModel::dismissUnlockedDialog,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.sticker_unlocked_toast),
                        style = MaterialTheme.typography.titleLarge,
                        color = MangoDeep,
                        textAlign = TextAlign.Center
                    )
                    Box(
                        modifier = Modifier
                            .padding(vertical = 10.dp)
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(buddy.softColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = buddy.emoji, fontSize = 48.sp)
                    }
                    Text(
                        text = buddy.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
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
                    onClick = viewModel::dismissUnlockedDialog,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MangoPrimary)
                ) {
                    Text(text = stringResource(R.string.close_button), color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun ZooBottomNavigationBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        AppTab.entries.forEach { tab ->
            val selected = activeTab == tab
            val icon = when (tab) {
                AppTab.CALC -> if (selected) Icons.Rounded.Calculate else Icons.Outlined.Calculate
                AppTab.PLAY -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
                AppTab.STICKERS -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
            }
            val labelRes = when (tab) {
                AppTab.CALC -> R.string.tab_calc
                AppTab.PLAY -> R.string.tab_play
                AppTab.STICKERS -> R.string.tab_stickers
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = icon, contentDescription = stringResource(labelRes)) },
                label = {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MangoDeep,
                    selectedTextColor = MangoDeep,
                    indicatorColor = MangoSoft,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun ZooNavigationRail(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    ) {
        AppTab.entries.forEach { tab ->
            val selected = activeTab == tab
            val icon = when (tab) {
                AppTab.CALC -> if (selected) Icons.Rounded.Calculate else Icons.Outlined.Calculate
                AppTab.PLAY -> if (selected) Icons.Rounded.SportsEsports else Icons.Outlined.SportsEsports
                AppTab.STICKERS -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
            }
            val labelRes = when (tab) {
                AppTab.CALC -> R.string.tab_calc
                AppTab.PLAY -> R.string.tab_play
                AppTab.STICKERS -> R.string.tab_stickers
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = icon, contentDescription = stringResource(labelRes)) },
                label = {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MangoDeep,
                    selectedTextColor = MangoDeep,
                    indicatorColor = MangoSoft,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
            )
        }
    }
}
