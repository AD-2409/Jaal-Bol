package com.jaalbol.app

import android.app.Application
import com.jaalbol.app.data.local.JaalBolDatabase

class JaalBolApplication : Application() {
    val database: JaalBolDatabase by lazy {
        JaalBolDatabase.getInstance(this)
    }
}
