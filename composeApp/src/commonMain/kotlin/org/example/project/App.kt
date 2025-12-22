package org.example.project

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.example.project.ui.auth.AuthScreen
import org.example.project.ui.lobby.LobbyScreen
import org.example.project.ui.game.GameScreen

sealed class Screen {
    object Auth : Screen()
    data class Lobby(val userId: String, val username: String) : Screen()
    data class Game(val gameId: String, val userId: String, val username: String) : Screen()
}

@Composable
@Preview
fun App() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Auth) }

    MaterialTheme {
        when (val screen = currentScreen) {
            is Screen.Auth -> {
                AuthScreen(
                    onAuthSuccess = { userId, username ->
                        currentScreen = Screen.Lobby(userId, username)
                    }
                )
            }
            is Screen.Lobby -> {
                LobbyScreen(
                    userId = screen.userId,
                    username = screen.username,
                    onGameJoined = { gameId ->
                        currentScreen = Screen.Game(gameId, screen.userId, screen.username)
                    },
                    onSignOut = {
                        currentScreen = Screen.Auth
                    }
                )
            }
            is Screen.Game -> {
                GameScreen(
                    gameId = screen.gameId,
                    userId = screen.userId,
                    username = screen.username,
                    onBackToLobby = {
                        currentScreen = Screen.Lobby(screen.userId, screen.username)
                    }
                )
            }
        }
    }
}