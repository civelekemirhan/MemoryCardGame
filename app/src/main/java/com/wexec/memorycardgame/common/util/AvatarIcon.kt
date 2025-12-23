package com.wexec.memorycardgame.common.util


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp

@Composable
fun AvatarIcon(index: Int, modifier: Modifier = Modifier) {
    val avatars = listOf("🦊", "🐼", "🦁", "🐨")

    Box(
        modifier = modifier.background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = avatars[index],
            fontSize = 32.sp
        )
    }
}