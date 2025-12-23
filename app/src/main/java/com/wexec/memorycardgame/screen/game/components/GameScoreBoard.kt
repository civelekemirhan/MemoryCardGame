package com.wexec.memorycardgame.screen.game.components


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.memorycardgame.common.util.AvatarIcon
import com.wexec.memorycardgame.screen.game.GameUiState

@Composable
fun DuoScoreBoard(
    uiState: GameUiState,
    isVertical: Boolean
) {
    val p1Active = uiState.currentPlayerTurn == 1
    val p2Active = uiState.currentPlayerTurn == 2

    val content = @Composable {
        PlayerScoreCard(
            name = uiState.playerName,
            avatar = uiState.playerAvatar,
            score = uiState.scorePlayer1,
            isActive = p1Active,
            color = Color(0xFF6B46C1)
        )

        Box(
            modifier = Modifier
                .size(32.dp)
                .background(Color.White.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("VS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        PlayerScoreCard(
            name = uiState.player2Name ?: "Misafir",
            avatar = uiState.player2Avatar ?: 0,
            score = uiState.scorePlayer2,
            isActive = p2Active,
            color = Color(0xFFE91E63)
        )
    }

    if (isVertical) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) { content() }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) { content() }
    }
}

@Composable
private fun PlayerScoreCard(
    name: String,
    avatar: Int,
    score: Int,
    isActive: Boolean,
    color: Color
) {
    val borderColor = if (isActive) Color(0xFFFFD700) else Color.Transparent
    val alpha = if (isActive) 1f else 0.6f

    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.2f)),
        modifier = Modifier
            .border(2.dp, borderColor, RoundedCornerShape(12.dp))
            .widthIn(min = 80.dp),
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 80.dp)
                .padding(vertical = 8.dp)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box {
                if (avatar >= 0) {
                    AvatarIcon(index = avatar, modifier = Modifier.size(32.dp))
                } else {
                    Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(32.dp))
                }

                if (isActive) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(10.dp)
                            .background(Color(0xFFFFD700), CircleShape)
                            .border(1.dp, Color.Black, CircleShape)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(text = "$score", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}