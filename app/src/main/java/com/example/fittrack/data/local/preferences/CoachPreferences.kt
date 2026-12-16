package com.example.fittrack.data.local.preferences

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CoachPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _apiKey = MutableStateFlow(prefs.getString(KEY_GEMINI_API_KEY, "")?.trim().orEmpty())
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    fun guardarApiKey(key: String) {
        val limpia = key.trim()
        prefs.edit().putString(KEY_GEMINI_API_KEY, limpia).apply()
        _apiKey.value = limpia
    }

    companion object {
        private const val PREFS_NAME = "fittrack_coach_prefs"
        private const val KEY_GEMINI_API_KEY = "gemini_api_key"
    }
}
