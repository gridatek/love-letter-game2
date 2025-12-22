package org.example.project.ui.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.domain.model.*
import org.example.project.viewmodel.GameUiState
import org.example.project.viewmodel.GameViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    gameId: String,
    userId: String,
    username: String,
    onBackToLobby: () -> Unit
) {
    val viewModel = remember { GameViewModel(gameId, userId) }
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(gameId) {
        viewModel.loadGame()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Love Letter Game") },
                actions = {
                    TextButton(onClick = onBackToLobby) {
                        Text("Leave")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.gameState == null -> {
                    Text(
                        "Failed to load game",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    GameContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        userId = userId
                    )
                }
            }
        }
    }

    if (uiState.message != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearMessage() },
            title = { Text("Game Update") },
            text = {
                Column {
                    Text(uiState.message!!)
                    uiState.revealedCard?.let { card ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Revealed: ${card.type.displayName}")
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.clearMessage() }) {
                    Text("OK")
                }
            }
        )
    }

    if (uiState.error != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Error") },
            text = { Text(uiState.error!!) },
            confirmButton = {
                Button(onClick = { viewModel.clearError() }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun GameContent(
    uiState: GameUiState,
    viewModel: GameViewModel,
    userId: String
) {
    val gameState = uiState.gameState!!
    val currentPlayer = gameState.players.find { it.id == userId }
    val isMyTurn = gameState.isPlayerTurn(userId)
    var selectedCard by remember { mutableStateOf<Card?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when (gameState.status) {
            GameStatus.WAITING -> {
                WaitingRoom(
                    gameState = gameState,
                    onStartGame = { viewModel.startGame() },
                    canStart = gameState.canStart()
                )
            }
            GameStatus.PLAYING -> {
                PlayingGame(
                    gameState = gameState,
                    currentPlayer = currentPlayer,
                    isMyTurn = isMyTurn,
                    selectedCard = selectedCard,
                    onCardSelected = { selectedCard = it },
                    onPlayAction = { action ->
                        viewModel.playAction(action)
                        selectedCard = null
                    }
                )
            }
            GameStatus.FINISHED -> {
                GameFinished(
                    gameState = gameState,
                    onBackToLobby = {}
                )
            }
        }
    }
}

@Composable
fun WaitingRoom(
    gameState: GameState,
    onStartGame: () -> Unit,
    canStart: Boolean
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Waiting for players...",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text("Players: ${gameState.players.size}/${gameState.maxPlayers}")

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(gameState.players) { player ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        player.username,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (canStart) {
            Button(onClick = onStartGame) {
                Text("Start Game")
            }
        } else {
            Text("Need at least 2 players to start")
        }
    }
}

@Composable
fun PlayingGame(
    gameState: GameState,
    currentPlayer: Player?,
    isMyTurn: Boolean,
    selectedCard: Card?,
    onCardSelected: (Card?) -> Unit,
    onPlayAction: (GameAction) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = if (isMyTurn) "Your Turn!" else "Waiting for ${gameState.currentPlayer?.username}...",
            style = MaterialTheme.typography.titleLarge,
            color = if (isMyTurn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Deck: ${gameState.deck.size} cards left")

        Spacer(modifier = Modifier.height(16.dp))

        Text("Other Players:", style = MaterialTheme.typography.titleMedium)

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            items(gameState.players.filter { it.id != currentPlayer?.id }) { player ->
                PlayerCard(player = player)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (currentPlayer != null) {
            Text("Your Hand:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(currentPlayer.hand) { card ->
                    CardView(
                        card = card,
                        isSelected = selectedCard == card,
                        onClick = {
                            if (isMyTurn) {
                                onCardSelected(if (selectedCard == card) null else card)
                            }
                        },
                        enabled = isMyTurn
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedCard != null && isMyTurn) {
                ActionPanel(
                    card = selectedCard,
                    gameState = gameState,
                    currentPlayer = currentPlayer,
                    onPlayAction = onPlayAction,
                    onCancel = { onCardSelected(null) }
                )
            }
        }
    }
}

@Composable
fun PlayerCard(player: Player) {
    Card(
        modifier = Modifier.width(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (player.isActive) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                player.username,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                if (player.isActive) "Active" else "Eliminated",
                style = MaterialTheme.typography.bodySmall
            )
            if (player.isProtected) {
                Text("🛡️ Protected", style = MaterialTheme.typography.bodySmall)
            }
            Text("Tokens: ${player.tokens}", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun CardView(
    card: Card,
    isSelected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean
) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .height(180.dp),
        onClick = onClick,
        enabled = enabled,
        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "${card.type.value}",
                style = MaterialTheme.typography.headlineMedium
            )
            Column {
                Text(
                    card.type.displayName,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    card.type.description,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun ActionPanel(
    card: Card,
    gameState: GameState,
    currentPlayer: Player,
    onPlayAction: (GameAction) -> Unit,
    onCancel: () -> Unit
) {
    var selectedTarget by remember { mutableStateOf<Player?>(null) }
    var selectedGuess by remember { mutableStateOf<CardType?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("Play ${card.type.displayName}", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.height(8.dp))

            when (card.type) {
                CardType.GUARD -> {
                    Text("Select target:")
                    TargetSelection(gameState, currentPlayer, selectedTarget) { selectedTarget = it }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Guess their card:")
                    GuessSelection(selectedGuess) { selectedGuess = it }
                }
                CardType.PRIEST, CardType.BARON, CardType.KING -> {
                    Text("Select target:")
                    TargetSelection(gameState, currentPlayer, selectedTarget) { selectedTarget = it }
                }
                CardType.PRINCE -> {
                    Text("Select target (can be yourself):")
                    TargetSelectionWithSelf(gameState, currentPlayer, selectedTarget) { selectedTarget = it }
                }
                else -> {
                    Text("No target needed")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        val action = createAction(card, currentPlayer.id, selectedTarget, selectedGuess)
                        action?.let { onPlayAction(it) }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = isActionValid(card.type, selectedTarget, selectedGuess)
                ) {
                    Text("Play")
                }
            }
        }
    }
}

@Composable
fun TargetSelection(
    gameState: GameState,
    currentPlayer: Player,
    selectedTarget: Player?,
    onTargetSelected: (Player?) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(gameState.activePlayers.filter { it.id != currentPlayer.id && !it.isProtected }) { player ->
            FilterChip(
                selected = selectedTarget == player,
                onClick = { onTargetSelected(player) },
                label = { Text(player.username) }
            )
        }
    }
}

@Composable
fun TargetSelectionWithSelf(
    gameState: GameState,
    currentPlayer: Player,
    selectedTarget: Player?,
    onTargetSelected: (Player?) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(gameState.activePlayers.filter { !it.isProtected || it.id == currentPlayer.id }) { player ->
            FilterChip(
                selected = selectedTarget == player,
                onClick = { onTargetSelected(player) },
                label = { Text(player.username) }
            )
        }
    }
}

@Composable
fun GuessSelection(
    selectedGuess: CardType?,
    onGuessSelected: (CardType?) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(listOf(CardType.PRIEST, CardType.BARON, CardType.HANDMAID, CardType.PRINCE, CardType.KING, CardType.COUNTESS, CardType.PRINCESS)) { cardType ->
            FilterChip(
                selected = selectedGuess == cardType,
                onClick = { onGuessSelected(cardType) },
                label = { Text(cardType.displayName) }
            )
        }
    }
}

@Composable
fun GameFinished(
    gameState: GameState,
    onBackToLobby: () -> Unit
) {
    val winner = gameState.players.find { it.id == gameState.winnerId }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Game Over!",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "${winner?.username} wins!",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onBackToLobby) {
            Text("Back to Lobby")
        }
    }
}

fun createAction(
    card: Card,
    playerId: String,
    target: Player?,
    guess: CardType?
): GameAction? {
    return when (card.type) {
        CardType.GUARD -> {
            if (target != null && guess != null) {
                GameAction.PlayGuard(playerId, card, target.id, guess)
            } else null
        }
        CardType.PRIEST -> {
            if (target != null) GameAction.PlayPriest(playerId, card, target.id) else null
        }
        CardType.BARON -> {
            if (target != null) GameAction.PlayBaron(playerId, card, target.id) else null
        }
        CardType.HANDMAID -> GameAction.PlayHandmaid(playerId, card)
        CardType.PRINCE -> {
            if (target != null) GameAction.PlayPrince(playerId, card, target.id) else null
        }
        CardType.KING -> {
            if (target != null) GameAction.PlayKing(playerId, card, target.id) else null
        }
        CardType.COUNTESS -> GameAction.PlayCountess(playerId, card)
        CardType.PRINCESS -> GameAction.PlayPrincess(playerId, card)
    }
}

fun isActionValid(cardType: CardType, target: Player?, guess: CardType?): Boolean {
    return when (cardType) {
        CardType.GUARD -> target != null && guess != null
        CardType.PRIEST, CardType.BARON, CardType.PRINCE, CardType.KING -> target != null
        CardType.HANDMAID, CardType.COUNTESS, CardType.PRINCESS -> true
    }
}
