package com.wexec.memorycardgame.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.wexec.memorycardgame.room.GameScore
import com.wexec.memorycardgame.room.GameScoreDao

@Database(entities = [GameScore::class], version = 2, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameScoreDao(): GameScoreDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getDatabase(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "memory_game_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}