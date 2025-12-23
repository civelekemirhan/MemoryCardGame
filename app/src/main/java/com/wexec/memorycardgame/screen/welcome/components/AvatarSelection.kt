package com.wexec.memorycardgame.screen.welcome.components


import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexec.memorycardgame.common.util.AvatarIcon

@Composable
fun AvatarSelection(
    selectedAvatar: Int,
    onAvatarSelected: (Int) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Avatar Seçin",
            fontSize = 16.sp,
            color = Color.White,
            fontWeight = FontWeight.Medium
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(4) { index ->
                AvatarItem(
                    avatarIndex = index,
                    isSelected = selectedAvatar == index,
                    onClick = { onAvatarSelected(index) }
                )
            }
        }
    }
}

@Composable
private fun AvatarItem(
    avatarIndex: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(if (isSelected) Color.White else Color.White.copy(alpha = 0.3f))
            .border(
                width = if (isSelected) 3.dp else 0.dp,
                color = Color(0xFFFFD700),
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        AvatarIcon(
            index = avatarIndex,
            modifier = Modifier.size(40.dp)
        )
    }
}