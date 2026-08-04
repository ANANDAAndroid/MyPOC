package com.example.mypoc

import android.app.Application
import com.google.android.libraries.places.api.Places

class MyPocApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Places.initializeWithNewPlacesApiEnabled(this, BuildConfig.gmpApiKey)
    }
}