package com.wexec.memorycardgame.screen.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun MemoryCard(
    emoji: String,
    isFlipped: Boolean,
    isMatched: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardSize: Dp = 80.dp
) {
    var targetRotation by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isFlipped) {
        targetRotation = if (isFlipped) 180f else 0f
    }

    val rotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "card_flip"
    )

    val density = LocalDensity.current
    val fontSize = with(density) { (cardSize.toPx() * 0.5f).toSp() }
    val cornerRadius = cardSize * 0.15f

    Card(
        modifier = modifier
            .size(cardSize)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density.density
            }
            .clickable(enabled = !isFlipped && !isMatched) { onClick() },
        shape = RoundedCornerShape(cornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isMatched) {
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF4CAF50), Color(0xFF45A049))
                        )
                    } else if (rotation > 90f) {
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFFFFF), Color(0xFFF0F0F0))
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF6B46C1), Color(0xFF553C9A))
                        )
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (rotation > 90f) {
                Text(
                    text = emoji,
                    fontSize = fontSize,
                    modifier = Modifier.graphicsLayer { rotationY = 180f }
                )
            } else {
                Text(
                    text = "❓",
                    fontSize = fontSize,
                    color = Color.White
                )
            }
        }
    }
}