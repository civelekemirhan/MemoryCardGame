package com.wexec.memorycardgame.screen.menu

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.wexec.memorycardgame.screen.menu.components.MenuButtonsColumn
import com.wexec.memorycardgame.screen.menu.components.UserHeader

@Composable
fun MenuScreen(
    viewModel: MenuViewModel,
    onSinglePlayer: () -> Unit,
    onDuoPlayer: () -> Unit,
    onScores: () -> Unit,
    onEditProfile: () -> Unit,
    onOnlinePlayer: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A1A2E),
                        Color(0xFF16213E)
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            if (isLandscape) {
                LandscapeLayout(
                    uiState = uiState,
                    onToggleSound = { viewModel.toggleSound() },
                    onSinglePlayer = onSinglePlayer,
                    onDuoPlayer = onDuoPlayer,
                    onScores = onScores,
                    onEditProfile = onEditProfile,
                    onOnlinePlayer = onOnlinePlayer
                )
            } else {
                PortraitLayout(
                    uiState = uiState,
                    onToggleSound = { viewModel.toggleSound() },
                    onSinglePlayer = onSinglePlayer,
                    onDuoPlayer = onDuoPlayer,
                    onScores = onScores,
                    onEditProfile = onEditProfile,
                    onOnlinePlayer = onOnlinePlayer
                )
            }
        }
    }
}

@Composable
private fun PortraitLayout(
    uiState: MenuUiState,
    onToggleSound: () -> Unit,
    onSinglePlayer: () -> Unit,
    onDuoPlayer: () -> Unit,
    onScores: () -> Unit,
    onEditProfile: () -> Unit,
    onOnlinePlayer: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        UserHeader(
            userName = uiState.userName,
            userAvatar = uiState.userAvatar,
            soundEnabled = uiState.soundEnabled,
            onToggleSound = onToggleSound,
            onEditProfile = onEditProfile
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MenuButtonsColumn(
                isLandscape = false, // <-- Portrait mod
                onSinglePlayer = onSinglePlayer,
                onDuoPlayer = onDuoPlayer,
                onScores = onScores,
                onOnlinePlayer = onOnlinePlayer
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun LandscapeLayout(
    uiState: MenuUiState,
    onToggleSound: () -> Unit,
    onSinglePlayer: () -> Unit,
    onDuoPlayer: () -> Unit,
    onScores: () -> Unit,
    onEditProfile: () -> Unit,
    onOnlinePlayer: () -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Column(
            modifier = Modifier
                .weight(0.4f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            UserHeader(
                userName = uiState.userName,
                userAvatar = uiState.userAvatar,
                soundEnabled = uiState.soundEnabled,
                onToggleSound = onToggleSound,
                onEditProfile = onEditProfile
            )
        }

        Column(
            modifier = Modifier
                .weight(0.6f)
                .fillMaxHeight()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MenuButtonsColumn(
                isLandscape = true,
                onSinglePlayer = onSinglePlayer,
                onDuoPlayer = onDuoPlayer,
                onScores = onScores,
                onOnlinePlayer = onOnlinePlayer
            )
        }
    }
}