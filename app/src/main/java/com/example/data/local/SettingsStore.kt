package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ImageProviderOption
import com.example.data.model.TextProviderOption
import com.example.data.model.TtsProviderOption
import com.example.data.model.VideoProviderOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.novelOsDataStore by preferencesDataStore(name = "novelos_settings")

data class NovelOsSettings(
    val textProvider: TextProviderOption = TextProviderOption.MOCK,
    val imageProvider: ImageProviderOption = ImageProviderOption.MOCK,
    val ttsProvider: TtsProviderOption = TtsProviderOption.MOCK_SILENT,
    val videoProvider: VideoProviderOption = VideoProviderOption.KEN_BURNS_FALLBACK,
    val budgetLimitUsd: Double = 0.0,
    val maxRegenAttempts: Int = 3,
    val geminiApiKey: String = "",
    val openRouterApiKey: String = "",
    val defaultIndonesianVoiceId: String = "id-ID-ArdiNeural"
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val TEXT_PROVIDER = stringPreferencesKey("text_provider")
        val IMAGE_PROVIDER = stringPreferencesKey("image_provider")
        val TTS_PROVIDER = stringPreferencesKey("tts_provider")
        val BUDGET_LIMIT = doublePreferencesKey("budget_limit_usd")
        val MAX_REGEN = intPreferencesKey("max_regen_attempts")
        val GEMINI_KEY = stringPreferencesKey("gemini_api_key")
        val OPENROUTER_KEY = stringPreferencesKey("openrouter_api_key")
        val DEFAULT_VOICE = stringPreferencesKey("default_voice_id")
    }

    val settingsFlow: Flow<NovelOsSettings> = context.novelOsDataStore.data.map { prefs ->
        NovelOsSettings(
            textProvider = prefs[Keys.TEXT_PROVIDER]?.let {
                runCatching { TextProviderOption.valueOf(it) }.getOrNull()
            } ?: TextProviderOption.MOCK,
            imageProvider = prefs[Keys.IMAGE_PROVIDER]?.let {
                runCatching { ImageProviderOption.valueOf(it) }.getOrNull()
            } ?: ImageProviderOption.MOCK,
            ttsProvider = prefs[Keys.TTS_PROVIDER]?.let {
                runCatching { TtsProviderOption.valueOf(it) }.getOrNull()
            } ?: TtsProviderOption.MOCK_SILENT,
            videoProvider = VideoProviderOption.KEN_BURNS_FALLBACK,
            budgetLimitUsd = prefs[Keys.BUDGET_LIMIT] ?: 0.0,
            maxRegenAttempts = (prefs[Keys.MAX_REGEN] ?: 3).coerceIn(1, 10),
            geminiApiKey = prefs[Keys.GEMINI_KEY] ?: "",
            openRouterApiKey = prefs[Keys.OPENROUTER_KEY] ?: "",
            defaultIndonesianVoiceId = prefs[Keys.DEFAULT_VOICE] ?: "id-ID-ArdiNeural"
        )
    }

    suspend fun updateTextProvider(option: TextProviderOption) {
        context.novelOsDataStore.edit { it[Keys.TEXT_PROVIDER] = option.name }
    }

    suspend fun updateImageProvider(option: ImageProviderOption) {
        context.novelOsDataStore.edit { it[Keys.IMAGE_PROVIDER] = option.name }
    }

    suspend fun updateTtsProvider(option: TtsProviderOption) {
        context.novelOsDataStore.edit { it[Keys.TTS_PROVIDER] = option.name }
    }

    suspend fun updateBudgetLimit(limitUsd: Double) {
        context.novelOsDataStore.edit { it[Keys.BUDGET_LIMIT] = limitUsd.coerceAtLeast(0.0) }
    }

    suspend fun updateMaxRegen(maxRegen: Int) {
        context.novelOsDataStore.edit { it[Keys.MAX_REGEN] = maxRegen.coerceIn(1, 10) }
    }

    suspend fun updateGeminiApiKey(key: String) {
        context.novelOsDataStore.edit { it[Keys.GEMINI_KEY] = key.trim() }
    }

    suspend fun updateOpenRouterApiKey(key: String) {
        context.novelOsDataStore.edit { it[Keys.OPENROUTER_KEY] = key.trim() }
    }

    suspend fun updateDefaultVoice(voiceId: String) {
        context.novelOsDataStore.edit { it[Keys.DEFAULT_VOICE] = voiceId.trim().ifEmpty { "id-ID-ArdiNeural" } }
    }
}
