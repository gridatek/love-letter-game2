package org.example.project.domain.game

import org.example.project.domain.model.*

class GameEngine {

    fun createGame(gameId: String, maxPlayers: Int = 4): GameState {
        return GameState(
            id = gameId,
            status = GameStatus.WAITING,
            maxPlayers = maxPlayers
        )
    }

    fun addPlayer(state: GameState, playerId: String, username: String): Result<GameState> {
        if (state.status != GameStatus.WAITING) {
            return Result.failure(IllegalStateException("Game already started"))
        }
        if (state.players.size >= state.maxPlayers) {
            return Result.failure(IllegalStateException("Game is full"))
        }
        if (state.players.any { it.id == playerId }) {
            return Result.failure(IllegalStateException("Player already in game"))
        }

        val newPlayer = Player(
            id = playerId,
            username = username,
            order = state.players.size
        )

        return Result.success(state.copy(players = state.players + newPlayer))
    }

    fun startGame(state: GameState): Result<GameState> {
        if (!state.canStart()) {
            return Result.failure(IllegalStateException("Cannot start game"))
        }

        val deck = DeckBuilder.createStandardDeck().toMutableList()
        val removedCard = deck.removeFirst()

        val playersWithCards = state.players.map { player ->
            player.copy(hand = listOf(deck.removeFirst()))
        }

        return Result.success(
            state.copy(
                status = GameStatus.PLAYING,
                players = playersWithCards,
                deck = deck,
                removedCard = removedCard,
                currentTurn = 0
            )
        )
    }

    fun playAction(state: GameState, action: GameAction): Result<GameActionResult> {
        if (state.status != GameStatus.PLAYING) {
            return Result.failure(IllegalStateException("Game not in progress"))
        }

        val player = state.players.find { it.id == action.playerId }
            ?: return Result.failure(IllegalStateException("Player not found"))

        if (!player.isActive) {
            return Result.failure(IllegalStateException("Player is eliminated"))
        }

        if (state.currentPlayer?.id != action.playerId) {
            return Result.failure(IllegalStateException("Not player's turn"))
        }

        if (!player.hand.contains(action.cardPlayed)) {
            return Result.failure(IllegalStateException("Card not in player's hand"))
        }

        return when (action) {
            is GameAction.PlayGuard -> handleGuard(state, action)
            is GameAction.PlayPriest -> handlePriest(state, action)
            is GameAction.PlayBaron -> handleBaron(state, action)
            is GameAction.PlayHandmaid -> handleHandmaid(state, action)
            is GameAction.PlayPrince -> handlePrince(state, action)
            is GameAction.PlayKing -> handleKing(state, action)
            is GameAction.PlayCountess -> handleCountess(state, action)
            is GameAction.PlayPrincess -> handlePrincess(state, action)
        }
    }

    private fun handleGuard(state: GameState, action: GameAction.PlayGuard): Result<GameActionResult> {
        if (action.guessedCard == CardType.GUARD) {
            return Result.failure(IllegalArgumentException("Cannot guess Guard"))
        }

        val target = state.players.find { it.id == action.targetPlayerId }
            ?: return Result.failure(IllegalStateException("Target player not found"))

        if (!target.isActive || target.isProtected) {
            return endTurn(state, action.playerId, action.cardPlayed, "Target is protected or eliminated")
        }

        val eliminated = target.hand.any { it.type == action.guessedCard }
        val newState = if (eliminated) {
            eliminatePlayer(state, target.id, action.playerId, action.cardPlayed)
        } else {
            discardAndEndTurn(state, action.playerId, action.cardPlayed)
        }

        return Result.success(
            GameActionResult(
                success = true,
                newState = checkForWinner(newState),
                message = if (eliminated) "${target.username} was eliminated!" else "Guess was incorrect",
                eliminatedPlayer = if (eliminated) target else null
            )
        )
    }

    private fun handlePriest(state: GameState, action: GameAction.PlayPriest): Result<GameActionResult> {
        val target = state.players.find { it.id == action.targetPlayerId }
            ?: return Result.failure(IllegalStateException("Target player not found"))

        if (!target.isActive || target.isProtected) {
            return endTurn(state, action.playerId, action.cardPlayed, "Target is protected or eliminated")
        }

        val newState = discardAndEndTurn(state, action.playerId, action.cardPlayed)

        return Result.success(
            GameActionResult(
                success = true,
                newState = newState,
                message = "You see ${target.username}'s card",
                revealedCard = target.hand.firstOrNull()
            )
        )
    }

