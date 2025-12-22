package org.example.project.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.project.data.repository.LocalGameRepository
import org.example.project.domain.game.GameEngine
import org.example.project.domain.model.*

data class GameUiState(
    val isLoading: Boolean = true,
    val gameState: GameState? = null,
    val currentUserId: String = "",
    val error: String? = null,
    val message: String? = null,
    val revealedCard: Card? = null
)

class GameViewModel(
    private val gameId: String,
    private val userId: String
) : ViewModel() {

    private val gameRepository = LocalGameRepository.getInstance()
    private val gameEngine = GameEngine()

    private val _uiState = MutableStateFlow(GameUiState(currentUserId = userId))
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        loadGame()
        observeGameChanges()
    }

    private fun observeGameChanges() {
        viewModelScope.launch {
            gameRepository.observeGameChanges(gameId).collect { newState ->
                if (newState != null) {
                    _uiState.value = _uiState.value.copy(
                        gameState = newState,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun loadGame() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            gameRepository.getGame(gameId)
                .onSuccess { gameState ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        gameState = gameState
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to load game"
                    )
                }
        }
    }

    fun startGame() {
        viewModelScope.launch {
            val currentState = _uiState.value.gameState ?: return@launch

            gameEngine.startGame(currentState)
                .onSuccess { newState ->
                    gameRepository.updateGameState(newState).onSuccess {
                        _uiState.value = _uiState.value.copy(
                            gameState = newState,
                            message = "Game started!"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        error = error.message
                    )
                }
        }
    }

    fun playAction(action: GameAction) {
        viewModelScope.launch {
            val currentState = _uiState.value.gameState ?: return@launch

            gameEngine.playAction(currentState, action)
                .onSuccess { result ->
                    gameRepository.updateGameState(result.newState)
                    gameRepository.recordAction(action, gameId)

                    _uiState.value = _uiState.value.copy(
                        gameState = result.newState,
                        message = result.message,
                        revealedCard = result.revealedCard
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        error = error.message
                    )
                }
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null, revealedCard = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
