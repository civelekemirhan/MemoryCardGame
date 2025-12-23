package com.wexec.memorycardgame.screen.scores.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.wexec.memorycardgame.room.GameScore

@Composable
fun ClearAllDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF2D2D2D),
        title = { Text("Tüm Skorları Sil", color = Color.White) },
        text = { Text("Bütün oyun geçmişini silmek istediğine emin misin?", color = Color.Gray) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
            ) { Text("Evet, Hepsini Sil") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = Color.White) }
        }
    )
}

@Composable
fun DeleteScoreDialog(
    score: GameScore,
    onConfirm: (GameScore) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF2D2D2D),
        title = { Text("Skoru Sil", color = Color.White) },
        text = { Text("Bu oyun kaydını silmek istiyor musun?", color = Color.Gray) },
        confirmButton = {
            Button(
                onClick = { onConfirm(score) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
            ) { Text("Sil") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = Color.White) }
        }
    )
}