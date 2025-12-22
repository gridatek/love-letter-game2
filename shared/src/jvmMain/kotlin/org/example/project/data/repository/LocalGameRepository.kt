package org.example.project.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.example.project.data.remote.dto.GameDto
import org.example.project.domain.model.*
import java.util.UUID

/**
 * Local-only game repository for testing without Supabase
 */
class LocalGameRepository private constructor() {

    private val games = mutableMapOf<String, GameState>()
    private val gameFlows = mutableMapOf<String, MutableStateFlow<GameState>>()

    companion object {
        @Volatile
        private var instance: LocalGameRepository? = null

        fun getInstance(): LocalGameRepository =
            instance ?: synchronized(this) {
                instance ?: LocalGameRepository().also { instance = it }
            }
    }

    suspend fun createGame(maxPlayers: Int = 4): Result<String> {
        return try {
            val gameId = UUID.randomUUID().toString()
            val gameState = GameState(
                id = gameId,
                status = GameStatus.WAITING,
                maxPlayers = maxPlayers
            )

            games[gameId] = gameState
            gameFlows[gameId] = MutableStateFlow(gameState)

            Result.success(gameId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun joinGame(gameId: String, playerId: String): Result<Unit> {
        // Get username from auth repository or use playerId
        val username = "Player_${playerId.take(4)}"
        return joinGameWithUsername(gameId, playerId, username)
    }

    private suspend fun joinGameWithUsername(gameId: String, playerId: String, username: String): Result<Unit> {
        return try {
            val game = games[gameId]
                ?: return Result.failure(Exception("Game not found"))

            if (game.status != GameStatus.WAITING) {
                return Result.failure(Exception("Game already started"))
            }

            if (game.players.size >= game.maxPlayers) {
                return Result.failure(Exception("Game is full"))
            }

            if (game.players.any { it.id == playerId }) {
                return Result.failure(Exception("Player already in game"))
            }

            val newPlayer = Player(
                id = playerId,
                username = username,
                order = game.players.size
            )

            val updatedGame = game.copy(players = game.players + newPlayer)
            games[gameId] = updatedGame
            gameFlows[gameId]?.value = updatedGame

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGame(gameId: String): Result<GameState> {
        return try {
            val game = games[gameId]
                ?: return Result.failure(Exception("Game not found"))

            Result.success(game)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listAvailableGames(): Result<List<GameDto>> {
        return try {
            val availableGames = games.values
                .filter { it.status == GameStatus.WAITING }
                .map { state ->
                    GameDto(
                        id = state.id,
                        status = state.status.name.lowercase(),
                        maxPlayers = state.maxPlayers,
                        currentTurn = state.currentTurn,
                        deck = kotlinx.serialization.json.JsonArray(emptyList()),
                        discardPile = kotlinx.serialization.json.JsonArray(emptyList()),
                        winnerId = state.winnerId
                    )
                }

            Result.success(availableGames)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateGameState(gameState: GameState): Result<Unit> {
        return try {
            games[gameState.id] = gameState
            gameFlows[gameState.id]?.value = gameState
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordAction(action: GameAction, gameId: String): Result<Unit> {
        // For local testing, we don't need to persist actions
        return Result.success(Unit)
    }

    fun observeGameChanges(gameId: String): Flow<GameState?> {
        return gameFlows[gameId]?.map { it }
            ?: kotlinx.coroutines.flow.flowOf(null)
    }
}
