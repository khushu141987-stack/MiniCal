package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BerryAccent
import com.example.ui.theme.BerrySoft
import com.example.ui.theme.GrapeFun
import com.example.ui.theme.GrapeSoft
import com.example.ui.theme.LemonStar
import com.example.ui.theme.MangoPrimary
import com.example.ui.theme.MangoSoft
import com.example.ui.theme.MintSecondary
import com.example.ui.theme.MintSoft
import com.example.ui.theme.SkySoft
import com.example.ui.theme.SkyTertiary

enum class AppTab(val label: String) {
    CALC("Calc"),
    PLAY("Play"),
    STICKERS("Stickers")
}

enum class BuddyCategory(val label: String, val emoji: String) {
    FRUITS("Fruits", "🍎"),
    ANIMALS("Animals", "🦁"),
    MIX("Mix", "🎉")
}

enum class CalcOperator(val symbol: String, val spokenWord: String) {
    ADD("+", "plus"),
    SUBTRACT("-", "minus"),
    MULTIPLY("×", "times"),
    DIVIDE("÷", "divided by")
}

enum class QuizDifficulty(val label: String, val maxNumber: Int, val emoji: String) {
    EASY("Easy", 5, "🌱"),
    MEDIUM("Medium", 10, "🌟"),
    STAR("Star", 15, "🚀")
}

enum class QuizOpFilter(val label: String) {
    ADD("+"),
    SUBTRACT("-"),
    MULTIPLY("×"),
    MIX("Mix")
}

data class Buddy(
    val id: String,
    val name: String,
    val pluralName: String,
    val emoji: String,
    val category: BuddyCategory,
    val soundWord: String,
    val funFact: String,
    val accentColor: Color,
    val softColor: Color,
    val requiredStars: Int = 0
)

data class HistoryEntry(
    val expression: String,
    val result: String,
    val buddyEmoji: String
)

data class QuizQuestion(
    val id: Int,
    val left: Int,
    val right: Int,
    val operator: CalcOperator,
    val buddy: Buddy,
    val storyText: String,
    val correctAnswer: Int,
    val choices: List<Int>
)

object ZooCatalog {
    val fruits: List<Buddy> = listOf(
        Buddy(
            id = "apple",
            name = "Apple",
            pluralName = "apples",
            emoji = "🍎",
            category = BuddyCategory.FRUITS,
            soundWord = "Crunch crunch!",
            funFact = "Apples float in water because they are full of tiny air bubbles!",
            accentColor = BerryAccent,
            softColor = BerrySoft,
            requiredStars = 0
        ),
        Buddy(
            id = "banana",
            name = "Banana",
            pluralName = "bananas",
            emoji = "🍌",
            category = BuddyCategory.FRUITS,
            soundWord = "Yummy peel!",
            funFact = "A bunch of bananas is called a hand, and each banana is a finger!",
            accentColor = LemonStar,
            softColor = MangoSoft,
            requiredStars = 1
        ),
        Buddy(
            id = "strawberry",
            name = "Strawberry",
            pluralName = "strawberries",
            emoji = "🍓",
            category = BuddyCategory.FRUITS,
            soundWord = "Sweet berry!",
            funFact = "Strawberries are the only fruit with seeds on the outside!",
            accentColor = BerryAccent,
            softColor = BerrySoft,
            requiredStars = 3
        ),
        Buddy(
            id = "orange",
            name = "Orange",
            pluralName = "oranges",
            emoji = "🍊",
            category = BuddyCategory.FRUITS,
            soundWord = "Juicy pop!",
            funFact = "Oranges are packed with sunshine vitamin C to help you grow strong!",
            accentColor = MangoPrimary,
            softColor = MangoSoft,
            requiredStars = 5
        ),
        Buddy(
            id = "watermelon",
            name = "Watermelon",
            pluralName = "watermelons",
            emoji = "🍉",
            category = BuddyCategory.FRUITS,
            soundWord = "Splash yum!",
            funFact = "Watermelons are mostly water, making them super refreshing on sunny days!",
            accentColor = MintSecondary,
            softColor = MintSoft,
            requiredStars = 8
        ),
        Buddy(
            id = "grapes",
            name = "Grapes",
            pluralName = "grapes",
            emoji = "🍇",
            category = BuddyCategory.FRUITS,
            soundWord = "Pop pop!",
            funFact = "Grapes grow together in cozy clusters on sunny climbing vines!",
            accentColor = GrapeFun,
            softColor = GrapeSoft,
            requiredStars = 12
        )
    )

    val animals: List<Buddy> = listOf(
        Buddy(
            id = "monkey",
            name = "Monkey",
            pluralName = "monkeys",
            emoji = "🐵",
            category = BuddyCategory.ANIMALS,
            soundWord = "Ooh ooh aah!",
            funFact = "Some monkeys can use their long tails like a fifth hand to swing!",
            accentColor = MangoPrimary,
            softColor = MangoSoft,
            requiredStars = 0
        ),
        Buddy(
            id = "lion",
            name = "Lion",
            pluralName = "lions",
            emoji = "🦁",
            category = BuddyCategory.ANIMALS,
            soundWord = "Roar!",
            funFact = "Baby lions love to play-pounce and can sleep almost 20 hours a day!",
            accentColor = MangoPrimary,
            softColor = MangoSoft,
            requiredStars = 2
        ),
        Buddy(
            id = "panda",
            name = "Panda",
            pluralName = "pandas",
            emoji = "🐼",
            category = BuddyCategory.ANIMALS,
            soundWord = "Munch bamboo!",
            funFact = "Giant pandas love tumbling down gentle grassy hills just for fun!",
            accentColor = SkyTertiary,
            softColor = SkySoft,
            requiredStars = 4
        ),
        Buddy(
            id = "bunny",
            name = "Bunny",
            pluralName = "bunnies",
            emoji = "🐰",
            category = BuddyCategory.ANIMALS,
            soundWord = "Hop hop!",
            funFact = "Happy bunnies do a joyful mid-air twist jump called a binky!",
            accentColor = BerryAccent,
            softColor = BerrySoft,
            requiredStars = 6
        ),
        Buddy(
            id = "frog",
            name = "Frog",
            pluralName = "frogs",
            emoji = "🐸",
            category = BuddyCategory.ANIMALS,
            soundWord = "Ribbit!",
            funFact = "Frogs can leap up to 20 times longer than their whole body!",
            accentColor = MintSecondary,
            softColor = MintSoft,
            requiredStars = 10
        ),
        Buddy(
            id = "elephant",
            name = "Elephant",
            pluralName = "elephants",
            emoji = "🐘",
            category = BuddyCategory.ANIMALS,
            soundWord = "Toot toot!",
            funFact = "Elephants say hello by gently hugging trunks with their best friends!",
            accentColor = SkyTertiary,
            softColor = SkySoft,
            requiredStars = 15
        )
    )

    val allBuddies: List<Buddy> = fruits + animals

    fun buddiesFor(category: BuddyCategory): List<Buddy> = when (category) {
        BuddyCategory.FRUITS -> fruits
        BuddyCategory.ANIMALS -> animals
        BuddyCategory.MIX -> allBuddies
    }

    fun byId(id: String): Buddy = allBuddies.firstOrNull { it.id == id } ?: fruits.first()
}
