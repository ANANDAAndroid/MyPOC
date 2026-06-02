package com.example.mypoc.ssl_pinning

data class SSLPinningUiState(
    val url: String = "https://untrusted-root.badssl.com/",
    val isLoading: Boolean = false,
    val result: String? = null,
    val isError: Boolean = false
)

//https://expired.badssl.com/
//https://wrong.host.badssl.com/
//https://self-signed.badssl.com/
//https://untrusted-root.badssl.com/
//https://revoked.badssl.com/
//https://pinning-test.badssl.com/
