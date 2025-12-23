package com.wexec.memorycardgame.screen.profile

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.wexec.memorycardgame.screen.profile.components.ProfileAvatarSelection
import com.wexec.memorycardgame.screen.profile.components.ProfileHeader
import com.wexec.memorycardgame.screen.profile.components.ProfileNameInput
import com.wexec.memorycardgame.screen.profile.components.ProfileSaveButton

@Composable
fun ProfileEditScreen(
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1A2E), Color(0xFF16213E))
                )
            )
            .imePadding() // Klavye desteği
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Üst Bar
                ProfileHeader(onBack = onBack)

                Spacer(modifier = Modifier.height(24.dp))

                // İçerik Alanı
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = if (isLandscape) Arrangement.Center else Arrangement.Top
                ) {
                    if (isLandscape) {
                        LandscapeContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = onBack
                        )
                    } else {
                        PortraitContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            onBack = onBack
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PortraitContent(
    uiState: ProfileUiState, // Paket yolunuza göre düzeltin
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    Spacer(modifier = Modifier.height(32.dp))
    ProfileAvatarSelection(
        selectedAvatar = uiState.selectedAvatar,
        onSelect = { viewModel.selectAvatar(it) }
    )

    Spacer(modifier = Modifier.height(32.dp))
    ProfileNameInput(
        name = uiState.userName,
        onNameChange = { viewModel.updateUserName(it) }
    )

    Spacer(modifier = Modifier.height(48.dp))
    ProfileSaveButton(
        enabled = uiState.userName.isNotBlank(),
        onClick = { viewModel.saveProfile(onBack) }
    )
    Spacer(modifier = Modifier.height(24.dp))
}

@Composable
private fun LandscapeContent(
    uiState: ProfileUiState,
    viewModel: ProfileViewModel,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // Sol: Avatar
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ProfileAvatarSelection(
                selectedAvatar = uiState.selectedAvatar,
                onSelect = { viewModel.selectAvatar(it) }
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            ProfileNameInput(
                name = uiState.userName,
                onNameChange = { viewModel.updateUserName(it) }
            )
            ProfileSaveButton(
                enabled = uiState.userName.isNotBlank(),
                onClick = { viewModel.saveProfile(onBack) }
            )
        }
    }
}