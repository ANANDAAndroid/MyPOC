package com.example.mypoc.face_verification

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Rect
import com.example.mypoc.ml.Mobilefacenet
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlinx.coroutines.tasks.await

class FaceEmbeddingManager(context: Context) {

    private val faceDetector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .build()
    )

    private val model = Mobilefacenet.newInstance(context)
    private val inputSize = 112

    private val imageProcessor = ImageProcessor.Builder()
        .add(ResizeOp(inputSize, inputSize, ResizeOp.ResizeMethod.BILINEAR))
        .add(NormalizeOp(127.5f, 128.0f))
        .build()

    suspend fun cropFace(bitmap: Bitmap): Bitmap? {
        val image = InputImage.fromBitmap(bitmap, 0)
        val faces = try {
            faceDetector.process(image).await()
        } catch (e: Exception) {
            emptyList()
        }
        
        if (faces.isEmpty()) return null

        val bounds: Rect = faces.maxByOrNull { it.boundingBox.width() * it.boundingBox.height() }!!.boundingBox
        val left = max(0, bounds.left)
        val top = max(0, bounds.top)
        val width = min(bitmap.width - left, bounds.width())
        val height = min(bitmap.height - top, bounds.height())

        return if (width > 0 && height > 0) {
            Bitmap.createBitmap(bitmap, left, top, width, height)
        } else null
    }

    fun generateEmbedding(faceBitmap: Bitmap): FloatArray {
        var tensorImage = TensorImage.fromBitmap(faceBitmap)
        tensorImage = imageProcessor.process(tensorImage)

        val outputs = model.process(tensorImage.tensorBuffer)
        val embedding = outputs.outputFeature0AsTensorBuffer.floatArray
        
        return normalize(embedding)
    }

    fun calculateCosineSimilarity(vectorA: FloatArray, vectorB: FloatArray): Float {
        var dot = 0.0f
        var normA = 0.0f
        var normB = 0.0f
        for (i in vectorA.indices) {
            dot += vectorA[i] * vectorB[i]
            normA += vectorA[i] * vectorA[i]
            normB += vectorB[i] * vectorB[i]
        }
        if (normA == 0f || normB == 0f) return 0f
        return dot / (sqrt(normA) * sqrt(normB))
    }

    private fun normalize(vector: FloatArray): FloatArray {
        var sum = 0.0f
        for (v in vector) sum += v * v
        val norm = sqrt(sum)
        if (norm == 0f) return vector
        return FloatArray(vector.size) { i -> vector[i] / norm }
    }

    fun close() {
        model.close()
        faceDetector.close()
    }
}
