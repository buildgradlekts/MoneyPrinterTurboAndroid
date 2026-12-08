package com.moneyprinterturbo.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.WhileSubscribed
import androidx.lifecycle.viewmodel.ViewModel
import androidx.lifecycle.viewmodel.viewModelScope
import com.moneyprinterturbo.storage.data.prefs.AppPreferences
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val preferences = AppPreferences(application)

    val themeDark: StateFlow<Boolean> =
        preferences.themeDark.stateIn(
            scope = viewModelScope,
            started = WhileSubscribed(5_000),
            initialValue = false,
        )

    fun setThemeDark(value: Boolean) {
        viewModelScope.launch { preferences.setThemeDark(value) }
    }
}
