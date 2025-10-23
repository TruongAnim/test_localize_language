package com.truonganim.testlocalize.ui.language

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.truonganim.testlocalize.utils.LocaleHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LanguageUiState(
    val selectedLanguage: String = LocaleHelper.LANGUAGE_ENGLISH,
    val isSaved: Boolean = false
)

class LanguageViewModel(application: Application) : AndroidViewModel(application) {
    
    private val _uiState = MutableStateFlow(LanguageUiState())
    val uiState: StateFlow<LanguageUiState> = _uiState.asStateFlow()
    
    init {
        loadSavedLanguage()
    }
    
    private fun loadSavedLanguage() {
        val savedLanguage = LocaleHelper.getSavedLanguage(getApplication())
        _uiState.value = _uiState.value.copy(selectedLanguage = savedLanguage)
    }
    
    fun selectLanguage(languageCode: String) {
        _uiState.value = _uiState.value.copy(
            selectedLanguage = languageCode,
            isSaved = false
        )
    }
    
    fun saveLanguage() {
        viewModelScope.launch {
            val languageCode = _uiState.value.selectedLanguage
            LocaleHelper.applyLanguage(getApplication(), languageCode)
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }
    
    fun resetSavedState() {
        _uiState.value = _uiState.value.copy(isSaved = false)
    }
}

