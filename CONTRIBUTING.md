# Contributing to Love Letter Game

Thank you for your interest in contributing to the Love Letter Game! This document provides guidelines and instructions for contributing.

## 🎯 Ways to Contribute

- 🐛 Report bugs
- ✨ Suggest new features
- 📝 Improve documentation
- 🧪 Write tests
- 💻 Submit code changes
- 🎨 Design UI/UX improvements
- 🌍 Add translations

## 🚀 Getting Started

### Prerequisites

- JDK 17 or higher
- Docker & Docker Compose
- Git
- Android SDK (for mobile development)
- Xcode (for iOS development, macOS only)

### Setting Up Development Environment

1. **Fork and Clone**

```bash
# Fork the repository on GitHub
# Clone your fork
git clone https://github.com/YOUR_USERNAME/LoveLetterGame.git
cd LoveLetterGame
```

2. **Start Supabase**

```bash
docker-compose up -d
```

3. **Build and Run**

```bash
# Web
./gradlew :composeApp:wasmJsBrowserDevelopmentRun

# Desktop
./gradlew :composeApp:run
```

4. **Run Tests**

```bash
./gradlew test
```

## 📋 Development Workflow

### 1. Create a Branch

```bash
# Update main
git checkout main
git pull upstream main

# Create feature branch
git checkout -b feat/your-feature-name
# or
git checkout -b fix/bug-description
```

### 2. Make Changes

- Write clean, readable code
- Follow Kotlin coding conventions
- Add tests for new features
- Update documentation as needed

### 3. Test Locally

```bash
# Run tests
./gradlew test

# Build all platforms
./gradlew build

# Test specific platform
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

### 4. Commit Changes

Use conventional commit format:

```bash
git commit -m "feat: add player statistics feature"
git commit -m "fix: resolve game state synchronization issue"
git commit -m "docs: update setup instructions"
git commit -m "test: add unit tests for GameEngine"
```

**Commit Types:**
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation changes
- `style`: Code style/formatting (no logic change)
- `refactor`: Code refactoring
- `perf`: Performance improvements
- `test`: Adding or updating tests
- `build`: Build system changes
- `ci`: CI configuration changes
- `chore`: Other changes (dependencies, etc.)

### 5. Push and Create PR

```bash
git push origin feat/your-feature-name
```

Then create a Pull Request on GitHub.

## 🎨 Code Style

### Kotlin Style Guide

Follow the [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html):

```kotlin
// ✅ Good
class GameEngine {
    private val deck = mutableListOf<Card>()

