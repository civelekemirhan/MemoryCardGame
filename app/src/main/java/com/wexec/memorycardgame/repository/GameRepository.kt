package com.wexec.memorycardgame.repository

import com.wexec.memorycardgame.room.GameScore
import com.wexec.memorycardgame.room.GameScoreDao
import kotlinx.coroutines.flow.Flow

class GameRepository(private val gameScoreDao: GameScoreDao) {

    fun getTopSingleScores(): Flow<List<GameScore>> = gameScoreDao.getTopSingleScores()

    fun getDuoScores(): Flow<List<GameScore>> = gameScoreDao.getDuoScores()

    fun getRecentGames(): Flow<List<GameScore>> = gameScoreDao.getRecentGames()

    suspend fun saveScore(score: GameScore) = gameScoreDao.insertScore(score)

    suspend fun deleteScore(score: GameScore) = gameScoreDao.deleteScore(score)

    suspend fun clearAllScores() = gameScoreDao.clearAllScores()
}