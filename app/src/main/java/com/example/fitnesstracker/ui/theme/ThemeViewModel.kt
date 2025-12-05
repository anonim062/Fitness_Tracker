package com.example.fitnesstracker.ui.theme

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class ThemeViewModel(context: Context) : ViewModel() {
    private val sharedPreferences = context.getSharedPreferences("ThemePrefs", Context.MODE_PRIVATE)
    private val _isDarkTheme = mutableStateOf(sharedPreferences.getBoolean("isDarkTheme", false))

    val isDarkTheme: State<Boolean> = _isDarkTheme

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
        sharedPreferences.edit().putBoolean("isDarkTheme", _isDarkTheme.value).apply()
    }
}
