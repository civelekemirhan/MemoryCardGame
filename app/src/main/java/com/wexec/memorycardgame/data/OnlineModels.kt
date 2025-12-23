package com.wexec.memorycardgame.data

import com.google.firebase.database.IgnoreExtraProperties


// Oyuncu verisi (Firebase'e gidecek)
@IgnoreExtraProperties
data class OnlinePlayer(
    val id: String = "",
    val name: String = "",
    val avatar: Int = 0,
    val score: Int = 0
)

@IgnoreExtraProperties
data class OnlineGame(
    val gameId: String = "",
    val player1: OnlinePlayer? = null,
    val player2: OnlinePlayer? = null,
    val boardIndices: List<Int> = emptyList(),
    val currentTurnPlayerId: String = "",
    val status: GameStatus = GameStatus.WAITING,
    val lastMove: OnlineMove? = null,
    val winnerId: String? = null
)

@IgnoreExtraProperties
data class OnlineMove(
    val playerId: String = "",
    val cardIndex: Int = -1,
    val isMatch: Boolean = false
)

enum class GameStatus {
    WAITING, // İkinci oyuncu bekleniyor
    PLAYING, // Oyun oynanıyor
    FINISHED // Oyun bitti
}