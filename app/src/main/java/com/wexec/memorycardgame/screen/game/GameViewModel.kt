package com.wexec.memorycardgame.screen.game

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.wexec.memorycardgame.common.datastore.UserPreferences
import com.wexec.memorycardgame.common.util.SoundManager
import com.wexec.memorycardgame.repository.GameRepository
import com.wexec.memorycardgame.room.GameScore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


data class CardData(
    val id: Int,
    val emoji: String,
    val isFlipped: Boolean = false,
    val isMatched: Boolean = false
)

data class GameUiState(
    val cards: List<CardData> = emptyList(),
    val moves: Int = 0,
    val timeInSeconds: Int = 0,
    val isGameStarted: Boolean = false,
    val isGameCompleted: Boolean = false,
    val isGameFailed: Boolean = false,
    val gameMode: String = "single",
    val playerName: String = "",
    val playerAvatar: Int = 0,
    val player2Name: String? = null,
    val player2Avatar: Int? = null,
    val scorePlayer1: Int = 0,
    val scorePlayer2: Int = 0,
    val currentPlayerTurn: Int = 1
)

class GameViewModel(
    private val repository: GameRepository,
    private val userPreferences: UserPreferences,
    private val gameMode: String,
    context: Context
) : ViewModel() {

    private val soundManager = SoundManager(context)

    private val _uiState = MutableStateFlow(GameUiState(gameMode = gameMode))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var flippedCards = mutableListOf<CardData>()
    private var isProcessing = false

    private val emojis = listOf("🎮", "🎯", "🎨", "🎭", "🎪", "🎸", "🎹", "🎺","*","-")

    init {
        loadUserData()
        initializeGame()

        viewModelScope.launch {
            userPreferences.soundEnabled.collect { isEnabled ->
                soundManager.setSoundEnabled(isEnabled)
            }
        }
    }

    private fun loadUserData() {
        viewModelScope.launch {
            val name = userPreferences.userName.first() ?: "Oyuncu 1"
            val avatar = userPreferences.userAvatar.first()
            val p2Name = if (gameMode == "duo") "Misafir" else null
            val p2Avatar = if (gameMode == "duo") 1 else null

            _uiState.value = _uiState.value.copy(
                playerName = name,
                playerAvatar = avatar,
                player2Name = p2Name,
                player2Avatar = p2Avatar
            )
        }
    }

    private fun initializeGame() {
        val shuffledEmojis = (emojis + emojis).shuffled()
        val cards = shuffledEmojis.mapIndexed { index, emoji ->
            CardData(id = index, emoji = emoji)
        }

        _uiState.value = _uiState.value.copy(
            cards = cards,
            moves = 0,
            timeInSeconds = 0,
            scorePlayer1 = 0,
            scorePlayer2 = 0,
            currentPlayerTurn = 1,
            isGameStarted = false,
            isGameCompleted = false,
            isGameFailed = false
        )
    }

    fun startGame() {
        _uiState.value = _uiState.value.copy(isGameStarted = true)
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.isGameStarted && !_uiState.value.isGameCompleted) {
                delay(1000)
                val currentTime = _uiState.value.timeInSeconds + 1
                _uiState.value = _uiState.value.copy(timeInSeconds = currentTime)

                if (gameMode == "single" && currentTime >= 120) {
                    endGame(false)
                }
            }
        }
    }

    fun onCardClick(card: CardData) {
        if (isProcessing || card.isFlipped || card.isMatched) return
        if (!_uiState.value.isGameStarted) startGame()

        soundManager.playSound(SoundManager.SOUND_FLIP)

        val updatedCards = _uiState.value.cards.map {
            if (it.id == card.id) it.copy(isFlipped = true) else it
        }
        _uiState.value = _uiState.value.copy(cards = updatedCards)
        flippedCards.add(card.copy(isFlipped = true))

        if (flippedCards.size == 2) {
            isProcessing = true
            _uiState.value = _uiState.value.copy(moves = _uiState.value.moves + 1)
            checkMatch()
        }
    }

    private fun checkMatch() {
        viewModelScope.launch {
            delay( 500)

            val card1 = flippedCards[0]
            val card2 = flippedCards[1]
            val isMatch = card1.emoji == card2.emoji
            val currentTurn = _uiState.value.currentPlayerTurn

            val updatedCards = if (isMatch) {
                soundManager.playSound(SoundManager.SOUND_MATCH)

                val newCards = _uiState.value.cards.map {
                    if (it.id == card1.id || it.id == card2.id) {
                        it.copy(isMatched = true)
                    } else it
                }

                if (gameMode == "duo") {
                    if (currentTurn == 1) {
                        _uiState.value = _uiState.value.copy(scorePlayer1 = _uiState.value.scorePlayer1 + 1)
                    } else {
                        _uiState.value = _uiState.value.copy(scorePlayer2 = _uiState.value.scorePlayer2 + 1)
                    }
                }
                newCards
            } else {
                val newCards = _uiState.value.cards.map {
                    if (it.id == card1.id || it.id == card2.id) {
                        it.copy(isFlipped = false)
                    } else it
                }

                if (gameMode == "duo") {
                    val nextTurn = if (currentTurn == 1) 2 else 1
                    _uiState.value = _uiState.value.copy(currentPlayerTurn = nextTurn)
                }
                newCards
            }

            _uiState.value = _uiState.value.copy(cards = updatedCards)
            flippedCards.clear()
            isProcessing = false

            if (updatedCards.all { it.isMatched }) {
                endGame(true)
            }
        }
    }

    private fun endGame(isCompleted: Boolean) {
        timerJob?.cancel()

        if (isCompleted) {
            soundManager.playSound(SoundManager.SOUND_WIN)
        }

        _uiState.value = _uiState.value.copy(
            isGameCompleted = isCompleted,
            isGameFailed = !isCompleted,
            isGameStarted = false
        )

        saveScore(isCompleted)
    }

    private fun saveScore(isCompleted: Boolean) {
        viewModelScope.launch {
            var winner: String? = null
            if (gameMode == "duo") {
                winner = when {
                    _uiState.value.scorePlayer1 > _uiState.value.scorePlayer2 -> _uiState.value.playerName
                    _uiState.value.scorePlayer2 > _uiState.value.scorePlayer1 -> _uiState.value.player2Name
                    else -> "Berabere"
                }
            }

            val score = GameScore(
                playerName = _uiState.value.playerName,
                playerAvatar = _uiState.value.playerAvatar,
                player2Name = _uiState.value.player2Name,
                player2Avatar = _uiState.value.player2Avatar,
                scorePlayer1 = _uiState.value.scorePlayer1,
                scorePlayer2 = _uiState.value.scorePlayer2,
                winnerName = winner,
                moves = _uiState.value.moves,
                timeInSeconds = _uiState.value.timeInSeconds,
                isCompleted = isCompleted,
                gameMode = gameMode
            )
            repository.saveScore(score)
        }
    }

    fun resetGame() {
        timerJob?.cancel()
        flippedCards.clear()
        isProcessing = false

        val currentP1Name = _uiState.value.playerName
        val currentP1Avatar = _uiState.value.playerAvatar
        val currentP2Name = _uiState.value.player2Name
        val currentP2Avatar = _uiState.value.player2Avatar

        _uiState.value = GameUiState(
            gameMode = gameMode,
            playerName = currentP1Name,
            playerAvatar = currentP1Avatar,
            player2Name = currentP2Name,
            player2Avatar = currentP2Avatar
        )
        initializeGame()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        soundManager.release()
    }
}

class GameViewModelFactory(
    private val repository: GameRepository,
    private val userPreferences: UserPreferences,
    private val gameMode: String,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(repository, userPreferences, gameMode, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}