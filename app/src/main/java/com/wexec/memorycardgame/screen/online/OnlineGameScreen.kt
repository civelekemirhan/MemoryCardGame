package com.wexec.memorycardgame.screen.online

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.wexec.memorycardgame.common.util.AvatarIcon
import com.wexec.memorycardgame.data.GameStatus
import com.wexec.memorycardgame.data.OnlineGame
import com.wexec.memorycardgame.data.OnlinePlayer
import com.wexec.memorycardgame.screen.game.CardData
import com.wexec.memorycardgame.screen.game.MemoryCard

@Composable
fun OnlineGameScreen(
    viewModel: OnlineGameViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    BackHandler {
        if (uiState.isSearching) {
            viewModel.cancelSearch()
        }
        onBack()
    }
    LaunchedEffect(Unit) {
        if (!uiState.isSearching && uiState.game == null) {
            viewModel.startMatchmaking()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(colors = listOf(Color(0xFF0F2027), Color(0xFF2C5364))))
    ) {
        Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
            if (uiState.isSearching) {
                LobbyView(onCancel = {
                    viewModel.cancelSearch()
                    onBack()
                })
            } else if (uiState.game != null) {
                val game = uiState.game!!
                val myId = uiState.myId
                val statusText = if (game.currentTurnPlayerId == myId) "Sıra Sende!" else "Rakip Düşünüyor..."

                if (isLandscape) {
                    LandscapeOnlineGameLayout(
                        game = game,
                        cards = uiState.cards,
                        myId = myId,
                        statusText = statusText,
                        onCardClick = { viewModel.onCardClick(it) }
                    )
                } else {
                    PortraitOnlineGameLayout(
                        game = game,
                        cards = uiState.cards,
                        myId = myId,
                        statusText = statusText,
                        onCardClick = { viewModel.onCardClick(it) }
                    )
                }

                if (game.status == GameStatus.FINISHED) {
                    OnlineGameResultDialog(
                        game = game,
                        myId = myId,
                        onExit = onBack
                    )
                }
            }
        }
    }
}

@Composable
fun PortraitOnlineGameLayout(
    game: OnlineGame,
    cards: List<CardData>,
    myId: String,
    statusText: String,
    onCardClick: (CardData) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnlineScoreBoard(
            p1 = game.player1,
            p2 = game.player2,
            currentTurnId = game.currentTurnPlayerId,
            myId = myId
        )

        Spacer(modifier = Modifier.height(24.dp))

        BoxWithConstraints(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            GameGrid(
                cards = cards,
                maxWidth = maxWidth,
                maxHeight = maxHeight,
                onCardClick = onCardClick
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = statusText,
            color = if (game.currentTurnPlayerId == myId) Color(0xFF69F0AE) else Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}


@Composable
fun LandscapeOnlineGameLayout(
    game: OnlineGame,
    cards: List<CardData>,
    myId: String,
    statusText: String,
    onCardClick: (CardData) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(180.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            val p1 = if(game.player1?.id == myId) game.player1 else game.player2
            val p2 = if(game.player1?.id == myId) game.player2 else game.player1

            PlayerChip(p1, game.currentTurnPlayerId == p1?.id, true)

            Spacer(modifier = Modifier.height(16.dp))
            Text("VS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))

            PlayerChip(p2, game.currentTurnPlayerId == p2?.id, false)

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = statusText,
                color = if (game.currentTurnPlayerId == myId) Color(0xFF69F0AE) else Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
        }

        BoxWithConstraints(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            GameGrid(
                cards = cards,
                maxWidth = maxWidth,
                maxHeight = maxHeight,
                onCardClick = onCardClick
            )
        }
    }
}

@Composable
fun GameGrid(
    cards: List<CardData>,
    maxWidth: Dp,
    maxHeight: Dp,
    onCardClick: (CardData) -> Unit
) {
    val columnCount = 4
    val spacing = 8.dp
    val finalCardSize = min(maxWidth / 4.5f, maxHeight / 4.5f)

    LazyVerticalGrid(
        columns = GridCells.Fixed(columnCount),
        modifier = Modifier.width(finalCardSize * 4 + spacing * 3),
        verticalArrangement = Arrangement.spacedBy(spacing),
        horizontalArrangement = Arrangement.spacedBy(spacing)
    ) {
        items(cards) { card ->
            MemoryCard(
                emoji = card.emoji,
                isFlipped = card.isFlipped,
                isMatched = card.isMatched,
                onClick = { onCardClick(card) },
                cardSize = finalCardSize
            )
        }
    }
}


@Composable
fun OnlineGameResultDialog(
    game: OnlineGame,
    myId: String,
    onExit: () -> Unit
) {
    val isWin = game.winnerId == myId
    val isDraw = game.winnerId == "DRAW"

    val title = when {
        isWin -> "KAZANDIN! 🎉"
        isDraw -> "BERABERE 🤝"
        else -> "KAYBETTİN 😔"
    }

    val mainColor = when {
        isWin -> Color(0xFFFFD700)
        isDraw -> Color(0xFF2196F3)
        else -> Color(0xFFEF5350)
    }

    val isImP1 = myId == game.player1?.id
    val me = if(isImP1) game.player1 else game.player2
    val opponent = if(isImP1) game.player2 else game.player1

    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = mainColor
                )

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .border(3.dp, if(isWin || isDraw) mainColor else Color.Gray, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            AvatarIcon(index = me?.avatar ?: 0, modifier = Modifier.size(50.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Sen", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("${me?.score}", color = mainColor, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }

                    Text("VS", color = Color.Gray, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .border(3.dp, if(!isWin && !isDraw) Color(0xFFEF5350) else Color.Gray, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            AvatarIcon(index = opponent?.avatar ?: 0, modifier = Modifier.size(50.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(opponent?.name ?: "Rakip", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("${opponent?.score}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = onExit,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = mainColor),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Menüye Dön", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun LobbyView(onCancel: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Color.White)
        Spacer(modifier = Modifier.height(24.dp))
        Text("Rakip Aranıyor...", color = Color.White, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onCancel,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
        ) {
            Text("İptal")
        }
    }
}

@Composable
fun OnlineScoreBoard(
    p1: OnlinePlayer?,
    p2: OnlinePlayer?,
    currentTurnId: String,
    myId: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        PlayerChip(p1, currentTurnId == p1?.id, p1?.id == myId)

        Text("VS", color = Color.White, fontWeight = FontWeight.Bold)

        PlayerChip(p2, currentTurnId == p2?.id, p2?.id == myId)
    }
}

@Composable
fun PlayerChip(player: OnlinePlayer?, isTurn: Boolean, isMe: Boolean) {
    if (player == null) return

    val borderColor = if (isTurn) Color(0xFFFFD700) else Color.Transparent
    val backgroundColor = if (isTurn) Color(0xFFFFD700).copy(0.2f) else Color.White.copy(0.1f)

    Card(
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        modifier = Modifier.border(width = 2.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarIcon(index = player.avatar, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    if(isMe) "${player.name} (Sen)" else player.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    "Skor: ${player.score}",
                    color = Color.White,
                    fontSize = 12.sp
                )
            }
        }
    }
}