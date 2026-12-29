package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.content.RevisionVideosCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "topper_prefs")

data class UserPreferences(
    val isLoaded: Boolean = false,
    val isOnboarded: Boolean = false,
    val studentName: String = "",
    val studentClass: String = "AHSEC Board",
    val dailyReminderEnabled: Boolean = false,
    val dailyReminderHour: Int = 18,
    val dailyReminderMinute: Int = 0,
    val focusSoundEnabled: Boolean = true,
    val focusVibrationEnabled: Boolean = true,
    val dailyFocusGoalMinutes: Int = 180,
    val themePresetId: String = "indigo",
    val themeMode: String = "system", // "system", "light", "dark"
    val masteredFlashcardIds: Set<String> = emptySet(),
    val profilePhotoPath: String = "",
    val recentCustomVideosRaw: String = "[]",
    val recentDocumentsRaw: String = "[]",
    val countdownHomeSlot: Int = 1, // 0=Top, 1=Below Study Target, 2=Below Strategy, 3=Below Analytics, 4=Bottom
    val verifiedPhoneNumber: String = "",
    val isPhoneVerified: Boolean = false,
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val IS_ONBOARDED = booleanPreferencesKey("is_onboarded")
        val STUDENT_NAME = stringPreferencesKey("student_name")
        val STUDENT_CLASS = stringPreferencesKey("student_class")
        val DAILY_REMINDER_ENABLED = booleanPreferencesKey("daily_reminder_enabled")
        val DAILY_REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val DAILY_REMINDER_MINUTE = intPreferencesKey("daily_reminder_minute")
        val FOCUS_SOUND_ENABLED = booleanPreferencesKey("focus_sound_enabled")
        val FOCUS_VIBRATION_ENABLED = booleanPreferencesKey("focus_vibration_enabled")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val THEME_PRESET_ID = stringPreferencesKey("theme_preset_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val MASTERED_FLASHCARD_IDS = stringSetPreferencesKey("mastered_flashcard_ids")
        val PROFILE_PHOTO_PATH = stringPreferencesKey("profile_photo_path")
        val RECENT_CUSTOM_VIDEOS = stringPreferencesKey("recent_custom_videos")
        val RECENT_DOCUMENTS = stringPreferencesKey("recent_documents")
        val COUNTDOWN_HOME_SLOT = intPreferencesKey("countdown_home_slot")
        val VERIFIED_PHONE_NUMBER = stringPreferencesKey("verified_phone_number")
        val IS_PHONE_VERIFIED = booleanPreferencesKey("is_phone_verified")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            isLoaded = true,
            isOnboarded = prefs[Keys.IS_ONBOARDED] ?: false,
            studentName = prefs[Keys.STUDENT_NAME] ?: "",
            studentClass = RevisionVideosCatalog.normalizeStudentClass(
                prefs[Keys.STUDENT_CLASS] ?: "AHSEC Board"
            ),
            dailyReminderEnabled = prefs[Keys.DAILY_REMINDER_ENABLED] ?: false,
            dailyReminderHour = prefs[Keys.DAILY_REMINDER_HOUR] ?: 18,
            dailyReminderMinute = prefs[Keys.DAILY_REMINDER_MINUTE] ?: 0,
            focusSoundEnabled = prefs[Keys.FOCUS_SOUND_ENABLED] ?: true,
            focusVibrationEnabled = prefs[Keys.FOCUS_VIBRATION_ENABLED] ?: true,
            dailyFocusGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 180,
            themePresetId = prefs[Keys.THEME_PRESET_ID] ?: "indigo",
            themeMode = prefs[Keys.THEME_MODE] ?: "system",
            masteredFlashcardIds = prefs[Keys.MASTERED_FLASHCARD_IDS] ?: emptySet(),
            profilePhotoPath = prefs[Keys.PROFILE_PHOTO_PATH] ?: "",
            recentCustomVideosRaw = prefs[Keys.RECENT_CUSTOM_VIDEOS] ?: "[]",
            recentDocumentsRaw = prefs[Keys.RECENT_DOCUMENTS] ?: "[]",
            countdownHomeSlot = (prefs[Keys.COUNTDOWN_HOME_SLOT] ?: 1).coerceIn(0, 4),
            verifiedPhoneNumber = prefs[Keys.VERIFIED_PHONE_NUMBER] ?: "",
            isPhoneVerified = prefs[Keys.IS_PHONE_VERIFIED] ?: false,
        )
    }

    suspend fun saveStudentProfile(name: String, studentClass: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ONBOARDED] = true
            prefs[Keys.STUDENT_NAME] = name.trim()
            prefs[Keys.STUDENT_CLASS] = studentClass.trim()
        }
    }

    suspend fun setDailyReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_REMINDER_ENABLED] = enabled
            prefs[Keys.DAILY_REMINDER_HOUR] = hour
            prefs[Keys.DAILY_REMINDER_MINUTE] = minute
        }
    }

    suspend fun setFocusSound(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FOCUS_SOUND_ENABLED] = enabled }
    }

    suspend fun setFocusVibration(enabled: Boolean) {
        context.dataStore.edit { it[Keys.FOCUS_VIBRATION_ENABLED] = enabled }
    }

    suspend fun setDailyFocusGoal(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(30, 720) }
    }

    suspend fun setThemePreset(presetId: String) {
        context.dataStore.edit { it[Keys.THEME_PRESET_ID] = presetId }
    }

    suspend fun setThemeMode(mode: String) {
        val safe = if (mode in setOf("system", "light", "dark")) mode else "system"
        context.dataStore.edit { it[Keys.THEME_MODE] = safe }
    }

    suspend fun toggleFlashcardMastered(cardId: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.MASTERED_FLASHCARD_IDS] ?: emptySet()
            prefs[Keys.MASTERED_FLASHCARD_IDS] = if (cardId in current) {
                current - cardId
            } else {
                current + cardId
            }
        }
    }

    suspend fun resetFlashcardsMastery(cardIds: Set<String>) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.MASTERED_FLASHCARD_IDS] ?: emptySet()
            prefs[Keys.MASTERED_FLASHCARD_IDS] = current - cardIds
        }
    }

    suspend fun setProfilePhotoPath(path: String) {
        context.dataStore.edit { it[Keys.PROFILE_PHOTO_PATH] = path }
    }

    suspend fun setCountdownHomeSlot(slot: Int) {
        context.dataStore.edit { it[Keys.COUNTDOWN_HOME_SLOT] = slot.coerceIn(0, 4) }
    }

    suspend fun saveVerifiedPhone(e164Phone: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VERIFIED_PHONE_NUMBER] = e164Phone.trim()
            prefs[Keys.IS_PHONE_VERIFIED] = e164Phone.trim().isNotBlank()
        }
    }

    suspend fun clearVerifiedPhone() {
        context.dataStore.edit { prefs ->
            prefs[Keys.VERIFIED_PHONE_NUMBER] = ""
            prefs[Keys.IS_PHONE_VERIFIED] = false
        }
    }

    suspend fun addRecentCustomVideo(title: String, url: String) {
        context.dataStore.edit { prefs ->
            val current = parseRecentCustomVideos(prefs[Keys.RECENT_CUSTOM_VIDEOS] ?: "[]")
            val updated = (listOf(title to url) + current.filterNot { it.second == url }).take(6)
            val arr = JSONArray()
            updated.forEach { (t, u) ->
                arr.put(JSONObject().put("title", t).put("url", u))
            }
            prefs[Keys.RECENT_CUSTOM_VIDEOS] = arr.toString()
        }
    }

    suspend fun removeRecentCustomVideo(url: String) {
        context.dataStore.edit { prefs ->
            val current = parseRecentCustomVideos(prefs[Keys.RECENT_CUSTOM_VIDEOS] ?: "[]")
            val arr = JSONArray()
            current.filterNot { it.second == url }.forEach { (t, u) ->
                arr.put(JSONObject().put("title", t).put("url", u))
            }
            prefs[Keys.RECENT_CUSTOM_VIDEOS] = arr.toString()
        }
    }

    suspend fun addRecentDocument(name: String, uri: String, mimeType: String, sizeBytes: Long) {
        context.dataStore.edit { prefs ->
            val current = parseRecentDocuments(prefs[Keys.RECENT_DOCUMENTS] ?: "[]")
            val entry = SavedDocEntry(name = name, uri = uri, mimeType = mimeType, sizeBytes = sizeBytes)
            val updated = (listOf(entry) + current.filterNot { it.uri == uri }).take(10)
            val arr = JSONArray()
            updated.forEach { d ->
                arr.put(
                    JSONObject()
                        .put("name", d.name)
                        .put("uri", d.uri)
                        .put("mimeType", d.mimeType)
                        .put("sizeBytes", d.sizeBytes)
                )
            }
            prefs[Keys.RECENT_DOCUMENTS] = arr.toString()
        }
    }

    suspend fun removeRecentDocument(uri: String) {
        context.dataStore.edit { prefs ->
            val current = parseRecentDocuments(prefs[Keys.RECENT_DOCUMENTS] ?: "[]")
            val arr = JSONArray()
            current.filterNot { it.uri == uri }.forEach { d ->
                arr.put(
                    JSONObject()
                        .put("name", d.name)
                        .put("uri", d.uri)
                        .put("mimeType", d.mimeType)
                        .put("sizeBytes", d.sizeBytes)
                )
            }
            prefs[Keys.RECENT_DOCUMENTS] = arr.toString()
        }
    }

    data class SavedDocEntry(
        val name: String,
        val uri: String,
        val mimeType: String,
        val sizeBytes: Long,
    )

    companion object {
        fun parseRecentCustomVideos(raw: String): List<Pair<String, String>> = runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val title = obj.optString("title").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val url = obj.optString("url").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                title to url
            }
        }.getOrDefault(emptyList())

        fun parseRecentDocuments(raw: String): List<SavedDocEntry> = runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val name = obj.optString("name").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val uri = obj.optString("uri").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val mimeType = obj.optString("mimeType", "*/*")
                val sizeBytes = obj.optLong("sizeBytes", -1L)
                SavedDocEntry(name = name, uri = uri, mimeType = mimeType, sizeBytes = sizeBytes)
            }
        }.getOrDefault(emptyList())
    }
}
