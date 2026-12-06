package com.example.memfree

import android.app.Application
import com.example.memfree.di.AppContainer

class MemFreeApp : Application() {
    val container by lazy { AppContainer(this) }
}
