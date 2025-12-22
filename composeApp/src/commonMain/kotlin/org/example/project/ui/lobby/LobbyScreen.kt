package org.example.project.ui.lobby

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import org.example.project.data.remote.dto.GameDto
import org.example.project.data.repository.LocalGameRepository
import org.example.project.viewmodel.LobbyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LobbyScreen(
    userId: String,
    username: String,
    onGameJoined: (gameId: String) -> Unit,
    onSignOut: () -> Unit,
    viewModel: LobbyViewModel = viewModel { LobbyViewModel() }
) {
    val uiState by viewModel.uiState.collectAsState()
    val gameRepository = remember { LocalGameRepository.getInstance() }
    val coroutineScope = rememberCoroutineScope()
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAvailableGames()
    }

    LaunchedEffect(uiState.createdGameId) {
        uiState.createdGameId?.let { gameId ->
            gameRepository.joinGame(gameId, userId).onSuccess {
                onGameJoined(gameId)
            }
            viewModel.clearCreatedGame()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Game Lobby") },
                actions = {
                    TextButton(onClick = onSignOut) {
                        Text("Sign Out")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Text("+")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Welcome, $username!",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Available Games",
                    style = MaterialTheme.typography.titleLarge
                )

                IconButton(onClick = { viewModel.loadAvailableGames() }) {
                    Text("🔄")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null) {
                Text(
                    text = uiState.error!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            } else if (uiState.availableGames.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No games available. Create one!")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.availableGames) { game ->
                        GameCard(
                            game = game,
                            onJoin = {
                                coroutineScope.launch {
                                    gameRepository.joinGame(game.id, userId).onSuccess {
                                        onGameJoined(game.id)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateGameDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { maxPlayers ->
                viewModel.createGame(maxPlayers)
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun GameCard(
    game: GameDto,
    onJoin: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Game ${game.id.take(8)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Max Players: ${game.maxPlayers}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Status: ${game.status}",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(onClick = onJoin) {
                Text("Join")
            }
        }
    }
}

@Composable
fun CreateGameDialog(
    onDismiss: () -> Unit,
    onCreate: (maxPlayers: Int) -> Unit
) {
    var maxPlayers by remember { mutableStateOf(4) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Game") },
        text = {
            Column {
                Text("Maximum Players")
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(2, 3, 4).forEach { count ->
                        FilterChip(
                            selected = maxPlayers == count,
                            onClick = { maxPlayers = count },
                            label = { Text("$count") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(maxPlayers) }) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
