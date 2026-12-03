package com.manuelacastaneda.holocron

import android.app.Application
import com.manuelacastaneda.holocron.di.AppContainer

class HolocronApp : Application() {
    val container = AppContainer()
}
