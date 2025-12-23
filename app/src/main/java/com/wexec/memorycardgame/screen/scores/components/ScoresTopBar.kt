package com.wexec.memorycardgame.screen.scores.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ScoresTopBar(
    onBack: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
        ) {
            Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
        }

        IconButton(
            onClick = onClear,
            modifier = Modifier
                .size(48.dp)
                .background(Color(0xFFFF5252).copy(alpha = 0.2f), RoundedCornerShape(12.dp))
        ) {
            Icon(Icons.Default.DeleteSweep, "Clear All", tint = Color(0xFFFF5252))
        }
    }
}