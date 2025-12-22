# Setup Instructions

## Prerequisites

Before you can build and run the Love Letter game, you need:

1. **Docker & Docker Compose** - For running local Supabase
2. **JDK 11 or higher** - Already installed
3. **Android SDK** (Optional - only needed for Android builds)

## Quick Start

### 1. Start Local Supabase

```bash
cd /home/khalil/workspace/LoveLetterGame
docker-compose up -d
```

Wait for all containers to start (about 30-60 seconds).

Verify it's running:
```bash
docker-compose ps
```

All services should show "Up" status.

### 2. Choose Your Platform

#### Option A: Web (Wasm) - Recommended for Quick Testing

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

The game will be available at http://localhost:8080

#### Option B: Desktop (JVM)

First, set up Android SDK path (required even for desktop builds):

**If you don't have Android SDK:**
1. Download Android Command Line Tools from https://developer.android.com/studio#command-tools
2. Extract to a location like `~/android-sdk`
3. Update `local.properties`:
   ```properties
   sdk.dir=/home/khalil/android-sdk
   ```

**If you have Android Studio:**
The SDK is typically at:
- Linux: `~/Android/Sdk`
- Update `local.properties`:
   ```properties
   sdk.dir=/home/khalil/Android/Sdk
   ```

Then run:
```bash
./gradlew :composeApp:run
```

#### Option C: Android

1. Set up Android SDK (see Option B)
2. Connect an Android device or start an emulator
3. Run:
   ```bash
   ./gradlew :composeApp:installDebug
   ```

#### Option D: iOS

1. Open the project in Xcode:
   ```bash
   open iosApp/iosApp.xcodeproj
   ```
2. Select a simulator or device
3. Click Run

## Alternative: Build Without Android SDK

If you want to build only web/desktop without setting up Android SDK, you can temporarily disable Android targets:

### For Web Only

1. Edit `shared/build.gradle.kts` and comment out the Android target:
   ```kotlin
   // androidTarget { ... }
   ```

2. Edit `composeApp/build.gradle.kts` and comment out Android configuration:
   ```kotlin
   // androidTarget { ... }
   // android { ... }
   ```

3. Then run:
   ```bash
   ./gradlew :composeApp:wasmJsBrowserDevelopmentRun
   ```

## Testing the Game

### 1. Sign Up

1. Open the app in your chosen platform
2. Click "Don't have an account? Sign Up"
3. Enter:
   - Email: test@example.com
   - Username: TestPlayer1
   - Password: password123
4. Click "Sign Up"

### 2. Create a Game

1. After signing in, you'll see the lobby
2. Click the "+" button (bottom right)
3. Select max players (2, 3, or 4)
4. Click "Create"
5. You'll automatically join the game

### 3. Join as Another Player (Multi-Window Testing)

1. Open the app in another browser window/tab or device
2. Sign up with a different account:
   - Email: test2@example.com
   - Username: TestPlayer2
   - Password: password123
3. In the lobby, you should see the game created by Player1
4. Click "Join" on that game

### 4. Start and Play

1. Once 2+ players have joined, click "Start Game"
2. Players take turns:
   - On your turn, you'll have 2 cards
   - Select one card to play
   - Follow the card's action (select target, make guess, etc.)
   - Click "Play" to execute
3. Game continues until one player wins

## Troubleshooting

### Supabase Connection Failed

```bash
# Check if Supabase is running
docker-compose ps

# View logs
docker-compose logs

# Restart Supabase
docker-compose down
docker-compose up -d
```

### Build Errors

```bash
# Clean and rebuild
./gradlew clean
./gradlew build --refresh-dependencies
```

### Android SDK Not Found

Edit `local.properties` and set the correct path:
```properties
sdk.dir=/path/to/your/android/sdk
```

Or comment out Android targets as described above.

## Project Structure

```
LoveLetterGame/
├── composeApp/           # UI application
│   ├── src/
│   │   ├── commonMain/   # Shared UI code
│   │   │   ├── kotlin/
│   │   │   │   ├── ui/
│   │   │   │   │   ├── auth/        # Login/signup screens
│   │   │   │   │   ├── lobby/       # Game lobby
│   │   │   │   │   ├── game/        # Game play screen
│   │   │   │   │   └── components/
│   │   │   │   └── viewmodel/       # ViewModels
│   │   ├── androidMain/  # Android-specific code
│   │   ├── iosMain/      # iOS-specific code
│   │   ├── jvmMain/      # Desktop-specific code
│   │   └── webMain/      # Web-specific code
├── shared/               # Business logic
│   └── src/commonMain/
│       ├── domain/
│       │   ├── model/    # Card, Player, GameState
│       │   └── game/     # GameEngine
│       └── data/
│           ├── remote/   # Supabase client
│           └── repository/ # AuthRepository, GameRepository
├── supabase/            # Local Supabase setup
│   ├── init.sql         # Database schema
│   └── kong.yml         # API gateway config
└── docker-compose.yml   # Supabase containers
```

## Features Implemented

✅ User authentication (sign up/sign in)
✅ User profiles with usernames
✅ Game lobby (create/join games)
✅ Full Love Letter game logic
✅ Real-time multiplayer synchronization
✅ All 8 card types with correct rules
✅ Game state management
✅ Cross-platform support (Android, iOS, Web, Desktop)

## Next Steps (Optional Enhancements)

- Add game history and statistics
- Implement friend system
- Add chat in game
- Add sound effects and animations
- Add AI opponents for single-player
- Deploy to production (use cloud Supabase)

## Support

For issues or questions:
1. Check the logs: `docker-compose logs`
2. Verify database: Visit http://localhost:3000 (Supabase Studio)
3. Check Gradle output for build errors

## License

Educational/Demo project