    fun startGame(players: List<Player>): Result<GameState> {
        return try {
            // Implementation
            Result.success(gameState)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

// ❌ Bad
class gameEngine {
    var Deck=ArrayList<Card>()

    fun StartGame(Players:List<Player>):Result<GameState>
    {
        // Implementation
    }
}
```

### Compose Guidelines

```kotlin
// ✅ Good
@Composable
fun GameScreen(
    gameState: GameState,
    onAction: (GameAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // UI components
    }
}

// ❌ Bad
@Composable
fun GameScreen(gameState: GameState, onAction: (GameAction) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        // UI components
    }
}
```

### File Organization

```
domain/
├── model/
│   ├── Card.kt
│   ├── Player.kt
│   └── GameState.kt
└── game/
    └── GameEngine.kt

ui/
├── auth/
│   └── AuthScreen.kt
├── lobby/
│   └── LobbyScreen.kt
└── game/
    └── GameScreen.kt
```

## 🧪 Testing

### Writing Tests

```kotlin
class GameEngineTest {
    private lateinit var engine: GameEngine

    @BeforeTest
    fun setup() {
        engine = GameEngine()
    }

    @Test
    fun `should create game with correct initial state`() {
        val game = engine.createGame("game-id")

        assertEquals(GameStatus.WAITING, game.status)
        assertTrue(game.players.isEmpty())
    }

    @Test
    fun `should not allow more than max players`() {
        // Test implementation
    }
}
```

### Test Coverage

- Aim for 80%+ code coverage
- Test edge cases and error conditions
- Write integration tests for critical flows
- Test all platforms when possible

## 📚 Documentation

### Code Documentation

```kotlin
/**
 * Processes a game action and updates the game state.
 *
 * @param state The current game state
 * @param action The action to process
 * @return Result containing the updated game state or an error
 * @throws IllegalStateException if game is not in progress
 */
fun playAction(state: GameState, action: GameAction): Result<GameActionResult>
```

### README Updates

When adding features, update:
- Feature list
- Setup instructions
- Usage examples
- Screenshots/demos

## 🐛 Reporting Bugs

Use the [Bug Report template](.github/ISSUE_TEMPLATE/bug_report.md):

1. Describe the bug clearly
2. List steps to reproduce
3. Include expected vs actual behavior
4. Add screenshots if applicable
5. Specify platform and version
6. Include relevant logs

## ✨ Suggesting Features

Use the [Feature Request template](.github/ISSUE_TEMPLATE/feature_request.md):

1. Describe the feature
2. Explain the problem it solves
3. Provide use cases
4. Include mockups if applicable
5. List target platforms

## 🔍 Code Review Process

### For Contributors

- Respond to review comments promptly
- Be open to feedback
- Make requested changes
- Ask for clarification if needed
- Keep discussions professional

### For Reviewers

- Be respectful and constructive
- Explain reasoning for changes
- Approve when ready
- Test changes locally if possible

### Review Checklist

- [ ] Code follows style guidelines
- [ ] Tests pass and coverage is adequate
- [ ] Documentation is updated
- [ ] No breaking changes (or documented)
- [ ] PR description is clear
- [ ] Commits are logical and well-named

## 🚢 Release Process

Releases are automated via GitHub Actions:

1. Merge PR to `main`
2. Create and push tag:
   ```bash
   git tag -a v1.0.0 -m "Release version 1.0.0"
   git push origin v1.0.0
   ```
3. GitHub Actions will:
   - Build all platforms
   - Create GitHub release
   - Upload artifacts
   - Deploy web version

## 📦 Project Structure

```
LoveLetterGame/
├── .github/              # CI/CD and templates
│   ├── workflows/        # GitHub Actions
│   └── ISSUE_TEMPLATE/   # Issue templates
├── composeApp/           # UI layer
│   └── src/
│       ├── commonMain/   # Shared UI
│       ├── androidMain/  # Android-specific
│       ├── iosMain/      # iOS-specific
│       ├── jvmMain/      # Desktop-specific
│       └── webMain/      # Web-specific
├── shared/               # Business logic
│   └── src/commonMain/
│       ├── domain/       # Game logic
│       └── data/         # Data layer
├── supabase/             # Backend setup
│   ├── init.sql          # Database schema
│   └── kong.yml          # API gateway
└── docker-compose.yml    # Supabase services
```

## 🤝 Community Guidelines

### Code of Conduct

- Be respectful and inclusive
- Welcome newcomers
- Provide constructive feedback
- Focus on the issue, not the person
- Respect different viewpoints

### Getting Help

- Check existing documentation
- Search closed issues
- Ask in discussions
- Tag maintainers if urgent

### Communication

- Use clear, concise language
- Provide context and examples
- Be patient with responses
- Follow up on your issues/PRs

## 📜 License

By contributing, you agree that your contributions will be licensed under the same license as the project.

## 🙏 Recognition

Contributors will be:
- Listed in release notes
- Mentioned in CONTRIBUTORS.md
- Credited in the app (for significant contributions)

## 📞 Contact

- **Issues**: GitHub Issues
- **Discussions**: GitHub Discussions
- **Email**: [Your email]

Thank you for contributing to Love Letter Game! 🎴✨
