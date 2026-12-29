package ru.kurs.atmosfera.ui

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import java.util.Locale

class Appearance(context: Context) {
    private val store = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    val language get() = store.getString("language", "ru") ?: "ru"
    val mode get() = store.getInt("mode", AppCompatDelegate.MODE_NIGHT_NO)

    fun localized(base: Context): Context {
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(language))
        return base.createConfigurationContext(config)
    }

    fun setLanguage(tag: String) {
        store.edit().putString("language", tag).apply()
    }

    fun applyMode(value: Int) {
        store.edit().putInt("mode", value).apply()
        AppCompatDelegate.setDefaultNightMode(value)
    }
}
