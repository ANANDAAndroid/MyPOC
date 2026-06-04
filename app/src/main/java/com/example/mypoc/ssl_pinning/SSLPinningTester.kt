package com.example.mypoc.ssl_pinning

import android.app.Application
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CertificatePinner
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Url
import java.io.InputStream
import java.security.KeyStore
import java.security.cert.CertificateFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager

interface SSLPinningApi {
    @GET
    suspend fun testUrl(@Url url: String): ResponseBody
}

class SSLPinningTester {
/*----------------------------------------------------------------*/
    val certificatePinner = CertificatePinner.Builder()
        .add("*.badssl.com","sha256/gMmmm0NeAsTPXOXc+MdUiukZBAnYN2Si1xSUTU3VKfQ=")
        .add("*.badssl.com","sha256/k3XnEYQCK79AtL9GYnT/nyhsabas03V+bhRQYHQbpXU=")
        .build()
/*----------------------------------------------------------------*/

    // 1. Load your certificate from the assets folder
    /*val cf = CertificateFactory.getInstance("X.509")
    val certInputStream: InputStream = Application().assets.open("server_certificate.crt")
    val certificate = certInputStream.use { cf.generateCertificate(it) }

    // 2. Create a KeyStore containing our trusted certificate
    val keyStoreType = KeyStore.getDefaultType()
    val keyStore = KeyStore.getInstance(keyStoreType).apply {
        load(null, null)
        setCertificateEntry("server", certificate)
    }

    // 3. Create a TrustManagerFactory that trusts the certificates in our KeyStore
    val tmfAlgorithm = TrustManagerFactory.getDefaultAlgorithm()
    val tmf = TrustManagerFactory.getInstance(tmfAlgorithm).apply {
        init(keyStore)
    }

    // 4. Extract the X509TrustManager
    val trustManagers = tmf.trustManagers
    val trustManager = trustManagers[0] as X509TrustManager

    // 5. Create an SSLContext using the TrustManager
    val sslContext = SSLContext.getInstance("TLS").apply {
        init(null, tmf.trustManagers, null)
    }*/

    /*-------------------------------------------------------------------------------*/
    val client = OkHttpClient.Builder()
        .certificatePinner(certificatePinner) // use in case of key pinning
       // .sslSocketFactory(sslContext.socketFactory,trustManager) // use in case of certificate pinning // don't use both at a time
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://example.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(SSLPinningApi::class.java)


    suspend fun testConnection(urlString: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            retrofit.testUrl(urlString)
            Result.success("Connection Successful! SSL Pinning Verified.")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

