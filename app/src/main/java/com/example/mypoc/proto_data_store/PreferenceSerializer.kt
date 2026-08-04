package com.example.mypoc.proto_data_store

import androidx.datastore.core.Serializer
import com.example.mypoc.Preference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.io.OutputStream

object PreferenceSerializer : Serializer<Preference> {
    override val defaultValue: Preference
        get() = Preference.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): Preference {
        return try {
            val encrypted = input.readBytes()
            if (encrypted.isEmpty()) {
                defaultValue
            } else {
                val decrypted = TinkManager.decrypt(encrypted)
                Preference.parseFrom(decrypted)

            }
        } catch (e: Exception) {
            e.printStackTrace()
            defaultValue
        }
    }

    override suspend fun writeTo(t: Preference, output: OutputStream) {
        val bytes = t.toByteArray()
        val encrypted = TinkManager.encrypt(bytes)
        withContext(Dispatchers.IO) {
            output.write(encrypted)
        }
    }


}