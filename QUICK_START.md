# Quick Start - Local Game Only

Due to Supabase Kotlin client API changes and Wasm compatibility, let's start with a local-only version for testing.

## Run Desktop Version (No Backend Required)

```bash
./gradlew :composeApp:run
```

This will run a local version of the game where you can:
- Test the game UI
- Play through game logic
- Test card interactions

## What's Working

✅ Complete game logic (all cards, rules, win conditions)
✅ Game engine
✅ UI components
✅ Cross-platform code structure

## What Needs Configuration

⚠️ Supabase integration requires:
1. API version compatibility fixes
2. Proper auth setup
3. Database migrations

The core game is complete - backend integration is the next step!

## Alternative: Test Without Backend

You can modify `AuthViewModel` and `GameViewModel` to use local state instead of Supabase calls for immediate testing.
