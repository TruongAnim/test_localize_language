package com.truonganim.testlocalize.utils

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

object LocaleHelper {
    private const val PREF_NAME = "language_pref"
    private const val KEY_LANGUAGE = "selected_language"

    const val LANGUAGE_ENGLISH = "en"
    const val LANGUAGE_VIETNAMESE = "vi"

    /**
     * Save the selected language to SharedPreferences
     */
    fun saveLanguage(context: Context, languageCode: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply()
    }

    /**
     * Get the saved language from SharedPreferences
     */
    fun getSavedLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANGUAGE, LANGUAGE_ENGLISH) ?: LANGUAGE_ENGLISH
    }

    /**
     * Apply the language to the app
     */
    fun applyLanguage(context: Context, languageCode: String) {
        saveLanguage(context, languageCode)
        val locale = Locale(languageCode)
        val configuration = Configuration(context.resources.configuration)
        updateLocaleConfiguration(configuration, locale)
    }

    /**
     * Update locale configuration for all Android versions
     */
    private fun updateLocaleConfiguration(configuration: Configuration, newLocale: Locale): Configuration {
        Locale.setDefault(newLocale)
        configuration.setLocale(newLocale)
        val localeList = LocaleList(newLocale)
        LocaleList.setDefault(localeList)
        configuration.setLocales(localeList)

        // If Device is running Android 14+
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.TIRAMISU) {
            val android14OrAboveLocale = LocaleListCompat.forLanguageTags(newLocale.language)
            AppCompatDelegate.setApplicationLocales(android14OrAboveLocale)
        }
        return configuration
    }

    /**
     * Get current locale
     */
    fun getCurrentLocale(context: Context): Locale {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.resources.configuration.locales[0]
        } else {
            @Suppress("DEPRECATION")
            context.resources.configuration.locale
        }
    }

    /**
     * Wrap context with locale for activities
     */
    fun wrapContext(context: Context): Context {
        val languageCode = getSavedLanguage(context)
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val config = Configuration(context.resources.configuration)
        updateLocaleConfiguration(config, locale)

        return context.createConfigurationContext(config)
    }
}

