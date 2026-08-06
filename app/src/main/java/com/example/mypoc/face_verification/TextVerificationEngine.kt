package com.example.mypoc.face_verification

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import java.util.regex.Pattern

class TextVerificationEngine {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun extractIdData(idCardBitmap: Bitmap): ExtractedIdData {
        val image = InputImage.fromBitmap(idCardBitmap, 0)
        val visionText = recognizer.process(image).await()
        val rawText = visionText.text

        val parsedDob = extractDateOfBirth(rawText)
        val parsedName = extractNameCandidate(rawText)
        val parsedAddress = extractAddressLines(rawText)
        val docNo = extractDocNo(rawText)
        val expiryDate = extractExpiryDate(rawText)

        return ExtractedIdData(rawText, parsedName, parsedAddress, parsedDob, docNo, expiryDate)
    }

    fun verifyDetails(expected: UserInputData, extracted: ExtractedIdData): TextVerificationResult {
        // 1. Name Similarity
        val cleanExpectedName = normalizeText(expected.expectedName)
        val cleanExtractedName = normalizeText(extracted.parsedName ?: extracted.rawText)
        val nameScore = calculateFuzzySimilarity(cleanExpectedName, cleanExtractedName)

        // 2. Address Similarity
        val cleanExpectedAddr = normalizeText(expected.expectedAddress)
        val cleanExtractedAddr = normalizeText(extracted.parsedAddress ?: extracted.rawText)
        val addressScore = calculateFuzzySimilarity(cleanExpectedAddr, cleanExtractedAddr)

        // 3. DOB Verification
        val cleanExpectedDob = expected.expectedDob.replace(Regex("[^0-9]"), "")
        val cleanExtractedDob = (extracted.parsedDob ?: extracted.rawText).replace(Regex("[^0-9]"), "")
        val isDobMatched = cleanExpectedDob.isNotEmpty() && cleanExtractedDob.contains(cleanExpectedDob)

        val isNamePassed = nameScore >= 0.75
        val isAddressPassed = addressScore >= 0.65
        val overallTextPassed = isNamePassed && isAddressPassed && isDobMatched

        return TextVerificationResult(
            isNameMatched = isNamePassed,
            nameScore = nameScore,
            isAddressMatched = isAddressPassed,
            addressScore = addressScore,
            isDobMatched = isDobMatched,
            isOverallTextPassed = overallTextPassed
        )
    }

    private fun extractDateOfBirth(text: String): String? {
        val dobRegex = Pattern.compile("\\b(\\d{2}[/-]\\d{2}[/-]\\d{4}|\\d{4}[/-]\\d{2}[/-]\\d{2})\\b")
        val matcher = dobRegex.matcher(text)
        return if (matcher.find()) matcher.group(1) else null
    }

    private fun extractNameCandidate(text: String): String? {
        val lines = text.lines()
        return lines.firstOrNull { line ->
            line.contains("Name", ignoreCase = true) || line.matches(Regex("^[A-Z][a-z]+(\\s[A-Z][a-z]+)+$"))
        }?.replace("Name", "", ignoreCase = true)?.trim()
    }

    private fun extractAddressLines(text: String): String {
        return text.lines().filter { line ->
            line.contains("Address", ignoreCase = true) ||
            line.contains("Street", ignoreCase = true) ||
            line.contains("Road", ignoreCase = true) ||
            line.contains("PIN", ignoreCase = true) ||
            line.contains("ZIP", ignoreCase = true)
        }.joinToString(" ")
    }

    private fun extractDocNo(text: String): String? {
        val docRegex = Pattern.compile("\\b([A-Z]{2}-\\d{9}|[A-Z]{1}\\d{8})\\b")
        val matcher = docRegex.matcher(text)
        return if (matcher.find()) matcher.group(1) else null
    }

    private fun extractExpiryDate(text: String): String? {
        val expiryRegex = Pattern.compile("\\b(\\d{2}[/-]\\d{2}[/-]\\d{4})\\b")
        val matcher = expiryRegex.matcher(text)
        // Find the second date if possible, as the first is usually DOB
        var count = 0
        while (matcher.find()) {
            count++
            if (count == 2) return matcher.group(1)
        }
        return null
    }

    private fun normalizeText(str: String): String {
        return str.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), "")
            .replace("\\s+".toRegex(), " ")
            .trim()
    }

    // Levenshtein Similarity calculation
    private fun calculateFuzzySimilarity(s1: String, s2: String): Double {
        if (s1.isEmpty() || s2.isEmpty()) return 0.0
        val distance = levenshteinDistance(s1, s2)
        val maxLen = maxOf(s1.length, s2.length)
        return 1.0 - (distance.toDouble() / maxLen)
    }

    private fun levenshteinDistance(s1: String, s2: String): Int {
        val dp = Array(s1.length + 1) { IntArray(s2.length + 1) }
        for (i in 0..s1.length) dp[i][0] = i
        for (j in 0..s2.length) dp[0][j] = j

        for (i in 1..s1.length) {
            for (j in 1..s2.length) {
                val cost = if (s1[i - 1] == s2[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[s1.length][s2.length]
    }
}