package org.example.project.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class GameStatus {
    WAITING,
    PLAYING,
    FINISHED
}

@Serializable
data class GameState(
    val id: String,
    val status: GameStatus = GameStatus.WAITING,
    val players: List<Player> = emptyList(),
    val currentTurn: Int = 0,
    val deck: List<Card> = emptyList(),
    val discardPile: List<Card> = emptyList(),
    val removedCard: Card? = null,
    val winnerId: String? = null,
    val maxPlayers: Int = 4
) {
    val currentPlayer: Player?
        get() = players.getOrNull(currentTurn)

    val activePlayers: List<Player>
        get() = players.filter { it.isActive }

    fun canStart(): Boolean = players.size in 2..maxPlayers && status == GameStatus.WAITING

    fun isPlayerTurn(playerId: String): Boolean = currentPlayer?.id == playerId
}

@Serializable
sealed class GameAction {
    abstract val playerId: String
    abstract val cardPlayed: Card

    @Serializable
    data class PlayGuard(
        override val playerId: String,
        override val cardPlayed: Card,
        val targetPlayerId: String,
        val guessedCard: CardType
    ) : GameAction()

    @Serializable
    data class PlayPriest(
        override val playerId: String,
        override val cardPlayed: Card,
        val targetPlayerId: String
    ) : GameAction()

    @Serializable
    data class PlayBaron(
        override val playerId: String,
        override val cardPlayed: Card,
        val targetPlayerId: String
    ) : GameAction()

    @Serializable
    data class PlayHandmaid(
        override val playerId: String,
        override val cardPlayed: Card
    ) : GameAction()

    @Serializable
    data class PlayPrince(
        override val playerId: String,
        override val cardPlayed: Card,
        val targetPlayerId: String
    ) : GameAction()

    @Serializable
    data class PlayKing(
        override val playerId: String,
        override val cardPlayed: Card,
        val targetPlayerId: String
    ) : GameAction()

    @Serializable
    data class PlayCountess(
        override val playerId: String,
        override val cardPlayed: Card
    ) : GameAction()

    @Serializable
    data class PlayPrincess(
        override val playerId: String,
        override val cardPlayed: Card
    ) : GameAction()
}

@Serializable
data class GameActionResult(
    val success: Boolean,
    val newState: GameState,
    val message: String,
    val revealedCard: Card? = null,
    val eliminatedPlayer: Player? = null
)
