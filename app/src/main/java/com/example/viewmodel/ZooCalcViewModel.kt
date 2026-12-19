package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.audio.KidsSoundEngine
import com.example.data.KidsPrefsRepository
import com.example.model.AppTab
import com.example.model.Buddy
import com.example.model.BuddyCategory
import com.example.model.CalcOperator
import com.example.model.HistoryEntry
import com.example.model.QuizDifficulty
import com.example.model.QuizOpFilter
import com.example.model.QuizQuestion
import com.example.model.ZooCatalog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.random.Random

data class ZooCalcUiState(
    val activeTab: AppTab = AppTab.CALC,
    val category: BuddyCategory = BuddyCategory.FRUITS,
    val selectedBuddy: Buddy = ZooCatalog.fruits.first(),
    val soundEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val darkMode: Boolean = false,
    // Calculator state
    val firstInput: String = "",
    val secondInput: String = "",
    val operator: CalcOperator? = null,
    val resultText: String? = null,
    val friendlyError: String? = null,
    val storyBanner: String? = null,
    val countedIndices: Map<Int, Int> = emptyMap(),
    val nextCountNumber: Int = 1,
    val celebrationNonce: Int = 0,
    val history: List<HistoryEntry> = emptyList(),
    // Progress & rewards
    val stars: Int = 0,
    val totalSolved: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val newlyUnlockedBuddy: Buddy? = null,
    // Quiz state
    val quizDifficulty: QuizDifficulty = QuizDifficulty.EASY,
    val quizOpFilter: QuizOpFilter = QuizOpFilter.ADD,
    val currentQuestion: QuizQuestion? = null,
    val selectedQuizAnswer: Int? = null,
    val quizAnsweredCorrectly: Boolean = false,
    val quizWrongAttempts: Set<Int> = emptySet(),
    val quizCountedIndices: Map<Int, Int> = emptyMap(),
    val quizNextCountNumber: Int = 1,
    val quizMessage: String = "Tap the buddies to count aloud!",
    val quizConfettiNonce: Int = 0,
    val quizWobbleNonce: Int = 0
) {
    val activeNumberDisplay: String
        get() = when {
            resultText != null -> resultText
            operator != null && secondInput.isNotEmpty() -> secondInput
            operator != null -> "0"
            firstInput.isNotEmpty() -> firstInput
            else -> "0"
        }

    val expressionDisplay: String
        get() {
            val op = operator
            return when {
                firstInput.isEmpty() && op == null -> ""
                op == null -> firstInput
                secondInput.isEmpty() -> "$firstInput ${op.symbol}"
                resultText != null -> "$firstInput ${op.symbol} $secondInput ="
                else -> "$firstInput ${op.symbol} $secondInput"
            }
        }

    val firstNumber: Double? get() = firstInput.toDoubleOrNull()
    val secondNumber: Double? get() = secondInput.toDoubleOrNull()
    val resultNumber: Double? get() = resultText?.toDoubleOrNull()
}

