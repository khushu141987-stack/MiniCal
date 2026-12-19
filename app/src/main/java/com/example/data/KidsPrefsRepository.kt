package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.BuddyCategory
import com.example.model.HistoryEntry

data class PersistedKidsData(
    val stars: Int,
    val totalSolved: Int,
    val bestStreak: Int,
    val soundEnabled: Boolean,
    val voiceEnabled: Boolean,
    val darkMode: Boolean,
    val category: BuddyCategory,
    val selectedBuddyId: String,
    val history: List<HistoryEntry>
)

class KidsPrefsRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): PersistedKidsData {
        val catName = prefs.getString(KEY_CATEGORY, BuddyCategory.FRUITS.name) ?: BuddyCategory.FRUITS.name
        val category = BuddyCategory.entries.firstOrNull { it.name == catName } ?: BuddyCategory.FRUITS
        val rawHistory = prefs.getString(KEY_HISTORY, "").orEmpty()
        val history = rawHistory
            .split("||")
            .filter { it.isNotBlank() }
            .mapNotNull { row ->
                val parts = row.split("::")
                if (parts.size == 3) HistoryEntry(parts[0], parts[1], parts[2]) else null
            }

        return PersistedKidsData(
            stars = prefs.getInt(KEY_STARS, 0),
            totalSolved = prefs.getInt(KEY_SOLVED, 0),
            bestStreak = prefs.getInt(KEY_BEST_STREAK, 0),
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            voiceEnabled = prefs.getBoolean(KEY_VOICE, true),
            darkMode = prefs.getBoolean(KEY_DARK_MODE, false),
            category = category,
            selectedBuddyId = prefs.getString(KEY_BUDDY_ID, "apple") ?: "apple",
            history = history
        )
    }

    fun saveStarsAndStats(stars: Int, totalSolved: Int, bestStreak: Int) {
        prefs.edit()
            .putInt(KEY_STARS, stars)
            .putInt(KEY_SOLVED, totalSolved)
            .putInt(KEY_BEST_STREAK, bestStreak)
            .apply()
    }

    fun savePreferences(
        soundEnabled: Boolean,
        voiceEnabled: Boolean,
        darkMode: Boolean,
        category: BuddyCategory,
        buddyId: String
    ) {
        prefs.edit()
            .putBoolean(KEY_SOUND, soundEnabled)
            .putBoolean(KEY_VOICE, voiceEnabled)
            .putBoolean(KEY_DARK_MODE, darkMode)
            .putString(KEY_CATEGORY, category.name)
            .putString(KEY_BUDDY_ID, buddyId)
            .apply()
    }

    fun saveHistory(entries: List<HistoryEntry>) {
        val serialized = entries.take(12).joinToString("||") {
            "${it.expression}::${it.result}::${it.buddyEmoji}"
        }
        prefs.edit().putString(KEY_HISTORY, serialized).apply()
    }

    companion object {
        private const val PREFS_NAME = "zoocalc_kids_prefs"
        private const val KEY_STARS = "stars"
        private const val KEY_SOLVED = "total_solved"
        private const val KEY_BEST_STREAK = "best_streak"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_VOICE = "voice_enabled"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_CATEGORY = "buddy_category"
        private const val KEY_BUDDY_ID = "selected_buddy_id"
        private const val KEY_HISTORY = "calc_history"
    }
}
