package com.wexec.memorycardgame.screen.game.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.wexec.memorycardgame.screen.game.GameUiState

@Composable
fun GameEndDialog(
    isCompleted: Boolean,
    moves: Int,
    timeInSeconds: Int,
    uiState: GameUiState,
    onPlayAgain: () -> Unit,
    onViewScores: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDuo = uiState.gameMode == "duo"

    val title: String
    val subTitle: String
    val icon: ImageVector
    val mainColor: Color

    if (isDuo) {
        mainColor = Color(0xFFFFB300)
        icon = Icons.Default.EmojiEvents
        title = if (uiState.scorePlayer1 > uiState.scorePlayer2) {
            "${uiState.playerName} Kazandı!"
        } else if (uiState.scorePlayer2 > uiState.scorePlayer1) {
            "${uiState.player2Name ?: "Oyuncu 2"} Kazandı!"
        } else {
            "Berabere!"
        }
        subTitle = "${uiState.scorePlayer1} - ${uiState.scorePlayer2}"
    } else {
        title = if (isCompleted) "Tebrikler!" else "Süre Doldu"
        subTitle = if (isCompleted) "Bölümü başarıyla tamamladın." else "Maalesef zaman yetmedi."
        icon = if (isCompleted) Icons.Default.EmojiEvents else Icons.Default.Warning
        mainColor = if (isCompleted) Color(0xFFFFB300) else Color(0xFFEF5350)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(mainColor.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = mainColor, modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))

                Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(8.dp))
                Text(subTitle, fontSize = 18.sp, color = Color.White.copy(alpha = 0.9f), fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                Spacer(modifier = Modifier.height(24.dp))

                if (!isDuo) {
                    val minutes = timeInSeconds / 60
                    val seconds = timeInSeconds % 60
                    val formattedTime = String.format("%d:%02d", minutes, seconds)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        GameEndStatItem("Hamle", moves.toString(), Icons.Default.Sync)
                        Box(modifier = Modifier.width(1.dp).height(40.dp).background(Color.White.copy(alpha = 0.1f)))
                        GameEndStatItem("Süre", formattedTime, Icons.Default.Timer)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                Button(onClick = onPlayAgain, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = mainColor), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tekrar Oyna", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(onClick = onViewScores, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White), border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)), shape = RoundedCornerShape(12.dp)) {
                    Text("Menüye Dön", fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
private fun GameEndStatItem(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text(label, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
    }
}