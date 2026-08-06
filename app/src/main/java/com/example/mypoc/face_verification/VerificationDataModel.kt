package com.example.mypoc.face_verification


data class UserInputData(
    val expectedName: String,
    val expectedAddress: String,
    val expectedDob: String // Format: YYYY-MM-DD or DD/MM/YYYY
)

data class ExtractedIdData(
    val rawText: String,
    val parsedName: String?,
    val parsedAddress: String?,
    val parsedDob: String?,
    val docNo: String? = null,
    val expiryDate: String? = null
)

data class TextVerificationResult(
    val isNameMatched: Boolean,
    val nameScore: Double,
    val isAddressMatched: Boolean,
    val addressScore: Double,
    val isDobMatched: Boolean,
    val isOverallTextPassed: Boolean
)

data class KycVerificationResult(
    val liveVsProfileFaceScore: Float,
    val liveVsIdFaceScore: Float,
    val isFaceMatched: Boolean,
    val textVerification: TextVerificationResult,
    val isFullyVerified: Boolean
)