package com.example.mypoc.face_verification

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class VerificationStep {
    STEP_1_IDENTITY,
    STEP_2_MATCHING,
    STEP_3_FACE_MATCH
}

class FaceVerificationViewModel(context: Context) : ViewModel() {

    private val faceManager = FaceEmbeddingManager(context)
    private val textEngine = TextVerificationEngine()
    private val kycManager = FullKycManager(context)

    private val _uiState = MutableStateFlow(FaceVerificationUiState())
    val uiState: StateFlow<FaceVerificationUiState> = _uiState

    private var idCardEmbedding: FloatArray? = null
    private var selfieEmbedding: FloatArray? = null
    private var isProcessing = false

    fun onNameChange(name: String) {
        _uiState.value = _uiState.value.copy(inputName = name)
    }

    fun onDobChange(dob: String) {
        _uiState.value = _uiState.value.copy(inputDob = dob)
    }

    fun onNationalityChange(nationality: String) {
        _uiState.value = _uiState.value.copy(inputNationality = nationality)
    }

    fun onAddressChange(address: String) {
        _uiState.value = _uiState.value.copy(inputAddress = address)
    }

    fun onCityChange(city: String) {
        _uiState.value = _uiState.value.copy(inputCity = city)
    }

    fun onPostalCodeChange(postalCode: String) {
        _uiState.value = _uiState.value.copy(inputPostalCode = postalCode)
    }

    fun onIdCardSelected(bitmap: Bitmap) {
        _uiState.value = _uiState.value.copy(idCardBitmap = bitmap)
    }

    fun proceedToStep2() {
        if (_uiState.value.idCardBitmap == null) return
        
        _uiState.value = _uiState.value.copy(
            currentStep = VerificationStep.STEP_2_MATCHING,
            isProcessingOcr = true
        )
        
        viewModelScope.launch {
            try {
                val bitmap = _uiState.value.idCardBitmap!!
                // 1. Extract Data using TextVerificationEngine
                val extractedData = textEngine.extractIdData(bitmap)
                
                // 2. Extract Face from ID Card
                val idFaceBitmap = faceManager.cropFace(bitmap)
                if (idFaceBitmap != null) {
                    idCardEmbedding = faceManager.generateEmbedding(idFaceBitmap)
                }

                _uiState.value = _uiState.value.copy(
                    ocrName = extractedData.parsedName ?: "",
                    ocrDob = extractedData.parsedDob ?: "",
                    ocrDocNo = extractedData.docNo ?: "",
                    ocrExpiry = extractedData.expiryDate ?: "",
                    ocrAddress = extractedData.parsedAddress ?: "",
                    idFaceBitmap = idFaceBitmap,
                    isProcessingOcr = false
                )
                validateDetails()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isProcessingOcr = false)
            }
        }
    }

    fun proceedToStep3() {
        _uiState.value = _uiState.value.copy(currentStep = VerificationStep.STEP_3_FACE_MATCH)
    }

    fun onSelfieSelected(bitmap: Bitmap) {
        _uiState.value = _uiState.value.copy(selfieBitmap = bitmap)
        viewModelScope.launch {
            val faceBitmap = faceManager.cropFace(bitmap)
            if (faceBitmap != null) {
                selfieEmbedding = faceManager.generateEmbedding(faceBitmap)
            }
        }
    }

    fun onFrameCaptured(bitmap: Bitmap) {
        if (isProcessing) return
        isProcessing = true
        
        viewModelScope.launch {
            try {
                val faceBitmap = faceManager.cropFace(bitmap)
                if (faceBitmap != null) {
                    val currentEmbedding = faceManager.generateEmbedding(faceBitmap)
                    
                    val similarityToId = idCardEmbedding?.let {
                        faceManager.calculateCosineSimilarity(it, currentEmbedding)
                    } ?: 0f
                    
                    val similarityToProfile = selfieEmbedding?.let {
                        faceManager.calculateCosineSimilarity(it, currentEmbedding)
                    } ?: 0f

                    val faceMatched = (idCardEmbedding != null && similarityToId > 0.65f) || (selfieEmbedding != null && similarityToProfile > 0.65f)

                    _uiState.value = _uiState.value.copy(
                        currentFace = faceBitmap,
                        similarityToId = similarityToId,
                        similarityToProfile = similarityToProfile,
                        faceMatched = faceMatched
                    )
                } else {
                    _uiState.value = _uiState.value.copy(currentFace = null)
                }
                updateOverallVerification()
            } catch (e: Exception) {
                // Handle or log error
            } finally {
                isProcessing = false
            }
        }
    }

    private fun validateDetails() {
        val state = _uiState.value
        val userInput = UserInputData(
            expectedName = state.inputName,
            expectedAddress = state.inputAddress,
            expectedDob = state.inputDob
        )
        val extracted = ExtractedIdData(
            rawText = "", 
            parsedName = state.ocrName,
            parsedAddress = state.ocrAddress,
            parsedDob = state.ocrDob
        )
        
        val verificationResult = textEngine.verifyDetails(userInput, extracted)

        _uiState.value = _uiState.value.copy(
            nameMatched = verificationResult.isNameMatched,
            dobMatched = verificationResult.isDobMatched,
            addressMatched = verificationResult.isAddressMatched
        )
        updateOverallVerification()
    }

    private fun updateOverallVerification() {
        val state = _uiState.value
        val isVerified = state.nameMatched && state.dobMatched && state.faceMatched
        _uiState.value = _uiState.value.copy(isVerified = isVerified)
    }

    override fun onCleared() {
        super.onCleared()
        faceManager.close()
    }
}

data class FaceVerificationUiState(
    val currentStep: VerificationStep = VerificationStep.STEP_1_IDENTITY,
    val currentFace: Bitmap? = null,
    val idCardBitmap: Bitmap? = null,
    val idFaceBitmap: Bitmap? = null,
    val selfieBitmap: Bitmap? = null,
    val isProcessingOcr: Boolean = false,
    val similarityToId: Float = 0f,
    val similarityToProfile: Float = 0f,
    
    val inputName: String = "",
    val inputDob: String = "",
    val inputNationality: String = "",
    val inputAddress: String = "",
    val inputCity: String = "",
    val inputPostalCode: String = "",
    
    val ocrName: String = "",
    val ocrDob: String = "",
    val ocrDocNo: String = "",
    val ocrExpiry: String = "",
    val ocrAddress: String = "",
    
    val nameMatched: Boolean = false,
    val dobMatched: Boolean = false,
    val addressMatched: Boolean = false,
    val faceMatched: Boolean = false,
    
    val isVerified: Boolean = false
)
