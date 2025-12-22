# Supabase Setup Notes

## Current Status

The Love Letter game is fully implemented with:
- ✅ Complete game logic
- ✅ All card types and rules  
- ✅ Cross-platform UI
- ✅ Local Supabase Docker setup
- ⚠️ Supabase Kotlin client needs API updates

## Known Issues

### 1. Supabase Kotlin Client API Changes

Version 3.2.6 has breaking changes from the implementation:

**Auth API Changes:**
```kotlin
// Old (doesn't work):
val userId = result.data?.user?.id

// Need to check latest Supabase-kt docs for correct API
```

### 2. Wasm Support

Supabase Kotlin client doesn't support Wasm/JS targets yet.
- Solution: Moved Supabase code to JVM/Android/iOS source sets
- Web version will need alternative backend or wait for Supabase Wasm support

## Quick Fixes to Get Running

### Option 1: Use Local State (Fastest)

Modify ViewModels to use local state management instead of Supabase:

```kotlin
// In AuthViewModel
fun signIn(email: String, password: String) {
    // Skip Supabase, use local auth
    _uiState.value = AuthUiState(
        isAuthenticated = true,
        userId = "local-user",
        username = email.substringBefore("@")
    )
}
```

### Option 2: Fix Supabase API (Recommended for Production)

1. Check Supabase-kt documentation: https://github.com/supabase-community/supabase-kt
2. Update auth calls to match v3.x API
3. Test with local Supabase instance

### Option 3: Use Alternative Backend

Consider:
- Ktor server (already in project)
- Firebase
- Custom REST API

## Testing the Game Without Backend

The game logic is complete and can be tested locally:

1. Comment out Supabase calls in ViewModels
2. Use hardcoded test data
3. Test game flow, UI, and logic
4. Add backend integration after UI is validated

## Next Steps

1. Update Supabase API calls for v3.x
2. Add proper error handling
3. Test authentication flow
4. Verify database operations
5. Enable real-time sync

The foundation is solid - just needs backend wiring!
