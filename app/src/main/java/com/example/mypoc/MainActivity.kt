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
import com.example.mypoc.root_device.ClassicIntegrityHelper
import com.example.mypoc.root_device.RootChecking
import com.example.mypoc.root_device.StandardIntegrityHelper
import com.example.mypoc.ssl_pinning.SSLPinningScreen
import com.example.mypoc.ui.theme.MyPOCTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        RootChecking(this)
        val standardIntegrityHelper= StandardIntegrityHelper(applicationContext)
        val classicIntegrityHelper= ClassicIntegrityHelper(applicationContext)
        standardIntegrityHelper.requestStandardToken("test") {
            println("IntegrityRequestStandardToken $it")
        }

        classicIntegrityHelper.requestClassicToken {
            println("IntegrityRequestSClassicToken $it")
        }
        setContent {
            MyPOCTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        SSLPinningScreen()
                    }
                }
            }
        }
    }
}