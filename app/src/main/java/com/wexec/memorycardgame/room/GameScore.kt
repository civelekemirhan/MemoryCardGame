package com.wexec.memorycardgame.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_scores")
data class GameScore(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val playerName: String,
    val playerAvatar: Int,
    val player2Name: String? = null,
    val player2Avatar: Int? = null,
    val scorePlayer1: Int = 0,
    val scorePlayer2: Int = 0,
    val winnerName: String? = null,
    val moves: Int,
    val timeInSeconds: Int,
    val isCompleted: Boolean,
    val gameMode: String,
    val timestamp: Long = System.currentTimeMillis()
)