package com.wexec.memorycardgame.screen.welcome

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wexec.memorycardgame.screen.welcome.components.AvatarSelection
import com.wexec.memorycardgame.screen.welcome.components.ContinueButton
import com.wexec.memorycardgame.screen.welcome.components.NameInput
import com.wexec.memorycardgame.screen.welcome.components.WelcomeHeader

@Composable
fun WelcomeScreen(
    viewModel: WelcomeViewModel = viewModel(),
    onContinue: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (!uiState.shouldShowWelcome) {
        LaunchedEffect(Unit) {
            onContinue()
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF6B46C1),
                        Color(0xFF553C9A)
                    )
                )
            )
            .imePadding()
    ) {
        val scrollState = rememberScrollState()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            if (isLandscape) {
                LandscapeLayout(uiState, viewModel, onContinue)
            } else {
                PortraitLayout(uiState, viewModel, onContinue)
            }
        }
    }
}

@Composable
private fun PortraitLayout(
    uiState: WelcomeUiState,
    viewModel: WelcomeViewModel,
    onContinue: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = screenHeight)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        WelcomeHeader()

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            AvatarSelection(
                selectedAvatar = uiState.selectedAvatar,
                onAvatarSelected = { viewModel.selectAvatar(it) }
            )

            NameInput(
                userName = uiState.userName,
                onNameChanged = { viewModel.updateUserName(it) }
            )
        }

        ContinueButton(
            enabled = uiState.userName.isNotBlank(),
            onClick = { viewModel.saveUserData(onContinue) }
        )
    }
}

@Composable
private fun LandscapeLayout(
    uiState: WelcomeUiState,
    viewModel: WelcomeViewModel,
    onContinue: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = screenHeight)
            .padding(24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            WelcomeHeader()
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            AvatarSelection(
                selectedAvatar = uiState.selectedAvatar,
                onAvatarSelected = { viewModel.selectAvatar(it) }
            )

            NameInput(
                userName = uiState.userName,
                onNameChanged = { viewModel.updateUserName(it) }
            )

            ContinueButton(
                enabled = uiState.userName.isNotBlank(),
                onClick = { viewModel.saveUserData(onContinue) }
            )
        }
    }
}