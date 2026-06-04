package com.example.mypoc.root_device

import android.content.Context
import com.google.android.play.core.integrity.IntegrityManagerFactory
import com.google.android.play.core.integrity.IntegrityTokenRequest

class ClassicIntegrityHelper(context: Context) {

    private val integrityManager = IntegrityManagerFactory.create(context.applicationContext)
    private val cloudProjectNumber = 472236727152L
    private val serverNonce = "AAAAAAAAAAAAAAAAAAAAAA"  // nonce should be provide by backend
    fun requestClassicToken(
        onTokenResult: (String?) -> Unit
    ) {
        // Classic API expects a Base64-encoded string nonce or raw bytes.
        // It must be web-safe, unpadded, and bind your session or transaction.
        val tokenRequest = IntegrityTokenRequest.builder()
            .setNonce(serverNonce)
            .setCloudProjectNumber(cloudProjectNumber)
            .build()

        integrityManager.requestIntegrityToken(tokenRequest)
            .addOnSuccessListener { integrityTokenResponse ->
                val integrityToken = integrityTokenResponse.token()
                // Send this token back to your backend to be decrypted and verified
                onTokenResult(integrityToken)
            }
            .addOnFailureListener { exception ->
                // Handle errors (e.g., APP_NOT_INSTALLED, NETWORK_ERROR, PLAY_SERVICES_NOT_FOUND)
                exception.printStackTrace()
                onTokenResult(null)
            }
    }
}