package com.example.parkmate.utils

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class ThemeMode(val displayName: String) {
    LIGHT("Chiaro"),
    DARK("Scuro"),
    SYSTEM("Sistema")
}

object ThemeHelper {
    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeMode> = _themeMode

    fun init(context: Context) {
        val saved = context.getSharedPreferences("theme", Context.MODE_PRIVATE).getInt("mode", 2)
        _themeMode.value = ThemeMode.entries.getOrElse(saved) { ThemeMode.SYSTEM }
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        context.getSharedPreferences("theme", Context.MODE_PRIVATE).edit { putInt("mode", mode.ordinal) }
        _themeMode.value = mode
    }
}
