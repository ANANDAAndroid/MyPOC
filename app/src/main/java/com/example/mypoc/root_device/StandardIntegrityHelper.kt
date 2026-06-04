package com.example.mypoc.root_device

import android.content.Context
import android.util.Base64
import android.util.Log
import com.google.android.play.core.integrity.IntegrityManagerFactory
import com.google.android.play.core.integrity.StandardIntegrityManager
import java.security.MessageDigest

class StandardIntegrityHelper(applicationContext: Context) {

    private val tag = "StandardIntegrityHelper"
    private val standardIntegrityManager = IntegrityManagerFactory.createStandard(applicationContext)
    private val cloudProjectNumber = 472236727152L

    companion object {
        private var standardIntegrityTokenProvider: StandardIntegrityManager.StandardIntegrityTokenProvider? = null
    }

    fun warmUpIntegrityProvider(onComplete: (Boolean) -> Unit) {
        if (standardIntegrityTokenProvider != null) {
            onComplete(true)
            return
        }

        val prepareRequest = StandardIntegrityManager.PrepareIntegrityTokenRequest.builder()
            .setCloudProjectNumber(cloudProjectNumber)
            .build()

        standardIntegrityManager.prepareIntegrityToken(prepareRequest)
            .addOnSuccessListener { provider ->
                Log.d(tag, "Integrity provider warmed up successfully")
                standardIntegrityTokenProvider = provider
                onComplete(true)
            }
            .addOnFailureListener { exception ->
                Log.e(tag, "Failed to warm up integrity provider", exception)
                onComplete(false)
            }
    }

    fun requestStandardToken(requestParamsRawString: String, onTokenResult: (String?) -> Unit) {
        val provider = standardIntegrityTokenProvider
        if (provider == null) {
            // Fallback: Attempt to handle if provider wasn't warmed up yet
            warmUpIntegrityProvider { success ->
                if (success) {
                    requestStandardToken(requestParamsRawString, onTokenResult)
                } else {
                    onTokenResult(null)
                }
            }
            return
        }

        // Generate a SHA-256 hash of the request parameters to bind to the token
        val requestHash = MessageDigest.getInstance("SHA-256")
            .digest(requestParamsRawString.toByteArray(Charsets.UTF_8))
            .let { bytes -> Base64.encodeToString(bytes, Base64.NO_WRAP or Base64.URL_SAFE) }

        val tokenRequest = StandardIntegrityManager.StandardIntegrityTokenRequest.builder()
            .setRequestHash(requestHash)
            .build()

        provider.request(tokenRequest)
            .addOnSuccessListener { tokenResponse ->
                val integrityToken = tokenResponse.token()
                Log.d(tag, "Integrity token received successfully")
                // Send this token along with your actual API payload to your backend server
                onTokenResult(integrityToken)
            }
            .addOnFailureListener { exception ->
                Log.e(tag, "Failed to request integrity token", exception)
                onTokenResult(null)
            }
    }
}