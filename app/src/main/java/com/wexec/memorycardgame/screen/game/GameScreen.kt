package com.wexec.memorycardgame.screen.game

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.wexec.memorycardgame.screen.game.components.GameControls
import com.wexec.memorycardgame.screen.game.components.GameEndDialog

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    onGameEnd: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isGameCompleted, uiState.isGameFailed) {
        if (uiState.isGameCompleted || uiState.isGameFailed) {
            showDialog = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F2027),
                        Color(0xFF203A43),
                        Color(0xFF2C5364)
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
                LandscapeGameLayout(
                    uiState = uiState,
                    onBack = onBack,
                    onCardClick = { viewModel.onCardClick(it) }
                )
            } else {
                PortraitGameLayout(
                    uiState = uiState,
                    onBack = onBack,
                    onCardClick = { viewModel.onCardClick(it) }
                )
            }
        }

        if (showDialog) {
            GameEndDialog(
                isCompleted = uiState.isGameCompleted,
                moves = uiState.moves,
                timeInSeconds = uiState.timeInSeconds,
                uiState = uiState,
                onPlayAgain = {
                    showDialog = false
                    viewModel.resetGame()
                },
                onViewScores = {
                    showDialog = false
                    onGameEnd()
                },
                onDismiss = {
                    showDialog = false
                    onBack()
                }
            )
        }
    }
}

@Composable
private fun PortraitGameLayout(
    uiState: GameUiState,
    onBack: () -> Unit,
    onCardClick: (CardData) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        GameControls(
            isLandscape = false,
            moves = uiState.moves,
            timeInSeconds = uiState.timeInSeconds,
            gameMode = uiState.gameMode,
            uiState = uiState,
            onBack = onBack
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.cards) { card ->
                MemoryCard(
                    emoji = card.emoji,
                    isFlipped = card.isFlipped,
                    isMatched = card.isMatched,
                    onClick = { onCardClick(card) },
                    cardSize = 85.dp,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                )
            }
        }
    }
}

@Composable
private fun LandscapeGameLayout(
    uiState: GameUiState,
    onBack: () -> Unit,
    onCardClick: (CardData) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(120.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            GameControls(
                isLandscape = true,
                moves = uiState.moves,
                timeInSeconds = uiState.timeInSeconds,
                gameMode = uiState.gameMode,
                uiState = uiState,
                onBack = onBack
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            val columnCount = 4
            val cardCount = uiState.cards.size
            val rowCount = (cardCount + columnCount - 1) / columnCount
            val spacing = 8.dp
            val availableHeight = maxHeight
            val availableWidth = maxWidth

            val heightBasedSize = (availableHeight - (spacing * (rowCount - 1))) / rowCount
            val widthBasedSize = (availableWidth - (spacing * (columnCount - 1))) / columnCount
            val finalCardSize = min(heightBasedSize, widthBasedSize)

            LazyVerticalGrid(
                columns = GridCells.Fixed(columnCount),
                modifier = Modifier.width(finalCardSize * columnCount + spacing * (columnCount - 1)),
                contentPadding = PaddingValues(0.dp),
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                items(uiState.cards) { card ->
                    MemoryCard(
                        emoji = card.emoji,
                        isFlipped = card.isFlipped,
                        isMatched = card.isMatched,
                        onClick = { onCardClick(card) },
                        cardSize = finalCardSize
                    )
                }
            }
        }
    }
}