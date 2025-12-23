package com.wexec.memorycardgame.screen.game.components


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.memorycardgame.screen.game.GameUiState


@Composable
fun GameControls(
    isLandscape: Boolean,
    moves: Int,
    timeInSeconds: Int,
    gameMode: String,
    uiState: GameUiState,
    onBack: () -> Unit
) {
    val backButton = @Composable {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(if (isLandscape) 40.dp else 48.dp)
                .background(
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
    }

    if (gameMode == "duo") {
        if (isLandscape) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                backButton()
                DuoScoreBoard(uiState, isVertical = true)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    backButton()
                }
                DuoScoreBoard(uiState, isVertical = false)
            }
        }
    } else {
        if (isLandscape) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceEvenly,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                backButton()
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GameStat(Icons.Default.Sync, moves.toString(), "Hamle", isSmall = true)
                    val minutes = timeInSeconds / 60
                    val seconds = timeInSeconds % 60
                    val timeColor = if (timeInSeconds >= 100) Color(0xFFFF5252) else Color.White
                    GameStat(Icons.Default.Timer, String.format("%d:%02d", minutes, seconds), "Süre", timeColor, isSmall = true)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                backButton()
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    GameStat(Icons.Default.Sync, moves.toString(), "Hamle", isSmall = false)
                    val minutes = timeInSeconds / 60
                    val seconds = timeInSeconds % 60
                    val timeColor = if (timeInSeconds >= 100) Color(0xFFFF5252) else Color.White
                    GameStat(Icons.Default.Timer, String.format("%d:%02d", minutes, seconds), "Süre", timeColor, isSmall = false)
                }
            }
        }
    }
}

@Composable
fun GameStat(
    icon: ImageVector,
    value: String,
    label: String,
    valueColor: Color = Color.White,
    isSmall: Boolean
) {
    val padding = if(isSmall) 8.dp else 12.dp
    val iconSize = if(isSmall) 16.dp else 20.dp
    val valueSize = if(isSmall) 14.sp else 16.sp
    val labelSize = if(isSmall) 8.sp else 10.sp

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = padding, vertical = padding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(iconSize))
            Column {
                Text(value, fontSize = valueSize, fontWeight = FontWeight.Bold, color = valueColor)
                Text(label, fontSize = labelSize, color = Color.White.copy(alpha = 0.7f))
            }
        }
    }
}