    private fun handleBaron(state: GameState, action: GameAction.PlayBaron): Result<GameActionResult> {
        val player = state.players.find { it.id == action.playerId }!!
        val target = state.players.find { it.id == action.targetPlayerId }
            ?: return Result.failure(IllegalStateException("Target player not found"))

        if (!target.isActive || target.isProtected) {
            return endTurn(state, action.playerId, action.cardPlayed, "Target is protected or eliminated")
        }

        val playerCard = player.hand.first { it != action.cardPlayed }
        val targetCard = target.hand.firstOrNull()
            ?: return Result.failure(IllegalStateException("Target has no cards"))

        val newState = when {
            playerCard.type.value > targetCard.type.value -> {
                eliminatePlayer(state, target.id, action.playerId, action.cardPlayed)
            }
            playerCard.type.value < targetCard.type.value -> {
                eliminatePlayer(state, player.id, action.playerId, action.cardPlayed)
            }
            else -> discardAndEndTurn(state, action.playerId, action.cardPlayed)
        }

        return Result.success(
            GameActionResult(
                success = true,
                newState = checkForWinner(newState),
                message = "Baron comparison complete",
                revealedCard = targetCard
            )
        )
    }

    private fun handleHandmaid(state: GameState, action: GameAction.PlayHandmaid): Result<GameActionResult> {
        val updatedPlayers = state.players.map { player ->
            if (player.id == action.playerId) {
                player.copy(isProtected = true)
            } else player
        }

        val newState = discardAndEndTurn(
            state.copy(players = updatedPlayers),
            action.playerId,
            action.cardPlayed
        )

        return Result.success(
            GameActionResult(
                success = true,
                newState = newState,
                message = "You are protected until your next turn"
            )
        )
    }

    private fun handlePrince(state: GameState, action: GameAction.PlayPrince): Result<GameActionResult> {
        val target = state.players.find { it.id == action.targetPlayerId }
            ?: return Result.failure(IllegalStateException("Target player not found"))

        if (!target.isActive || target.isProtected) {
            return endTurn(state, action.playerId, action.cardPlayed, "Target is protected or eliminated")
        }

        val discardedCard = target.hand.firstOrNull()
            ?: return Result.failure(IllegalStateException("Target has no cards"))

        val newState = if (discardedCard.type == CardType.PRINCESS) {
            eliminatePlayer(state, target.id, action.playerId, action.cardPlayed)
        } else {
            val updatedTarget = target.copy(
                hand = emptyList(),
                discardedCards = target.discardedCards + discardedCard
            )
            val stateWithDiscard = state.copy(
                players = state.players.map { if (it.id == target.id) updatedTarget else it },
                discardPile = state.discardPile + discardedCard
            )
            drawCardForPlayer(stateWithDiscard, target.id)
                .let { discardAndEndTurn(it, action.playerId, action.cardPlayed) }
        }

        return Result.success(
            GameActionResult(
                success = true,
                newState = checkForWinner(newState),
                message = "${target.username} discarded ${discardedCard.type.displayName}",
                revealedCard = discardedCard
            )
        )
    }

    private fun handleKing(state: GameState, action: GameAction.PlayKing): Result<GameActionResult> {
        val player = state.players.find { it.id == action.playerId }!!
        val target = state.players.find { it.id == action.targetPlayerId }
            ?: return Result.failure(IllegalStateException("Target player not found"))

        if (!target.isActive || target.isProtected) {
            return endTurn(state, action.playerId, action.cardPlayed, "Target is protected or eliminated")
        }

        val playerCard = player.hand.first { it != action.cardPlayed }
        val targetCard = target.hand.firstOrNull()
            ?: return Result.failure(IllegalStateException("Target has no cards"))

        val updatedPlayers = state.players.map { p ->
            when (p.id) {
                player.id -> p.copy(hand = listOf(targetCard))
                target.id -> p.copy(hand = listOf(playerCard))
                else -> p
            }
        }

        val newState = discardAndEndTurn(
            state.copy(players = updatedPlayers),
            action.playerId,
            action.cardPlayed
        )

        return Result.success(
            GameActionResult(
                success = true,
                newState = newState,
                message = "Traded cards with ${target.username}"
            )
        )
    }

