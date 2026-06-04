package com.example.mypoc

import android.app.Application
import com.example.mypoc.root_device.StandardIntegrityHelper

class MyApplication: Application() {

    override fun onCreate() {
        super.onCreate()

       val standardIntegrityHelper= StandardIntegrityHelper(applicationContext)
        standardIntegrityHelper.warmUpIntegrityProvider {
            println("Integrity Provider warmed Up $it")
        }
    }
}