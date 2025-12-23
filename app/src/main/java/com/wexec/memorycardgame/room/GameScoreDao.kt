package com.wexec.memorycardgame.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameScoreDao {
    @Insert
    suspend fun insertScore(score: GameScore)

    @Query("SELECT * FROM game_scores WHERE gameMode = 'single' AND isCompleted = 1 ORDER BY moves ASC, timeInSeconds ASC LIMIT 50")
    fun getTopSingleScores(): Flow<List<GameScore>>

    @Query("SELECT * FROM game_scores WHERE gameMode = 'duo' ORDER BY timestamp DESC LIMIT 50")
    fun getDuoScores(): Flow<List<GameScore>>

    @Query("SELECT * FROM game_scores ORDER BY timestamp DESC LIMIT 50")
    fun getRecentGames(): Flow<List<GameScore>>

    @Delete
    suspend fun deleteScore(score: GameScore)

    @Query("DELETE FROM game_scores")
    suspend fun clearAllScores()
}