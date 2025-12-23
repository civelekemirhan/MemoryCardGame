package com.wexec.memorycardgame.screen.menu.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MenuButtonsColumn(
    isLandscape: Boolean = false,
    onSinglePlayer: () -> Unit,
    onDuoPlayer: () -> Unit,
    onScores: () -> Unit,
    onOnlinePlayer: () -> Unit
) {
    val buttonHeight = if (isLandscape) 60.dp else 85.dp
    val verticalSpacing = if (isLandscape) 8.dp else 16.dp

    val iconBoxSize = if (isLandscape) 40.dp else 48.dp
    val iconSize = if (isLandscape) 20.dp else 24.dp

    Column(
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        MenuButton(
            icon = Icons.Default.Person,
            title = "Tek Oyuncu",
            subtitle = "2 dakika challenge",
            color = Color(0xFF6B46C1),
            onClick = onSinglePlayer,
            height = buttonHeight,
            iconBoxSize = iconBoxSize,
            iconSize = iconSize
        )
        MenuButton(
            icon = Icons.Default.People,
            title = "İki Oyuncu",
            subtitle = "Arkadaşınla oyna",
            color = Color(0xFFE91E63),
            onClick = onDuoPlayer,
            height = buttonHeight,
            iconBoxSize = iconBoxSize,
            iconSize = iconSize
        )
        MenuButton(
            icon = Icons.Default.EmojiEvents,
            title = "Skorlar",
            subtitle = "En iyi skorlar",
            color = Color(0xFFFFB300),
            onClick = onScores,
            height = buttonHeight,
            iconBoxSize = iconBoxSize,
            iconSize = iconSize
        )
        MenuButton(
            icon = Icons.Default.Public,
            title = "Online Oyna",
            subtitle = "Rastgele Rakip",
            color = Color(0xFF2196F3),
            onClick = onOnlinePlayer,
            height = buttonHeight,
            iconBoxSize = iconBoxSize,
            iconSize = iconSize
        )
    }
}

@Composable
fun MenuButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 85.dp,
    iconBoxSize: Dp = 48.dp,
    iconSize: Dp = 24.dp
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.15f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(iconBoxSize)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(iconSize)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (height > 50.dp) {
                    Text(
                        text = subtitle,
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.3f)
            )
        }
    }
}