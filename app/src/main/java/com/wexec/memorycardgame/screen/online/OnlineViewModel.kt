package com.wexec.memorycardgame.screen.online

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wexec.memorycardgame.common.datastore.UserPreferences
import com.wexec.memorycardgame.common.util.SoundManager
import com.wexec.memorycardgame.data.GameStatus
import com.wexec.memorycardgame.data.OnlineGame
import com.wexec.memorycardgame.data.OnlineMove
import com.wexec.memorycardgame.repository.OnlineGameRepository
import com.wexec.memorycardgame.repository.GameRepository
import com.wexec.memorycardgame.room.GameScore
import com.wexec.memorycardgame.screen.game.CardData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class OnlineUiState(
    val isLoading: Boolean = false,
    val isSearching: Boolean = false,
    val game: OnlineGame? = null,
    val cards: List<CardData> = emptyList(),
    val myId: String = "",
    val error: String? = null,
    val isScoreSaved: Boolean = false
)

class OnlineGameViewModel(
    private val onlineRepository: OnlineGameRepository,
    private val localRepository: GameRepository,
    private val userPreferences: UserPreferences,
    context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnlineUiState(myId = onlineRepository.myId))
    val uiState: StateFlow<OnlineUiState> = _uiState.asStateFlow()

    private val soundManager = SoundManager(context)
    private var flippedCards = mutableListOf<CardData>()
    private var isProcessingLocal = false
    private val emojis = listOf("🎮", "🎯", "🎨", "🎭", "🎪", "🎸", "🎹", "🎺")

    init {
        viewModelScope.launch {
            userPreferences.soundEnabled.collect { soundManager.setSoundEnabled(it) }
        }
    }

    fun startMatchmaking() {
        _uiState.value = _uiState.value.copy(isSearching = true, error = null, isScoreSaved = false)
        viewModelScope.launch {
            val name = userPreferences.userName.first() ?: "Player"
            val avatar = userPreferences.userAvatar.first()
            onlineRepository.findMatch(name, avatar) { gameId ->
                _uiState.value = _uiState.value.copy(isSearching = false, isLoading = true)
                observeGame(gameId)
            }
        }
    }

    fun cancelSearch() {
        onlineRepository.cancelSearch()
        _uiState.value = _uiState.value.copy(isSearching = false)
    }

    private fun observeGame(gameId: String) {
        viewModelScope.launch {
            onlineRepository.getGameFlow(gameId).collect { game ->
                if (_uiState.value.cards.isEmpty() && game.boardIndices.isNotEmpty()) {
                    initializeCards(game.boardIndices)
                }

                val oldGame = _uiState.value.game
                if (oldGame != null && game.lastMove != null && game.lastMove != oldGame.lastMove) {
                    processRemoteMove(game)
                }

                if (game.status == GameStatus.FINISHED && !_uiState.value.isScoreSaved) {
                    saveLocalScore(game)
                    _uiState.value = _uiState.value.copy(isScoreSaved = true)
                }

                _uiState.value = _uiState.value.copy(game = game, isLoading = false)
            }
        }
    }

    private fun saveLocalScore(game: OnlineGame) {
        viewModelScope.launch {
            val myId = onlineRepository.myId
            val isImPlayer1 = myId == game.player1?.id

            val me = if (isImPlayer1) game.player1 else game.player2
            val opponent = if (isImPlayer1) game.player2 else game.player1

            val myScore = me?.score ?: 0
            val opponentScore = opponent?.score ?: 0

            val winnerName = when(game.winnerId) {
                myId -> me?.name
                "DRAW" -> "Berabere"
                else -> opponent?.name
            }

            val gameScore = GameScore(
                playerName = me?.name ?: "Ben",
                playerAvatar = me?.avatar ?: 0,
                player2Name = opponent?.name ?: "Rakip",
                player2Avatar = opponent?.avatar ?: 0,
                scorePlayer1 = myScore,
                scorePlayer2 = opponentScore,
                winnerName = winnerName,
                moves = 0,
                timeInSeconds = 0,
                isCompleted = true,
                gameMode = "duo"
            )

            localRepository.saveScore(gameScore)
        }
    }

    private fun initializeCards(indices: List<Int>) {
        val baseEmojis = emojis + emojis
        val sortedCards = indices.mapIndexed { index, emojiIndex ->
            CardData(id = index, emoji = baseEmojis[emojiIndex])
        }
        _uiState.value = _uiState.value.copy(cards = sortedCards)
    }

    fun onCardClick(card: CardData) {
        val game = _uiState.value.game ?: return
        if (game.status != GameStatus.PLAYING || game.currentTurnPlayerId != onlineRepository.myId || card.isFlipped || card.isMatched || isProcessingLocal) return

        flipCardLocal(card.id)
        soundManager.playSound(SoundManager.SOUND_FLIP)
        flippedCards.add(card)

        val isSecondCard = flippedCards.size == 2
        val nextTurn = if (isSecondCard) onlineRepository.myId else onlineRepository.myId

        onlineRepository.makeMove(
            game.gameId,
            OnlineMove(onlineRepository.myId, card.id, false),
            nextTurn
        )

        if (isSecondCard) {
            isProcessingLocal = true
            checkMatch(game)
        }
    }

    private fun processRemoteMove(game: OnlineGame) {
        val move = game.lastMove ?: return
        if (move.playerId != onlineRepository.myId) {
            when {
                move.cardIndex >= 0 -> {
                    flipCardLocal(move.cardIndex)
                    soundManager.playSound(SoundManager.SOUND_FLIP)
                    val card = _uiState.value.cards.find { it.id == move.cardIndex }
                    if (card != null) flippedCards.add(card)
                }
                move.cardIndex == -1 -> {
                    soundManager.playSound(SoundManager.SOUND_MATCH)
                    val updatedCards = _uiState.value.cards.map {
                        if (it.isFlipped && !it.isMatched) it.copy(isMatched = true) else it
                    }
                    _uiState.value = _uiState.value.copy(cards = updatedCards)
                    flippedCards.clear()
                }
                move.cardIndex == -2 -> {
                    viewModelScope.launch {
                        delay(500)
                        val updatedCards = _uiState.value.cards.map {
                            if (it.isFlipped && !it.isMatched) it.copy(isFlipped = false) else it
                        }
                        _uiState.value = _uiState.value.copy(cards = updatedCards)
                        flippedCards.clear()
                    }
                }
            }
        }
    }

    private fun flipCardLocal(cardId: Int) {
        val updatedCards = _uiState.value.cards.map {
            if (it.id == cardId) it.copy(isFlipped = true) else it
        }
        _uiState.value = _uiState.value.copy(cards = updatedCards)
    }

    private fun checkMatch(game: OnlineGame) {
        viewModelScope.launch {
            delay(1000)
            val card1 = flippedCards[0]
            val card2 = flippedCards[1]
            val isMatch = card1.emoji == card2.emoji

            var p1Score = game.player1?.score ?: 0
            var p2Score = game.player2?.score ?: 0
            val iamPlayer1 = onlineRepository.myId == game.player1?.id

            if (isMatch) {
                soundManager.playSound(SoundManager.SOUND_MATCH)
                val updatedCards = _uiState.value.cards.map {
                    if (it.id == card1.id || it.id == card2.id) it.copy(isMatched = true) else it
                }
                _uiState.value = _uiState.value.copy(cards = updatedCards)

                if (iamPlayer1) p1Score++ else p2Score++
                onlineRepository.updateScores(game.gameId, p1Score, p2Score)
                onlineRepository.makeMove(game.gameId, OnlineMove(onlineRepository.myId, -1, true), onlineRepository.myId)

                if (p1Score + p2Score == 8) {
                    val winnerId = if (p1Score > p2Score) game.player1?.id else if (p2Score > p1Score) game.player2?.id else "DRAW"
                    onlineRepository.endGame(game.gameId, winnerId ?: "DRAW")
                    soundManager.playSound(SoundManager.SOUND_WIN)
                }
            } else {
                val updatedCards = _uiState.value.cards.map {
                    if (it.id == card1.id || it.id == card2.id) it.copy(isFlipped = false) else it
                }
                _uiState.value = _uiState.value.copy(cards = updatedCards)
                val nextTurnId = if (iamPlayer1) game.player2?.id else game.player1?.id
                onlineRepository.makeMove(game.gameId, OnlineMove(onlineRepository.myId, -2, false), nextTurnId ?: "")
            }
            flippedCards.clear()
            isProcessingLocal = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}

class OnlineViewModelFactory(
    private val onlineRepository: OnlineGameRepository,
    private val localRepository: GameRepository,
    private val userPreferences: UserPreferences,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OnlineGameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OnlineGameViewModel(onlineRepository, localRepository, userPreferences, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}