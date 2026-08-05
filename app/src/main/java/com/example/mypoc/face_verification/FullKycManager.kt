package com.example.mypoc.face_verification

import android.content.Context
import android.graphics.Bitmap

class FullKycManager(context: Context) {

    private val faceManager = FaceEmbeddingManager(context)
    private val textEngine = TextVerificationEngine()

    suspend fun executeCompleteKyc(
        liveCameraFrame: Bitmap,
        profileImage: Bitmap,
        idCardImage: Bitmap,
        expectedData: UserInputData
    ): KycVerificationResult? {

        // --- STEP 1: Face Extraction ---
        val liveFace = faceManager.cropFace(liveCameraFrame) ?: return null
        val profileFace = faceManager.cropFace(profileImage) ?: return null
        val idFace = faceManager.cropFace(idCardImage) ?: return null

        // --- STEP 2: Vector Embeddings & Similarity Scores ---
        val liveVector = faceManager.generateEmbedding(liveFace)
        val profileVector = faceManager.generateEmbedding(profileFace)
        val idVector = faceManager.generateEmbedding(idFace)

        val liveVsProfileScore = faceManager.calculateCosineSimilarity(liveVector, profileVector)
        val liveVsIdScore = faceManager.calculateCosineSimilarity(liveVector, idVector)

        val faceMatchThreshold = 0.65f
        val isFaceMatched = liveVsProfileScore >= faceMatchThreshold && liveVsIdScore >= faceMatchThreshold

        // --- STEP 3: Text OCR & Fuzzy Matching ---
        val extractedIdData = textEngine.extractIdData(idCardImage)
        val textResult = textEngine.verifyDetails(expectedData, extractedIdData)

        // --- STEP 4: Final Validation ---
        val isFullyVerified = isFaceMatched && textResult.isOverallTextPassed

        return KycVerificationResult(
            liveVsProfileFaceScore = liveVsProfileScore,
            liveVsIdFaceScore = liveVsIdScore,
            isFaceMatched = isFaceMatched,
            textVerification = textResult,
            isFullyVerified = isFullyVerified
        )
    }
}