class ZooCalcViewModel(
    private val prefs: KidsPrefsRepository,
    private val soundEngine: KidsSoundEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(ZooCalcUiState())
    val uiState: StateFlow<ZooCalcUiState> = _uiState.asStateFlow()

    private var questionCounter = 1
    private val praiseWords = listOf(
        "Yay! Super Star!",
        "Woohoo! You did it!",
        "High Five! Awesome!",
        "Brilliant counting!",
        "Hooray! Smart cookie!"
    )

    init {
        val saved = prefs.load()
        val initialBuddy = ZooCatalog.byId(saved.selectedBuddyId)
        soundEngine.soundEnabled = saved.soundEnabled
        soundEngine.voiceEnabled = saved.voiceEnabled
        _uiState.update {
            it.copy(
                stars = saved.stars,
                totalSolved = saved.totalSolved,
                bestStreak = saved.bestStreak,
                soundEnabled = saved.soundEnabled,
                voiceEnabled = saved.voiceEnabled,
                darkMode = saved.darkMode,
                category = saved.category,
                selectedBuddy = initialBuddy,
                history = saved.history
            )
        }
        generateNextQuestion()
    }

    fun selectTab(tab: AppTab) {
        soundEngine.playDigit((tab.ordinal + 2))
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleSound() {
        val newVal = !_uiState.value.soundEnabled
        soundEngine.soundEnabled = newVal
        _uiState.update { it.copy(soundEnabled = newVal) }
        savePrefs()
        if (newVal) soundEngine.playBuddyChime()
    }

    fun toggleVoice() {
        val newVal = !_uiState.value.voiceEnabled
        soundEngine.voiceEnabled = newVal
        _uiState.update { it.copy(voiceEnabled = newVal) }
        savePrefs()
        if (newVal) soundEngine.speak("Voice on!")
    }

    fun toggleDarkMode() {
        val newVal = !_uiState.value.darkMode
        _uiState.update { it.copy(darkMode = newVal) }
        savePrefs()
        soundEngine.playBuddyChime()
    }

    fun selectCategory(category: BuddyCategory) {
        val available = ZooCatalog.buddiesFor(category)
        val current = _uiState.value.selectedBuddy
        val nextBuddy = if (current in available) current else available.first()
        soundEngine.playBuddyChime()
        _uiState.update {
            it.copy(
                category = category,
                selectedBuddy = nextBuddy,
                storyBanner = null
            )
        }
        savePrefs()
        soundEngine.speak(category.label)
    }

    fun selectBuddy(buddy: Buddy) {
        soundEngine.playBuddyChime()
        _uiState.update {
            it.copy(
                selectedBuddy = buddy,
                countedIndices = emptyMap(),
                nextCountNumber = 1
            )
        }
        savePrefs()
        soundEngine.speak("${buddy.name}! ${buddy.soundWord}")
    }

    fun onDigit(digit: Int) {
        soundEngine.playDigit(digit)
        soundEngine.speak(digit.toString())

        _uiState.update { state ->
            // After pressing '=', start a fresh calculation
            if (state.resultText != null || state.friendlyError != null) {
                return@update state.copy(
                    firstInput = digit.toString(),
                    secondInput = "",
                    operator = null,
                    resultText = null,
                    friendlyError = null,
                    storyBanner = null,
                    countedIndices = emptyMap(),
                    nextCountNumber = 1
                )
            }

            if (state.operator == null) {
                val updated = appendDigit(state.firstInput, digit.toString())
                state.copy(
                    firstInput = updated,
                    countedIndices = emptyMap(),
                    nextCountNumber = 1,
                    storyBanner = null
                )
            } else {
                val updated = appendDigit(state.secondInput, digit.toString())
                state.copy(
                    secondInput = updated,
                    countedIndices = emptyMap(),
                    nextCountNumber = 1,
                    storyBanner = null
                )
            }
        }
    }

    fun onDecimalPoint() {
        soundEngine.playOperator()
        _uiState.update { state ->
            if (state.resultText != null || state.friendlyError != null) {
                return@update state.copy(
                    firstInput = "0.",
                    secondInput = "",
                    operator = null,
                    resultText = null,
                    friendlyError = null,
                    countedIndices = emptyMap(),
                    nextCountNumber = 1
                )
            }
            if (state.operator == null) {
                if (state.firstInput.contains(".")) state
                else state.copy(firstInput = if (state.firstInput.isEmpty()) "0." else "${state.firstInput}.")
            } else {
                if (state.secondInput.contains(".")) state
                else state.copy(secondInput = if (state.secondInput.isEmpty()) "0." else "${state.secondInput}.")
            }
        }
    }

    fun onOperator(op: CalcOperator) {
        soundEngine.playOperator()
        soundEngine.speak(op.spokenWord)
        _uiState.update { state ->
            if (state.friendlyError != null) {
                return@update state.copy(
                    firstInput = "0",
                    secondInput = "",
                    operator = op,
                    resultText = null,
                    friendlyError = null,
                    storyBanner = null
                )
            }
            if (state.resultText != null) {
                return@update state.copy(
                    firstInput = state.resultText,
                    secondInput = "",
                    operator = op,
                    resultText = null,
                    storyBanner = null,
                    countedIndices = emptyMap(),
                    nextCountNumber = 1
                )
            }
            val first = state.firstInput.ifEmpty { "0" }
            if (state.operator != null && state.secondInput.isNotEmpty()) {
                val eval = compute(first, state.secondInput, state.operator)
                if (eval == null) {
                    return@update state.copy(
                        friendlyError = "Oops! Elephant says we can't share by zero!",
                        countedIndices = emptyMap()
                    )
                }
                return@update state.copy(
                    firstInput = eval,
                    secondInput = "",
                    operator = op,
                    resultText = null,
                    storyBanner = null,
                    countedIndices = emptyMap(),
                    nextCountNumber = 1
                )
            }
            state.copy(
                firstInput = first,
                operator = op,
                storyBanner = null,
                countedIndices = emptyMap(),
                nextCountNumber = 1
            )
        }
    }

    fun onEquals() {
        val state = _uiState.value
        val op = state.operator ?: return
        val leftStr = state.firstInput.ifEmpty { "0" }
        val rightStr = state.secondInput.ifEmpty { return }
        val computed = compute(leftStr, rightStr, op)

        if (computed == null) {
            soundEngine.playGentleBoing()
            soundEngine.speak("Oops! We cannot share by zero!")
            _uiState.update {
                it.copy(
                    friendlyError = "Oops! Elephant says we can't share by zero!",
                    resultText = null,
                    countedIndices = emptyMap()
                )
            }
            return
        }

        val expr = "$leftStr ${op.symbol} $rightStr"
        val entry = HistoryEntry(
            expression = expr,
            result = computed,
            buddyEmoji = state.selectedBuddy.emoji
        )
        val newHistory = (listOf(entry) + state.history).take(12)
        prefs.saveHistory(newHistory)

        soundEngine.playSuccessFanfare()
        soundEngine.speak("$leftStr ${op.spokenWord} $rightStr equals $computed ${state.selectedBuddy.pluralName}!")

        _uiState.update {
            it.copy(
                resultText = computed,
                friendlyError = null,
                countedIndices = emptyMap(),
                nextCountNumber = 1,
                celebrationNonce = it.celebrationNonce + 1,
                history = newHistory
            )
        }
    }

    fun onClear() {
        soundEngine.playClear()
        _uiState.update {
            it.copy(
                firstInput = "",
                secondInput = "",
                operator = null,
                resultText = null,
                friendlyError = null,
                storyBanner = null,
                countedIndices = emptyMap(),
                nextCountNumber = 1
            )
        }
    }

    fun onBackspace() {
        soundEngine.playClear()
        _uiState.update { state ->
            when {
                state.resultText != null || state.friendlyError != null -> state.copy(
                    firstInput = "",
                    secondInput = "",
                    operator = null,
                    resultText = null,
                    friendlyError = null,
                    storyBanner = null
                )
                state.secondInput.isNotEmpty() -> state.copy(
                    secondInput = state.secondInput.dropLast(1),
                    countedIndices = emptyMap(),
                    nextCountNumber = 1
                )
                state.operator != null -> state.copy(operator = null)
                state.firstInput.isNotEmpty() -> state.copy(
                    firstInput = state.firstInput.dropLast(1),
                    countedIndices = emptyMap(),
                    nextCountNumber = 1
                )
                else -> state
            }
        }
    }

    fun onTapCounterToken(tokenIndex: Int) {
        val state = _uiState.value
        val existing = state.countedIndices[tokenIndex]
        if (existing != null) {
            soundEngine.playCountPop(existing)
            soundEngine.speak(existing.toString())
            return
        }
        val num = state.nextCountNumber
        soundEngine.playCountPop(num)
        soundEngine.speak(num.toString())
        _uiState.update {
            it.copy(
                countedIndices = it.countedIndices + (tokenIndex to num),
                nextCountNumber = num + 1
            )
        }
    }

    fun triggerSurpriseStory() {
        val buddies = ZooCatalog.buddiesFor(_uiState.value.category)
        val buddy = buddies.random()
        val op = listOf(CalcOperator.ADD, CalcOperator.SUBTRACT, CalcOperator.MULTIPLY).random()
        val (a, b) = when (op) {
            CalcOperator.ADD -> Random.nextInt(1, 7) to Random.nextInt(1, 7)
            CalcOperator.SUBTRACT -> {
                val big = Random.nextInt(3, 10)
                big to Random.nextInt(1, big)
            }
            CalcOperator.MULTIPLY -> Random.nextInt(2, 5) to Random.nextInt(2, 5)
            CalcOperator.DIVIDE -> 6 to 2
        }
        val result = compute(a.toString(), b.toString(), op) ?: return
        val story = when (op) {
            CalcOperator.ADD -> "$a ${buddy.pluralName} met $b more ${buddy.pluralName}!"
            CalcOperator.SUBTRACT -> "$a ${buddy.pluralName} played and $b hopped away!"
            CalcOperator.MULTIPLY -> "$a baskets with $b ${buddy.pluralName} in each!"
            CalcOperator.DIVIDE -> "Share $a ${buddy.pluralName} into $b baskets!"
        }
        soundEngine.playSuccessFanfare()
        soundEngine.speak("$story How many?")

        _uiState.update {
            it.copy(
                selectedBuddy = buddy,
                firstInput = a.toString(),
                secondInput = b.toString(),
                operator = op,
                resultText = result,
                friendlyError = null,
                storyBanner = story,
                countedIndices = emptyMap(),
                nextCountNumber = 1,
                celebrationNonce = it.celebrationNonce + 1
            )
        }
    }

    fun setQuizDifficulty(difficulty: QuizDifficulty) {
        soundEngine.playDigit(difficulty.ordinal + 3)
        _uiState.update { it.copy(quizDifficulty = difficulty) }
        generateNextQuestion()
    }

    fun setQuizOpFilter(filter: QuizOpFilter) {
        soundEngine.playOperator()
        _uiState.update { it.copy(quizOpFilter = filter) }
        generateNextQuestion()
    }

    fun generateNextQuestion() {
        val state = _uiState.value
        val maxN = state.quizDifficulty.maxNumber
        val pool = ZooCatalog.buddiesFor(state.category)
        val buddy = pool.random()
        val op = when (state.quizOpFilter) {
            QuizOpFilter.ADD -> CalcOperator.ADD
            QuizOpFilter.SUBTRACT -> CalcOperator.SUBTRACT
            QuizOpFilter.MULTIPLY -> CalcOperator.MULTIPLY
            QuizOpFilter.MIX -> listOf(CalcOperator.ADD, CalcOperator.SUBTRACT, CalcOperator.MULTIPLY).random()
        }

        val (left, right, answer, story) = when (op) {
            CalcOperator.ADD -> {
                val a = Random.nextInt(1, maxN.coerceAtLeast(3))
                val b = Random.nextInt(1, (maxN.coerceAtLeast(3)))
                val ans = a + b
                Quad(a, b, ans, "You have $a ${buddy.pluralName} and get $b more. How many now?")
            }
            CalcOperator.SUBTRACT -> {
                val a = Random.nextInt(2, (maxN + 1).coerceAtLeast(4))
                val b = Random.nextInt(1, a)
                val ans = a - b
                Quad(a, b, ans, "There are $a ${buddy.pluralName}, then $b go nap. How many are left?")
            }
            CalcOperator.MULTIPLY -> {
                val maxFactor = when (state.quizDifficulty) {
                    QuizDifficulty.EASY -> 3
                    QuizDifficulty.MEDIUM -> 5
                    QuizDifficulty.STAR -> 6
                }
                val a = Random.nextInt(1, maxFactor + 1)
                val b = Random.nextInt(2, maxFactor + 1)
                val ans = a * b
                Quad(a, b, ans, "$a cozy baskets each hold $b ${buddy.pluralName}. How many in all?")
            }
            CalcOperator.DIVIDE -> Quad(6, 2, 3, "Share 6 ${buddy.pluralName} into 2 baskets.")
        }

        val choices = buildChoices(answer)
        val question = QuizQuestion(
            id = questionCounter++,
            left = left,
            right = right,
            operator = op,
            buddy = buddy,
            storyText = story,
            correctAnswer = answer,
            choices = choices
        )

        _uiState.update {
            it.copy(
                currentQuestion = question,
                selectedQuizAnswer = null,
                quizAnsweredCorrectly = false,
                quizWrongAttempts = emptySet(),
                quizCountedIndices = emptyMap(),
                quizNextCountNumber = 1,
                quizMessage = "Tap the buddies to count aloud!"
            )
        }
    }

    fun onTapQuizCounterToken(tokenIndex: Int) {
        val state = _uiState.value
        val existing = state.quizCountedIndices[tokenIndex]
        if (existing != null) {
            soundEngine.playCountPop(existing)
            soundEngine.speak(existing.toString())
            return
        }
        val num = state.quizNextCountNumber
        soundEngine.playCountPop(num)
        soundEngine.speak(num.toString())
        _uiState.update {
            it.copy(
                quizCountedIndices = it.quizCountedIndices + (tokenIndex to num),
                quizNextCountNumber = num + 1
            )
        }
    }

    fun submitQuizAnswer(choice: Int) {
        val state = _uiState.value
        val q = state.currentQuestion ?: return
        if (state.quizAnsweredCorrectly) return

        if (choice == q.correctAnswer) {
            val newStars = state.stars + 1
            val newSolved = state.totalSolved + 1
            val newStreak = state.currentStreak + 1
            val newBest = maxOf(state.bestStreak, newStreak)
            val unlocked = ZooCatalog.allBuddies.firstOrNull {
                it.requiredStars in (state.stars + 1)..newStars
            }

            prefs.saveStarsAndStats(newStars, newSolved, newBest)
            soundEngine.playSuccessFanfare()
            val praise = praiseWords.random()
            soundEngine.speak("$praise ${q.correctAnswer} ${q.buddy.pluralName}!")

            _uiState.update {
                it.copy(
                    stars = newStars,
                    totalSolved = newSolved,
                    currentStreak = newStreak,
                    bestStreak = newBest,
                    selectedQuizAnswer = choice,
                    quizAnsweredCorrectly = true,
                    quizMessage = praise,
                    quizConfettiNonce = it.quizConfettiNonce + 1,
                    newlyUnlockedBuddy = unlocked
                )
            }
        } else {
            soundEngine.playGentleBoing()
            soundEngine.speak("Almost! Let's count again!")
            _uiState.update {
                it.copy(
                    currentStreak = 0,
                    selectedQuizAnswer = choice,
                    quizWrongAttempts = it.quizWrongAttempts + choice,
                    quizMessage = "Almost! Count the buddies and try again!",
                    quizWobbleNonce = it.quizWobbleNonce + 1
                )
            }
        }
    }

    fun dismissUnlockedDialog() {
        _uiState.update { it.copy(newlyUnlockedBuddy = null) }
    }

    fun speakBuddyFact(buddy: Buddy) {
        soundEngine.playBuddyChime()
        soundEngine.speak("${buddy.name}! ${buddy.funFact}")
    }

    fun speakText(text: String) {
        soundEngine.speak(text)
    }

    fun clearHistory() {
        soundEngine.playClear()
        prefs.saveHistory(emptyList())
        _uiState.update { it.copy(history = emptyList()) }
    }

    fun loadHistoryEntry(entry: HistoryEntry) {
        soundEngine.playBuddyChime()
        val parts = entry.expression.split(" ")
        if (parts.size == 3) {
            val op = CalcOperator.entries.firstOrNull { it.symbol == parts[1] }
            _uiState.update {
                it.copy(
                    firstInput = parts[0],
                    operator = op,
                    secondInput = parts[2],
                    resultText = entry.result,
                    friendlyError = null,
                    countedIndices = emptyMap(),
                    nextCountNumber = 1
                )
            }
        }
    }

    private fun savePrefs() {
        val s = _uiState.value
        prefs.savePreferences(
            soundEnabled = s.soundEnabled,
            voiceEnabled = s.voiceEnabled,
            darkMode = s.darkMode,
            category = s.category,
            buddyId = s.selectedBuddy.id
        )
    }

    private fun appendDigit(current: String, digit: String): String {
        val cleaned = if (current == "0") "" else current
        if (cleaned.length >= 6) return current
        return cleaned + digit
    }

    private fun compute(leftStr: String, rightStr: String, op: CalcOperator): String? {
        val a = leftStr.toBigDecimalOrNull() ?: return null
        val b = rightStr.toBigDecimalOrNull() ?: return null
        val result = when (op) {
            CalcOperator.ADD -> a.add(b)
            CalcOperator.SUBTRACT -> a.subtract(b)
            CalcOperator.MULTIPLY -> a.multiply(b)
            CalcOperator.DIVIDE -> {
                if (b.compareTo(BigDecimal.ZERO) == 0) return null
                a.divide(b, 2, RoundingMode.HALF_UP)
            }
        }
        return result.stripTrailingZeros().toPlainString().let { if (it == "-0") "0" else it }
    }

    private fun buildChoices(answer: Int): List<Int> {
        val set = mutableSetOf(answer)
        val offsets = listOf(-3, -2, -1, 1, 2, 3, 4, -4).shuffled()
        for (offset in offsets) {
            if (set.size >= 4) break
            val candidate = answer + offset
            if (candidate >= 0) set.add(candidate)
        }
        var fallback = answer + 5
        while (set.size < 4) {
            set.add(fallback++)
        }
        return set.toList().shuffled()
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    class Factory(
        private val prefs: KidsPrefsRepository,
        private val soundEngine: KidsSoundEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ZooCalcViewModel(prefs, soundEngine) as T
        }
    }
}
