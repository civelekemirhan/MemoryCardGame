package com.wexec.memorycardgame.screen.scores

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.memorycardgame.room.GameScore
import com.wexec.memorycardgame.screen.scores.components.*

@Composable
fun ScoresScreen(
    viewModel: ScoresViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var showClearAllDialog by remember { mutableStateOf(false) }
    var scoreToDelete by remember { mutableStateOf<GameScore?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1A2E), Color(0xFF16213E))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            if (isLandscape) {
                LandscapeScoresLayout(
                    uiState = uiState,
                    onBack = onBack,
                    onClearAll = { showClearAllDialog = true },
                    onTabSelected = { viewModel.selectTab(it) },
                    onDeleteScore = { scoreToDelete = it }
                )
            } else {
                PortraitScoresLayout(
                    uiState = uiState,
                    onBack = onBack,
                    onClearAll = { showClearAllDialog = true },
                    onTabSelected = { viewModel.selectTab(it) },
                    onDeleteScore = { scoreToDelete = it }
                )
            }
        }

        if (showClearAllDialog) {
            ClearAllDialog(
                onConfirm = {
                    viewModel.clearAllScores()
                    showClearAllDialog = false
                },
                onDismiss = { showClearAllDialog = false }
            )
        }

        scoreToDelete?.let { score ->
            DeleteScoreDialog(
                score = score,
                onConfirm = {
                    viewModel.deleteScore(it)
                    scoreToDelete = null
                },
                onDismiss = { scoreToDelete = null }
            )
        }
    }
}

@Composable
private fun PortraitScoresLayout(
    uiState: ScoresUiState,
    onBack: () -> Unit,
    onClearAll: () -> Unit,
    onTabSelected: (Int) -> Unit,
    onDeleteScore: (GameScore) -> Unit
) {
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)) {
        ScoresTopBar(onBack = onBack, onClear = onClearAll)

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "🏆 Skorlar",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        ScoresTabRow(selectedTab = uiState.selectedTab, onTabSelected = onTabSelected)

        Spacer(modifier = Modifier.height(16.dp))

        ScoresList(uiState = uiState, onDeleteScore = onDeleteScore)
    }
}

@Composable
private fun LandscapeScoresLayout(
    uiState: ScoresUiState,
    onBack: () -> Unit,
    onClearAll: () -> Unit,
    onTabSelected: (Int) -> Unit,
    onDeleteScore: (GameScore) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Column(
            modifier = Modifier
                .width(280.dp)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.Top
        ) {
            ScoresTopBar(onBack = onBack, onClear = onClearAll)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "🏆 Skorlar",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(24.dp))
            ScoresTabRow(selectedTab = uiState.selectedTab, onTabSelected = onTabSelected)
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
        ) {
            ScoresList(
                uiState = uiState,
                onDeleteScore = onDeleteScore,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}