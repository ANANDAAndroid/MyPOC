package com.example.mypoc.ssl_pinning

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mypoc.ui.theme.MyPOCTheme

@Composable
fun SSLPinningScreen(
    viewModel: SSLPinningViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SSLPinningContent(
        uiState = uiState,
        onUrlChange = viewModel::onUrlChange,
        onTestClick = viewModel::testConnection,
    )
}

@Composable
fun SSLPinningContent(
    uiState: SSLPinningUiState,
    onUrlChange: (String) -> Unit,
    onTestClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        OutlinedTextField(
            value = uiState.url,
            onValueChange = onUrlChange,
            label = { Text("URL to test") },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onTestClick,
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                )
            } else {
                Text("Test SSL Pinning")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        uiState.result?.let { result ->
            Text(
                text = result,
                color = if (uiState.isError) Color.Red else Color.Green,
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SSLPinningContentPreview() {
    MyPOCTheme {
        SSLPinningContent(
            uiState = SSLPinningUiState(
                result = "Connection Successful!",
                isError = false,
            ),
            onUrlChange = {},
        ) {}
    }
}
