package org.example.project.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ProfileDto(
    val id: String,
    val username: String,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)

@Serializable
data class GameDto(
    val id: String,
    val status: String,
    @SerialName("max_players")
    val maxPlayers: Int,
    @SerialName("current_turn")
    val currentTurn: Int,
    val deck: JsonElement,
    @SerialName("discard_pile")
    val discardPile: JsonElement,
    @SerialName("winner_id")
    val winnerId: String? = null,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)

@Serializable
data class GamePlayerDto(
    val id: String,
    @SerialName("game_id")
    val gameId: String,
    @SerialName("player_id")
    val playerId: String,
    @SerialName("player_order")
    val playerOrder: Int,
    val hand: JsonElement,
    @SerialName("is_active")
    val isActive: Boolean,
    @SerialName("is_protected")
    val isProtected: Boolean,
    val tokens: Int,
    @SerialName("discarded_cards")
    val discardedCards: JsonElement,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("updated_at")
    val updatedAt: String? = null
)

@Serializable
data class GameActionDto(
    val id: String? = null,
    @SerialName("game_id")
    val gameId: String,
    @SerialName("player_id")
    val playerId: String,
    @SerialName("action_type")
    val actionType: String,
    @SerialName("card_played")
    val cardPlayed: JsonElement? = null,
    @SerialName("target_player_id")
    val targetPlayerId: String? = null,
    val details: JsonElement? = null,
    @SerialName("created_at")
    val createdAt: String? = null
)
