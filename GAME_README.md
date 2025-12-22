# Love Letter Game - Kotlin Multiplatform

A cross-platform implementation of the Love Letter card game built with Kotlin Multiplatform, Compose Multiplatform, and Supabase.

## Features

- Cross-platform support (Android, iOS, Web, Desktop)
- Real-time multiplayer gameplay using Supabase
- User authentication and profiles
- Game lobby system (create and join games)
- Full Love Letter game logic implementation
- Real-time game state synchronization

## Project Structure

```
├── composeApp/          # Main application UI (Compose Multiplatform)
│   └── src/
│       ├── androidMain/
│       ├── commonMain/  # Shared UI code
│       ├── iosMain/
│       ├── jvmMain/     # Desktop (JVM)
│       └── webMain/     # Web (Wasm/JS)
├── shared/              # Shared business logic
│   └── src/
│       └── commonMain/
│           ├── domain/  # Game logic and models
│           └── data/    # Repository and Supabase client
├── server/              # Ktor server (optional)
└── supabase/            # Local Supabase setup
```

## Setup

### 1. Start Local Supabase

```bash
cd /path/to/LoveLetterGame
docker-compose up -d
```

This will start:
- PostgreSQL database on port 5432
- Supabase Studio on port 3000
- API Gateway on port 8000

### 2. Verify Supabase is Running

Visit http://localhost:3000 to access Supabase Studio.

### 3. Build and Run

#### Web (Wasm - Recommended)

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

The app will be available at http://localhost:8080

#### Desktop (JVM)

```bash
./gradlew :composeApp:run
```

#### Android

```bash
./gradlew :composeApp:assembleDebug
```

Or use Android Studio to build and run.

#### iOS

Open `iosApp` directory in Xcode and run from there.

## How to Play

### Game Setup
1. Sign up or sign in with email and password
2. Create a new game or join an existing one
3. Wait for 2-4 players to join
4. Start the game when ready

### Game Rules

Love Letter is a game of deduction and risk-taking for 2-4 players.

**Cards:**
- **Guard (1)** - 5 cards: Guess another player's hand
- **Priest (2)** - 2 cards: Look at another player's hand
- **Baron (3)** - 2 cards: Compare hands with another player
- **Handmaid (4)** - 2 cards: Protection until your next turn
- **Prince (5)** - 2 cards: Force a player to discard and draw
- **King (6)** - 1 card: Trade hands with another player
- **Countess (7)** - 1 card: Must discard if caught with King or Prince
- **Princess (8)** - 1 card: Lose if discarded

**Objective:**
Be the last player standing or have the highest card when the deck runs out.

**Gameplay:**
1. Each player starts with 1 card
2. On your turn, draw 1 card
3. Play 1 of your 2 cards
4. Execute the card's effect
5. Turn passes to the next player

**Winning:**
- Eliminate all other players, OR
- Have the highest card value when the deck is empty

## Development

### Adding New Features

The codebase is organized into layers:

1. **Domain Layer** (`shared/src/commonMain/kotlin/domain/`):
   - `model/` - Data models (Card, Player, GameState)
   - `game/` - Game engine and rules

2. **Data Layer** (`shared/src/commonMain/kotlin/data/`):
   - `repository/` - Repository interfaces and implementations
   - `remote/` - Supabase client and DTOs

3. **Presentation Layer** (`composeApp/src/commonMain/kotlin/`):
   - `ui/` - Compose UI screens
   - `viewmodel/` - ViewModels for state management

### Running Tests

```bash
./gradlew test
```

### Building for Production

#### Web
```bash
./gradlew :composeApp:wasmJsBrowserDistribution
```

#### Desktop
```bash
./gradlew :composeApp:packageDistributionForCurrentOS
```

#### Android
```bash
./gradlew :composeApp:assembleRelease
```

## Troubleshooting

### Supabase Connection Issues

1. Ensure Docker containers are running:
   ```bash
   docker-compose ps
   ```

2. Check Supabase logs:
   ```bash
   docker-compose logs
   ```

3. Restart Supabase:
   ```bash
   docker-compose down
   docker-compose up -d
   ```

### Build Issues

1. Clean build:
   ```bash
   ./gradlew clean build
   ```

2. Invalidate caches in IDE

### Database Issues

Reset the database:
```bash
docker-compose down -v
docker-compose up -d
```

## Technologies Used

- **Kotlin Multiplatform** - Share code across platforms
- **Compose Multiplatform** - Declarative UI framework
- **Supabase** - Backend as a service (Auth, PostgreSQL, Realtime)
- **Ktor** - Kotlin networking
- **Coroutines & Flow** - Asynchronous programming
- **kotlinx.serialization** - JSON serialization

## License

This is a demo project for educational purposes.

## Credits

Based on the card game "Love Letter" by Seiji Kanai.
