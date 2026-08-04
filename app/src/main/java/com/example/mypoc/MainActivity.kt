package com.example.mypoc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.mypoc.google_map_auto_complete_new.screen.PlaceSearchScreen
import com.example.mypoc.ssl_pinning.SSLPinningScreen
import com.example.mypoc.ui.theme.MyPOCTheme
import com.google.android.libraries.places.api.model.Place

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyPOCTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        //SSLPinningScreen()
                        PlaceSearchScreen()
                    }
                }
            }
        }
    }
}