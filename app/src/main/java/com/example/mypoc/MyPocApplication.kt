package com.example.mypoc

import android.app.Application
import com.example.mypoc.proto_data_store.TinkManager

class MyPocApplication: Application() {
    override fun onCreate() {
        super.onCreate()

        TinkManager.initialize(this)
    }
}