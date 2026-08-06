package com.example.mypoc.face_verification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceVerificationScreen() {
    val context = LocalContext.current
    val viewModel: FaceVerificationViewModel = viewModel { FaceVerificationViewModel(context) }
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Identity Vault", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { /* Handle back */ }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Shield, contentDescription = "Secure")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (uiState.currentStep) {
                VerificationStep.STEP_1_IDENTITY -> IdentityInfoScreen(viewModel, uiState)
                VerificationStep.STEP_2_MATCHING -> MatchingScreen(viewModel, uiState)
                VerificationStep.STEP_3_FACE_MATCH -> FaceMatchScreen(viewModel, uiState)
            }
        }
    }
}

@Composable
fun IdentityInfoScreen(viewModel: FaceVerificationViewModel, uiState: FaceVerificationUiState) {
    val context = LocalContext.current
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            uri?.let {
                val bitmap = context.contentResolver.openInputStream(it)?.use { stream ->
                    android.graphics.BitmapFactory.decodeStream(stream)
                }
                bitmap?.let { viewModel.onIdCardSelected(it) }
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "STEP 1 OF 3",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF008080),
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { 0.33f },
                    modifier = Modifier
                        .width(100.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = Color(0xFF008080),
                    trackColor = Color.LightGray
                )
            }
            Text(
                text = "PERSONAL INFO",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Verify Identity",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Please provide your personal details exactly as they appear on your official documents to ensure a smooth verification process.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                CustomTextField(label = "LEGAL FULL NAME", value = uiState.inputName, onValueChange = viewModel::onNameChange)
                Spacer(modifier = Modifier.height(16.dp))
                CustomTextField(
                    label = "DATE OF BIRTH",
                    value = uiState.inputDob,
                    onValueChange = viewModel::onDobChange,
                    placeholder = "dd/mm/yyyy",
                    trailingIcon = Icons.Default.CalendarMonth
                )
                Spacer(modifier = Modifier.height(16.dp))
                CustomTextField(
                    label = "NATIONALITY",
                    value = uiState.inputNationality,
                    onValueChange = viewModel::onNationalityChange,
                    placeholder = "Select Country",
                    trailingIcon = Icons.Default.KeyboardArrowDown
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "RESIDENTIAL ADDRESS",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
                TextField(
                    value = uiState.inputAddress,
                    onValueChange = viewModel::onAddressChange,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent
                    ),
                    placeholder = { Text("123 Secure Lane, Apt 4B") }
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    TextField(
                        value = uiState.inputCity,
                        onValueChange = viewModel::onCityChange,
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent
                        ),
                        placeholder = { Text("City") }
                    )
                    TextField(
                        value = uiState.inputPostalCode,
                        onValueChange = viewModel::onPostalCodeChange,
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent
                        ),
                        placeholder = { Text("Postal Code") }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Identity Document", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.weight(1f))
            Surface(
                color = Color(0xFFE0E7FF),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "REQUIRED",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF4F46E5)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(
                    BorderStroke(1.dp, Color.LightGray),
                    RoundedCornerShape(12.dp)
                )
                .background(Color.White)
                .clickable { imagePickerLauncher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (uiState.idCardBitmap != null) {
                Image(
                    bitmap = uiState.idCardBitmap.asImageBitmap(),
                    contentDescription = "ID Card",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        color = Color(0xFFF3F4F6),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            Icons.Default.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.padding(12.dp),
                            tint = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Upload ID Photo", fontWeight = FontWeight.Bold)
                    Text(
                        text = "Passport, Driver's License, or National ID. Ensure all corners are visible and text is clear.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { viewModel.proceedToStep2() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Verify Details", color = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = { },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color.LightGray)
        ) {
            Text(text = "Save for Later", color = Color.Black)
        }
    }
}

@Composable
fun CustomTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    trailingIcon: ImageVector? = null
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray,
            fontWeight = FontWeight.Bold
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent
            ),
            placeholder = { Text(placeholder, color = Color.LightGray) },
            trailingIcon = trailingIcon?.let {
                { Icon(it, contentDescription = null, tint = Color.Black) }
            }
        )
    }
}

@Composable
fun MatchingScreen(viewModel: FaceVerificationViewModel, uiState: FaceVerificationUiState) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StepIndicator(currentStep = 2)
        Spacer(modifier = Modifier.height(24.dp))

        // Document Source
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Box {
                if (uiState.idCardBitmap != null) {
                    Image(
                        bitmap = uiState.idCardBitmap.asImageBitmap(),
                        contentDescription = "ID Card",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Surface(
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.BottomStart),
                    color = Color.White.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "Document Source",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Extracted Entity Data
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Extracted Entity Data", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                DataRow("Full Name", uiState.ocrName)
                DataRow("Date of Birth", uiState.ocrDob)
                DataRow("Document No.", uiState.ocrDocNo)
                DataRow("Expiry Date", uiState.ocrExpiry)
                
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFF008080), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Processing...", color = Color(0xFF008080), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatusBadge(text = "Name Matched", isMatched = uiState.nameMatched)
            StatusBadge(text = "DOB Verified", isMatched = uiState.dobMatched)
        }
        Spacer(modifier = Modifier.height(8.dp))
        StatusBadge(text = "Authenticity Check", isMatched = false, icon = Icons.Default.Refresh)

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { viewModel.proceedToStep3() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
            enabled = true // For demo, let it be clickable
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Gray)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Proceed to Face Verify", color = Color.Gray)
            }
        }
        Text(
            text = "Awaiting final background processing...",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun DataRow(label: String, value: String) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, color = Color.Gray)
            Text(text = value, fontWeight = FontWeight.Bold)
        }
        HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray.copy(alpha = 0.5f))
    }
}

