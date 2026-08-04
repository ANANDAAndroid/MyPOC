package com.example.mypoc.proto_data_store

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager

object TinkManager {
    private const val KEYSET_NAME = "master_keyset"
    private lateinit var aead: Aead

    fun initialize(context: Context) {

        AeadConfig.register()
        val keySetHandle = AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, "tink_pref")
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri("android-keystore://master_key")
            .build()
            .keysetHandle

        aead = keySetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)

    }

    fun encrypt(byteArray: ByteArray): ByteArray {
        return aead.encrypt(byteArray, null)
    }

    fun decrypt(byteArray: ByteArray): ByteArray {
        return aead.decrypt(byteArray, null)
    }
}