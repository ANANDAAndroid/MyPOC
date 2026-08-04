package com.example.mypoc.proto_data_store

import androidx.datastore.core.DataStore
import com.example.mypoc.Preference
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first

class PreferenceRepository(private val userDataStore: DataStore<Preference>) {

    suspend fun saveData(){
        userDataStore.updateData {
            it.toBuilder()
                .setName("Ananda")
                .setAge(25)
                .build()
        }
    }

    suspend fun getData(){
        userDataStore.data.collect {
            println("data from proto ${it.name} ${it.age}")
        }
    }
}