package ru.kurs.atmosfera

import android.app.Application
import ru.kurs.atmosfera.di.AppContainer

class AtmosferaApp : Application() {
    val container by lazy { AppContainer(this) }
}
