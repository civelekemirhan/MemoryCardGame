package com.wexec.memorycardgame.screen.scores.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wexec.memorycardgame.room.GameScore
import com.wexec.memorycardgame.screen.scores.ScoresUiState

@Composable
fun ScoresList(
    uiState: ScoresUiState,
    onDeleteScore: (GameScore) -> Unit,
    modifier: Modifier = Modifier
) {
    val scores = when (uiState.selectedTab) {
        0 -> uiState.singleScores
        1 -> uiState.duoScores
        else -> uiState.recentGames
    }

    if (scores.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Henüz oyun kaydı yok.", color = Color.White.copy(alpha = 0.5f))
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            itemsIndexed(scores) { index, score ->
                ScoreCard(
                    score = score,
                    rank = if (uiState.selectedTab == 0) index + 1 else -1,
                    onDelete = { onDeleteScore(score) }
                )
            }
        }
    }
}