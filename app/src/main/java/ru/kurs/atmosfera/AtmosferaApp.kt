package ru.kurs.atmosfera

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import ru.kurs.atmosfera.ui.Appearance
import ru.kurs.atmosfera.di.AppContainer

class AtmosferaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(Appearance(this).mode)
    }

    val container by lazy { AppContainer(this) }
}