    private fun handleCountess(state: GameState, action: GameAction.PlayCountess): Result<GameActionResult> {
        val newState = discardAndEndTurn(state, action.playerId, action.cardPlayed)

        return Result.success(
            GameActionResult(
                success = true,
                newState = newState,
                message = "Countess discarded"
            )
        )
    }

    private fun handlePrincess(state: GameState, action: GameAction.PlayPrincess): Result<GameActionResult> {
        val newState = eliminatePlayer(state, action.playerId, action.playerId, action.cardPlayed)

        return Result.success(
            GameActionResult(
                success = true,
                newState = checkForWinner(newState),
                message = "You discarded the Princess and are eliminated!",
                eliminatedPlayer = state.players.find { it.id == action.playerId }
            )
        )
    }

    private fun discardAndEndTurn(state: GameState, playerId: String, card: Card): GameState {
        val updatedPlayers = state.players.map { player ->
            if (player.id == playerId) {
                player.copy(
                    hand = player.hand - card,
                    discardedCards = player.discardedCards + card
                )
            } else player
        }

        return advanceTurn(
            state.copy(
                players = updatedPlayers,
                discardPile = state.discardPile + card
            )
        )
    }

    private fun eliminatePlayer(state: GameState, eliminatedId: String, actingPlayerId: String, card: Card): GameState {
        val updatedPlayers = state.players.map { player ->
            when {
                player.id == eliminatedId -> {
                    val allCards = player.hand + player.discardedCards
                    player.copy(
                        hand = emptyList(),
                        isActive = false,
                        discardedCards = allCards
                    )
                }
                player.id == actingPlayerId -> player.copy(
                    hand = player.hand - card,
                    discardedCards = player.discardedCards + card
                )
                else -> player
            }
        }

        return advanceTurn(state.copy(players = updatedPlayers))
    }

    private fun advanceTurn(state: GameState): GameState {
        val activePlayers = state.players.filter { it.isActive }
        if (activePlayers.isEmpty()) return state

        var nextTurn = (state.currentTurn + 1) % state.players.size
        while (!state.players[nextTurn].isActive && activePlayers.isNotEmpty()) {
            nextTurn = (nextTurn + 1) % state.players.size
        }

        val updatedPlayers = state.players.map { player ->
            if (player.order == nextTurn) {
                val newHand = if (player.hand.size == 1 && state.deck.isNotEmpty()) {
                    player.hand + state.deck.first()
                } else {
                    player.hand
                }
                player.copy(hand = newHand, isProtected = false)
            } else {
                player.copy(isProtected = false)
            }
        }

        val newDeck = if (state.deck.isNotEmpty() && state.players[nextTurn].isActive) {
            state.deck.drop(1)
        } else {
            state.deck
        }

        return state.copy(
            currentTurn = nextTurn,
            players = updatedPlayers,
            deck = newDeck
        )
    }

    private fun drawCardForPlayer(state: GameState, playerId: String): GameState {
        if (state.deck.isEmpty()) return state

        val updatedPlayers = state.players.map { player ->
            if (player.id == playerId) {
                player.copy(hand = player.hand + state.deck.first())
            } else player
        }

        return state.copy(
            players = updatedPlayers,
            deck = state.deck.drop(1)
        )
    }

    private fun endTurn(state: GameState, playerId: String, card: Card, message: String): Result<GameActionResult> {
        val newState = discardAndEndTurn(state, playerId, card)
        return Result.success(
            GameActionResult(
                success = true,
                newState = newState,
                message = message
            )
        )
    }

    private fun checkForWinner(state: GameState): GameState {
        val activePlayers = state.activePlayers

        if (activePlayers.size == 1) {
            return state.copy(
                status = GameStatus.FINISHED,
                winnerId = activePlayers.first().id
            )
        }

        if (state.deck.isEmpty()) {
            val winner = activePlayers.maxByOrNull { it.hand.firstOrNull()?.type?.value ?: 0 }
            return state.copy(
                status = GameStatus.FINISHED,
                winnerId = winner?.id
            )
        }

        return state
    }
}
