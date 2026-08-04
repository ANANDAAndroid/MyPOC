package com.example.mypoc

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.datastore.dataStore
import androidx.lifecycle.lifecycleScope
import com.example.mypoc.proto_data_store.PreferenceRepository
import com.example.mypoc.proto_data_store.PreferenceSerializer
import com.example.mypoc.ssl_pinning.SSLPinningScreen
import com.example.mypoc.ui.theme.MyPOCTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    companion object {
        val Context.userDataStore by dataStore(
            fileName = "user.pb",
            serializer = PreferenceSerializer
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = PreferenceRepository(userDataStore)
        lifecycleScope.launch {
            repository.saveData()
            repository.getData()
        }

        setContent {
            MyPOCTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        //SSLPinningScreen()
                    }
                }
            }
        }
    }
}