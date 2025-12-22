package org.example.project.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.project.data.remote.dto.GameDto
import org.example.project.data.repository.LocalGameRepository

data class LobbyUiState(
    val isLoading: Boolean = false,
    val availableGames: List<GameDto> = emptyList(),
    val error: String? = null,
    val createdGameId: String? = null
)

class LobbyViewModel : ViewModel() {

    private val gameRepository = LocalGameRepository.getInstance()

    private val _uiState = MutableStateFlow(LobbyUiState())
    val uiState: StateFlow<LobbyUiState> = _uiState.asStateFlow()

    fun loadAvailableGames() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            gameRepository.listAvailableGames()
                .onSuccess { games ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        availableGames = games
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to load games"
                    )
                }
        }
    }

    fun createGame(maxPlayers: Int = 4) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            gameRepository.createGame(maxPlayers)
                .onSuccess { gameId ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        createdGameId = gameId
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to create game"
                    )
                }
        }
    }

    fun clearCreatedGame() {
        _uiState.value = _uiState.value.copy(createdGameId = null)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
