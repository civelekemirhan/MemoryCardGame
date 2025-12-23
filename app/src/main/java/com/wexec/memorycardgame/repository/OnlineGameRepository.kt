package com.wexec.memorycardgame.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.wexec.memorycardgame.data.GameStatus
import com.wexec.memorycardgame.data.OnlineGame
import com.wexec.memorycardgame.data.OnlineMove
import com.wexec.memorycardgame.data.OnlinePlayer
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.UUID

class OnlineGameRepository {
    private val db = FirebaseDatabase.getInstance().reference

    val myId = UUID.randomUUID().toString().take(8)


    fun findMatch(myName: String, myAvatar: Int, onGameFound: (String) -> Unit) {
        db.child("queue").child(myId).removeValue()

        val myPlayer = OnlinePlayer(myId, myName, myAvatar, 0)
        val queueRef = db.child("queue")

        queueRef.get().addOnSuccessListener { snapshot ->
            var opponentFound = false

            for (child in snapshot.children) {
                val opponentId = child.key

                if (opponentId != null && opponentId != myId) {
                    val opponent = child.getValue(OnlinePlayer::class.java)
                    if (opponent != null) {
                        queueRef.child(opponentId).removeValue()

                        val gameId = db.child("games").push().key ?: return@addOnSuccessListener
                        createGame(gameId, opponent, myPlayer)

                        db.child("user_signals").child(opponentId).setValue(gameId)

                        onGameFound(gameId)
                        opponentFound = true
                        break
                    }
                }
            }

            if (!opponentFound) {
                queueRef.child(myId).setValue(myPlayer)
                waitForInvite(onGameFound)
            }
        }
    }

    private fun createGame(gameId: String, p1: OnlinePlayer, p2: OnlinePlayer) {
        val shuffledIndices = (0..15).toList().shuffled()
        val newGame = OnlineGame(
            gameId = gameId,
            player1 = p1,
            player2 = p2,
            boardIndices = shuffledIndices,
            currentTurnPlayerId = p1.id,
            status = GameStatus.PLAYING
        )
        db.child("games").child(gameId).setValue(newGame)
    }

    private fun waitForInvite(onGameFound: (String) -> Unit) {
        val signalRef = db.child("user_signals").child(myId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val gameId = snapshot.getValue(String::class.java)
                if (gameId != null) {
                    onGameFound(gameId)
                    signalRef.removeEventListener(this)
                    signalRef.removeValue()
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        }
        signalRef.addValueEventListener(listener)
    }

    fun cancelSearch() {
        db.child("queue").child(myId).removeValue()
    }

    fun getGameFlow(gameId: String): Flow<OnlineGame> = callbackFlow {
        val gameRef = db.child("games").child(gameId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val game = snapshot.getValue(OnlineGame::class.java)
                if (game != null) trySend(game)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        gameRef.addValueEventListener(listener)
        awaitClose { gameRef.removeEventListener(listener) }
    }

    fun makeMove(gameId: String, move: OnlineMove, nextTurnId: String) {
        val updates = hashMapOf<String, Any>(
            "lastMove" to move,
            "currentTurnPlayerId" to nextTurnId
        )
        db.child("games").child(gameId).updateChildren(updates)
    }

    fun updateScores(gameId: String, p1Score: Int, p2Score: Int) {
        db.child("games").child(gameId).child("player1").child("score").setValue(p1Score)
        db.child("games").child(gameId).child("player2").child("score").setValue(p2Score)
    }

    fun endGame(gameId: String, winnerId: String) {
        val updates = hashMapOf<String, Any>(
            "status" to GameStatus.FINISHED,
            "winnerId" to winnerId
        )
        db.child("games").child(gameId).updateChildren(updates)
    }
}