@Composable
fun StatusBadge(text: String, isMatched: Boolean, icon: ImageVector? = null) {
    val backgroundColor = if (isMatched) Color(0xFFF0F9FF) else Color(0xFFFEF2F2)
    val contentColor = if (isMatched) Color(0xFF008080) else Color(0xFFB91C1C)
    
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(2.dp, contentColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon ?: if (isMatched) Icons.Default.CheckCircle else Icons.Default.Cancel, 
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = text, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = contentColor)
        }
    }
}

@Composable
fun StepIndicator(currentStep: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StepItem(1, "Step 1", isDone = currentStep > 1, isActive = currentStep == 1)
            StepItem(2, "Matching", isDone = currentStep > 2, isActive = currentStep == 2)
            StepItem(3, "Face Verify", isDone = currentStep > 3, isActive = currentStep == 3)
        }
    }
}

@Composable
fun StepItem(step: Int, label: String, isDone: Boolean, isActive: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (isDone) {
            Surface(
                modifier = Modifier.size(32.dp),
                color = Color(0xFF008080),
                shape = CircleShape
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.padding(6.dp))
            }
        } else {
            Surface(
                modifier = Modifier.size(32.dp),
                color = if (isActive) Color(0xFF1F2937) else Color.White,
                shape = CircleShape,
                border = if (!isActive) BorderStroke(1.dp, Color.LightGray) else null
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = step.toString(),
                        color = if (isActive) Color.White else Color.Gray,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            color = if (isActive) Color.Black else Color.Gray
        )
    }
}

@Composable
fun FaceMatchScreen(viewModel: FaceVerificationViewModel, uiState: FaceVerificationUiState) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
        }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Step 3 of 3",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF008080),
                    fontWeight = FontWeight.Bold
                )
                Row(modifier = Modifier.width(200.dp)) {
                    LinearProgressIndicator(progress = { 1f }, modifier = Modifier.weight(1f).height(4.dp), color = Color(0xFF008080))
                    Spacer(modifier = Modifier.width(4.dp))
                    LinearProgressIndicator(progress = { 1f }, modifier = Modifier.weight(1f).height(4.dp), color = Color(0xFF008080))
                    Spacer(modifier = Modifier.width(4.dp))
                    LinearProgressIndicator(progress = { 1f }, modifier = Modifier.weight(1f).height(4.dp), color = Color(0xFF008080))
                }
            }
            Text(
                text = "Face Matching",
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
        ) {
            if (hasCameraPermission) {
                CameraPreview(onFrameCaptured = viewModel::onFrameCaptured)
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Camera Permission Required", color = Color.White)
                }
            }
            
            // Face Oval Overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 4.dp.toPx()
                drawOval(
                    color = Color(0xFF00CED1),
                    topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.2f, size.height * 0.15f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.6f, size.height * 0.6f),
                    style = Stroke(width = strokeWidth)
                )
            }

            // ID Reference
            Surface(
                modifier = Modifier
                    .padding(16.dp)
                    .size(80.dp, 100.dp)
                    .align(Alignment.TopEnd),
                shape = RoundedCornerShape(8.dp),
                color = Color.White
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (uiState.idFaceBitmap != null) {
                        Image(
                            bitmap = uiState.idFaceBitmap.asImageBitmap(),
                            contentDescription = "ID Ref",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxWidth().height(80.dp).background(Color.LightGray))
                    }
                    Text(
                        text = "ID REF",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }

            // Overlay Text
            Surface(
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .align(Alignment.BottomCenter),
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "Align face within the frame",
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = if (uiState.faceMatched) Color(0xFFF0FDFA) else Color(0xFFFEF2F2)),
            border = BorderStroke(1.dp, if (uiState.faceMatched) Color(0xFFCCFBF1) else Color(0xFFFEE2E2))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (uiState.faceMatched) Color(0xFFE0F2FE) else Color(0xFFFEE2E2),
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        if (uiState.faceMatched) Icons.Default.CheckCircle else Icons.Default.Cancel, 
                        contentDescription = null, 
                        tint = if (uiState.faceMatched) Color(0xFF0EA5E9) else Color(0xFFB91C1C),
                        modifier = Modifier.padding(8.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = if (uiState.faceMatched) "Face Matched" else "Matching Face...", 
                        fontWeight = FontWeight.Bold,
                        color = if (uiState.faceMatched) Color.Black else Color(0xFFB91C1C)
                    )
                    Text(
                        text = if (uiState.faceMatched) "Liveness detection active. Ready." else "Align your face in the oval frame.", 
                        color = Color.Gray, 
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { /* Finish */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (uiState.isVerified) Color.Black else Color.LightGray
            ),
            enabled = uiState.isVerified
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Complete Verification", color = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
fun CameraPreview(
    onFrameCaptured: (Bitmap) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(cameraExecutor, LiveFaceAnalyzer(onFrameCaptured))
                    }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_FRONT_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    Log.e("CameraPreview", "Use case binding failed", e)
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = Modifier.fillMaxSize()
    )
    
    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }
}
