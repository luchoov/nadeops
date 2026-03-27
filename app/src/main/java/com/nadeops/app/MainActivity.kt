package com.nadeops.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nadeops.app.core.LocalAppContainer
import com.nadeops.app.core.appViewModel
import com.nadeops.app.core.navigation.NadeOpsNavHost
import com.nadeops.app.core.navigation.RootLoadingScreen
import com.nadeops.app.core.theme.NadeOpsTheme
import com.nadeops.app.ui.RootViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val application = application as NadeOpsApplication
            CompositionLocalProvider(LocalAppContainer provides application.container) {
                val rootViewModel: RootViewModel = appViewModel { container ->
                    RootViewModel(
                        contentRepository = container.contentRepository,
                        settingsRepository = container.settingsRepository,
                    )
                }
                val uiState by rootViewModel.uiState.collectAsStateWithLifecycle()

                NadeOpsTheme(themePreference = uiState.settings.theme) {
                    when {
                        uiState.isBootstrapping -> RootLoadingScreen()
                        uiState.errorMessage != null -> uiState.errorMessage?.let { message ->
                            RootErrorScreen(
                                message = message,
                                onRetry = rootViewModel::retryBootstrap,
                            )
                        }
                        else -> NadeOpsNavHost()
                    }
                }
            }
        }
    }
}

@Composable
private fun RootErrorScreen(
    message: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "Seed failed",
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = message,
            modifier = Modifier.padding(top = 10.dp, bottom = 18.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
