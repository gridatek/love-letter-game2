package org.example.project.data.repository

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import org.example.project.data.remote.SupabaseClientProvider
import org.example.project.data.remote.dto.GameActionDto
import org.example.project.data.remote.dto.GameDto
import org.example.project.data.remote.dto.GamePlayerDto
import org.example.project.domain.model.*

class GameRepository {

    private val client = SupabaseClientProvider.client
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun createGame(maxPlayers: Int = 4): Result<String> {
        return try {
            val gameDto = GameDto(
                id = "",
                status = "waiting",
                maxPlayers = maxPlayers,
                currentTurn = 0,
                deck = JsonArray(emptyList()),
                discardPile = JsonArray(emptyList())
            )

            val result = client.from("games")
                .insert(gameDto) {
                    select()
                }
                .decodeSingle<GameDto>()

            Result.success(result.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun joinGame(gameId: String, playerId: String): Result<Unit> {
        return try {
            val game = client.from("games")
                .select {
                    filter { eq("id", gameId) }
                }
                .decodeSingle<GameDto>()

            if (game.status != "waiting") {
                return Result.failure(Exception("Game already started"))
            }

            val existingPlayers = client.from("game_players")
                .select {
                    filter { eq("game_id", gameId) }
                }
                .decodeList<GamePlayerDto>()

            if (existingPlayers.size >= game.maxPlayers) {
                return Result.failure(Exception("Game is full"))
            }

            val playerDto = GamePlayerDto(
                id = "",
                gameId = gameId,
                playerId = playerId,
                playerOrder = existingPlayers.size,
                hand = JsonArray(emptyList()),
                isActive = true,
                isProtected = false,
                tokens = 0,
                discardedCards = JsonArray(emptyList())
            )

            client.from("game_players").insert(playerDto)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getGame(gameId: String): Result<GameState> {
        return try {
            val gameDto = client.from("games")
                .select {
                    filter { eq("id", gameId) }
                }
                .decodeSingle<GameDto>()

            val playerDtos = client.from("game_players")
                .select {
                    filter { eq("game_id", gameId) }
                }
                .decodeList<GamePlayerDto>()

            val gameState = mapToGameState(gameDto, playerDtos)
            Result.success(gameState)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun listAvailableGames(): Result<List<GameDto>> {
        return try {
            val games = client.from("games")
                .select {
                    filter { eq("status", "waiting") }
                }
                .decodeList<GameDto>()

            Result.success(games)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateGameState(gameState: GameState): Result<Unit> {
        return try {
            val gameDto = GameDto(
                id = gameState.id,
                status = gameState.status.name.lowercase(),
                maxPlayers = gameState.maxPlayers,
                currentTurn = gameState.currentTurn,
                deck = json.encodeToJsonElement(gameState.deck.map { mapOf("type" to it.type.name, "id" to it.id) }),
                discardPile = json.encodeToJsonElement(gameState.discardPile.map { mapOf("type" to it.type.name, "id" to it.id) }),
                winnerId = gameState.winnerId
            )

            client.from("games")
                .update(gameDto) {
                    filter { eq("id", gameState.id) }
                }

            gameState.players.forEach { player ->
                val playerDto = GamePlayerDto(
                    id = "",
                    gameId = gameState.id,
                    playerId = player.id,
                    playerOrder = player.order,
                    hand = json.encodeToJsonElement(player.hand.map { mapOf("type" to it.type.name, "id" to it.id) }),
                    isActive = player.isActive,
                    isProtected = player.isProtected,
                    tokens = player.tokens,
                    discardedCards = json.encodeToJsonElement(player.discardedCards.map { mapOf("type" to it.type.name, "id" to it.id) })
                )

                client.from("game_players")
                    .update(playerDto) {
                        filter {
                            eq("game_id", gameState.id)
                            eq("player_id", player.id)
                        }
                    }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordAction(action: GameAction, gameId: String): Result<Unit> {
        return try {
            val actionDto = GameActionDto(
                gameId = gameId,
                playerId = action.playerId,
                actionType = action::class.simpleName ?: "Unknown",
                cardPlayed = json.encodeToJsonElement(mapOf(
                    "type" to action.cardPlayed.type.name,
                    "id" to action.cardPlayed.id
                )),
                targetPlayerId = when (action) {
                    is GameAction.PlayGuard -> action.targetPlayerId
                    is GameAction.PlayPriest -> action.targetPlayerId
                    is GameAction.PlayBaron -> action.targetPlayerId
                    is GameAction.PlayPrince -> action.targetPlayerId
                    is GameAction.PlayKing -> action.targetPlayerId
                    else -> null
                },
                details = when (action) {
                    is GameAction.PlayGuard -> json.encodeToJsonElement(mapOf("guessedCard" to action.guessedCard.name))
                    else -> null
                }
            )

            client.from("game_actions").insert(actionDto)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun observeGameChanges(gameId: String): Flow<GameState?> {
        val channel = client.channel("game_$gameId")

        val gameFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "games"
            filter = "id=eq.$gameId"
        }

        return gameFlow.map {
            try {
                getGame(gameId).getOrNull()
            } catch (e: Exception) {
                null
            }
        }
    }

    private fun mapToGameState(gameDto: GameDto, playerDtos: List<GamePlayerDto>): GameState {
        val deck = try {
            json.decodeFromJsonElement<List<Map<String, String>>>(gameDto.deck).map {
                Card(CardType.valueOf(it["type"]!!), it["id"]!!)
            }
        } catch (e: Exception) {
            emptyList()
        }

        val discardPile = try {
            json.decodeFromJsonElement<List<Map<String, String>>>(gameDto.discardPile).map {
                Card(CardType.valueOf(it["type"]!!), it["id"]!!)
            }
        } catch (e: Exception) {
            emptyList()
        }

        val players = playerDtos.map { playerDto ->
            val hand = try {
                json.decodeFromJsonElement<List<Map<String, String>>>(playerDto.hand).map {
                    Card(CardType.valueOf(it["type"]!!), it["id"]!!)
                }
            } catch (e: Exception) {
                emptyList()
            }

            val discardedCards = try {
                json.decodeFromJsonElement<List<Map<String, String>>>(playerDto.discardedCards).map {
                    Card(CardType.valueOf(it["type"]!!), it["id"]!!)
                }
            } catch (e: Exception) {
                emptyList()
            }

            Player(
                id = playerDto.playerId,
                username = "",
                order = playerDto.playerOrder,
                hand = hand,
                discardedCards = discardedCards,
                isActive = playerDto.isActive,
                isProtected = playerDto.isProtected,
                tokens = playerDto.tokens
            )
        }.sortedBy { it.order }

        return GameState(
            id = gameDto.id,
            status = GameStatus.valueOf(gameDto.status.uppercase()),
            players = players,
            currentTurn = gameDto.currentTurn,
            deck = deck,
            discardPile = discardPile,
            winnerId = gameDto.winnerId,
            maxPlayers = gameDto.maxPlayers
        )
    }
}
