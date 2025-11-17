# Production-Ready Login/Signup Flow - Comprehensive Analysis

## Executive Summary

### Core Principle: Two User Types

**Logged Out Users (Guest Mode):**
- ❌ NO Firebase operations whatsoever
- ✅ Local RoomDB ONLY
- ✅ Fast, simple, no network calls
- ✅ Data stays on device
- ✅ Can continue indefinitely in guest mode

**Logged In Users (Authenticated):**
- ✅ Local RoomDB + Remote Firestore
- ✅ Sync ONLY on app launch
- ✅ All data operations update local DB immediately
- ✅ Remote sync happens on next launch
- ✅ Data backed up to cloud

### Critical Decision: Conditional Firebase Operations

Every single Firebase operation in `GitaRepository` must check:
```kotlin
if (authRepository.isUserLoggedIn()) {
    // Proceed with Firebase operation
} else {
    // Skip Firebase, local only
}
```

### Sync Strategy

1. **On Login/Signup:** Push ALL local data to Firebase, then merge with remote
2. **On App Launch:** If logged in, sync local ↔ remote using timestamps
3. **On Data Change:** Update local DB immediately, remote sync on next launch
4. **On Logout:** Keep local data, user continues in guest mode

### UI Changes

**HomeScreen:**
- If logged in: Show "Profile" button → Navigate to ProfileScreen
- If logged out: Show "Sign Up" button → Navigate to SignupScreen
- Display user name only if logged in

**New ProfileScreen:**
- Display user info (name, auth method)
- Edit name functionality
- Logout button with confirmation
- Most Important: No should be displayed other than user name.

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                          UI Layer                                │
├─────────────────────────────────────────────────────────────────┤
│  HomeScreen  │  ProfileScreen  │  HistoryScreen  │  EditScreen  │
│      ↓       │       ↓         │       ↓         │      ↓       │
│ HomeViewModel│ ProfileViewModel│ HistoryViewModel│ EditViewModel│
└──────┬───────┴────────┬────────┴────────┬────────┴──────┬───────┘
       │                │                 │                │
       └────────────────┴─────────┬───────┴────────────────┘
                                  ↓
┌─────────────────────────────────────────────────────────────────┐
│                      Repository Layer                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                   │
│    GitaRepository                     AuthRepository             │
│         ↓                                    ↓                    │
│    ┌────┴────┐                         ┌────┴────┐               │
│    │         │                         │         │               │
│  Local    Remote                    Firebase  Profile            │
│   RoomDB   Firestore                  Auth    Storage            │
│    ↓         ↓                         ↓         ↓                │
└────┼─────────┼─────────────────────────┼─────────┼───────────────┘
     │         │                         │         │
     │         │  Conditional based on   │         │
     │         │  authRepository.        │         │
     │         │  isUserLoggedIn()       │         │
     │         │         ↓                │         │
     │         │    If TRUE  → Sync      │         │
     │         │    If FALSE → Skip      │         │
     │         │                         │         │
┌────┴─────────┴─────────────────────────┴─────────┴───────────────┐
│                       Data Layer                                  │
├───────────────────────────────────────────────────────────────────┤
│  GitaDailyDao  │  GitaDatabase  │  FirebaseAuth  │  Firestore    │
│   (RoomDB)     │    (Room)      │  (Firebase)    │  (Firebase)   │
└───────────────────────────────────────────────────────────────────┘

Key Flow:
1. UI Layer checks auth state to determine which icon to show
2. ViewModels call Repository methods
3. GitaRepository checks isUserLoggedIn() before ANY Firebase operation
4. If logged in: Update local + remote
5. If logged out: Update local only
```

## Current State Analysis

### Existing Components
1. **AuthRepository**: Handles Firebase authentication (Email, Phone, Google)
2. **GitaRepository**: Manages local (RoomDB) and remote (Firestore) data sync
3. **MainViewModel**: Determines start destination (Signup vs Home)
4. **Skip Auth Feature**: Users can skip authentication (stored in SharedPreferences)

### Current Issues Identified
1. **No user profile storage**: User name is not persisted after signup
2. **Incomplete sync logic**: `syncOnLogin()` clears all local data and replaces with remote (destructive)
3. **No merge strategy**: When user has local data before login, it's lost
4. **No logout data handling**: Logout clears local data but doesn't preserve it for re-login
5. **Skip auth creates orphaned data**: Data created while skipped auth has no user association
6. **No user profile management**: No way to view/edit user profile

---

## Scenario Analysis & Expected Behavior

### Scenario 1: Fresh Install → User Immediately Registers

**Flow:**
1. App launches → No Firebase user → No local data → Navigate to Signup
2. User completes signup (Email/Phone/Google)
3. User enters name (if not from Google)
4. Navigate to Home

**Expected Behavior:**
- ✅ Create Firebase user account
- ✅ Store user profile (name, email, phone) in Firestore: `users/{userId}/profile`
- ✅ Store user profile locally (DataStore/SharedPreferences)
- ✅ Initialize empty remote Firestore collection: `users/{userId}/gita_daily_entries`
- ✅ Initialize empty local RoomDB
- ✅ Show Home screen with empty stats
- ✅ Profile section shows user name

**Data State:**
- Local DB: Empty
- Remote DB: Empty
- User Profile: Stored (remote + local)

---

### Scenario 2: Fresh Install → User Uses App (Populates Local DB) → Registers

**Flow:**
1. App launches → No Firebase user → Navigate to Signup
2. User clicks "Skip" → Navigate to Home
3. User distributes Gitas → Local DB populated (e.g., 5 Hindi, 3 English entries)
4. User later decides to register (via Profile/Settings)
5. User completes signup
6. Navigate to Home

**Expected Behavior:**
- ✅ Create Firebase user account
- ✅ Store user profile (remote + local)
- ✅ **CRITICAL**: Merge local data with remote
  - If remote is empty → Push all local data to remote
  - If remote has data → Use timestamp-based merge (per-field comparison)
- ✅ After merge, sync to ensure consistency
- ✅ Show Home screen with merged stats
- ✅ Profile section shows user name

**Data State:**
- Local DB: Has entries (5 Hindi, 3 English)
- Remote DB: After merge, has same entries
- User Profile: Stored (remote + local)

**Merge Strategy:**
```
1. Get all local entries
2. Get all remote entries (will be empty for new user)
3. For each local entry:
   - If remote doesn't have this date → Push local entry
   - If remote has this date → Merge using timestamps (per-field)
4. After push, perform full sync to ensure consistency
```

---

### Scenario 3: Existing User + Fresh Install

**Flow:**
1. User previously registered and used app on Device A
2. User installs app on Device B (fresh install)
3. App launches → No Firebase user → Navigate to Signup
4. User logs in (Email/Phone/Google) with existing credentials
5. Navigate to Home

**Expected Behavior:**
- ✅ Authenticate with Firebase (existing user)
- ✅ Fetch user profile from Firestore: `users/{userId}/profile`
- ✅ Store profile locally
- ✅ **CRITICAL**: Pull all remote data
  - Clear local DB (it's empty anyway)
  - Fetch all entries from `users/{userId}/gita_daily_entries`
  - Insert into local RoomDB
- ✅ Perform sync to ensure consistency
- ✅ Show Home screen with remote stats
- ✅ Profile section shows user name from profile

**Data State:**
- Local DB: After pull, has all remote entries
- Remote DB: Has all previous entries
- User Profile: Fetched and stored locally

**Sync Strategy:**
```
1. Clear local DB (fresh install = empty anyway)
2. Fetch all remote entries
3. Insert remote entries into local DB
4. Perform full sync (will be no-op since local = remote)
```

---

### Scenario 4: Existing User → Uninstall/Logout → Uses App Again → Re-login

**Flow:**
1. User is logged in and using app (Device A)
2. User logs out OR uninstalls app
3. User uses app again (either after logout or reinstall)
4. User creates local data (e.g., 10 Hindi, 5 English entries)
5. User decides to login again
6. User authenticates with same credentials
7. Navigate to Home

**Expected Behavior:**

#### Sub-scenario 4A: Logout (App Still Installed)
- ✅ On logout: Clear local DB (current behavior)
- ✅ On logout: Clear local user profile
- ✅ On logout: Keep Firebase session cleared
- ✅ User can use app in "skip auth" mode
- ✅ When re-login: Merge local data with remote

#### Sub-scenario 4B: Uninstall (App Removed)
- ✅ On uninstall: All local data lost (OS behavior)
- ✅ User reinstalls → Fresh install
- ✅ User uses app in "skip auth" mode → Creates local data
- ✅ When re-login: Merge local data with remote

**Re-login Behavior:**
- ✅ Authenticate with Firebase
- ✅ Fetch user profile from remote
- ✅ **CRITICAL**: Merge local data with remote
  - Get all local entries (created while logged out)
  - Get all remote entries (from previous sessions)
  - Merge using timestamp-based per-field comparison
  - Push merged data to remote
  - Update local with merged data
- ✅ Show Home screen with merged stats
- ✅ Profile section shows user name

**Data State:**
- Local DB: Has entries created while logged out (10 Hindi, 5 English)
- Remote DB: Has entries from previous sessions
- After merge: Both local and remote have merged data

**Merge Strategy:**
```
1. Get all local entries (created while logged out)
2. Get all remote entries (from previous sessions)
3. For each date:
   - If only local exists → Push to remote
   - If only remote exists → Pull to local
   - If both exist → Merge per-field using timestamps:
     * Hindi: Use newer timestamp (local vs remote)
     * English: Use newer timestamp (local vs remote)
4. Update both local and remote with merged data
5. Perform full sync to ensure consistency
```

---

### Scenario 5: Existing Normal User Using App

**Flow:**
1. User is logged in
2. User uses app normally (distributes Gitas)
3. App syncs periodically or on launch

**Expected Behavior:**
- ✅ User is authenticated (Firebase session active)
- ✅ User profile is available (local + remote)
- ✅ Data operations (increment, edit, delete) sync to remote immediately
- ✅ Periodic sync ensures consistency
- ✅ Profile section shows user name
- ✅ User can view/edit profile
- ✅ User can logout (clears local data)

**Data State:**
- Local DB: Has current entries
- Remote DB: Has same entries (synced)
- User Profile: Available

**Sync Strategy:**
```
1. On app launch: Perform background sync
2. On data change: Immediate sync to remote
3. Periodic sync: Every N minutes or on app resume
4. Sync uses timestamp-based per-field merge
```

---

## UI Behavior Design

### Logged In Users (Authenticated)

**Key Behavior:**
- ✅ **Both local RoomDB and remote Firestore active**
- ✅ Sync on app launch
- ✅ All data operations update local DB immediately
- ✅ Remote sync happens on next app launch
- ✅ Data backed up to cloud

**Home Screen:**
- ✅ Show user name in header (from profile)
- ✅ Show distribution stats (from local RoomDB)
- ✅ Show action buttons (Hindi/English) - updates local DB
- ✅ Show History button
- ✅ Show **Profile** button (replaces "Sign Up" button)

**Profile Screen (New):**
- ✅ Display user name (editable)
- ✅ Display email/phone (read-only, from Firebase Auth)
- ✅ Display authentication method (Email/Phone/Google)
- ✅ Display user ID (optional, for debugging)
- ✅ Last sync timestamp (optional)
- ✅ Logout button → Confirmation dialog
- ✅ Delete account button (optional)

**History Screen:**
- ✅ Show all entries (from local RoomDB)
- ✅ Edit/Delete functionality (updates local DB)
- ✅ Optional: Show cloud backup indicator

**Edit Screen:**
- ✅ Edit daily entries (updates local RoomDB)
- ✅ Changes will sync on next app launch

### Logged Out Users (Guest Mode - Skip Auth)

**Key Behavior:**
- ⚠️ **NO Firebase operations at all**
- ✅ All data operations are local RoomDB only
- ✅ Fast and simple, no network calls
- ✅ Clear UI indication that data is not backed up

**Home Screen:**
- ✅ Show "Guest User" or empty name section
- ✅ Show distribution stats (local RoomDB)
- ✅ Show action buttons (Hindi/English) - works on local DB
- ✅ Show History button - shows local data
- ✅ Show "Sign Up / Login" button (replaces Profile button)
- ✅ Optional: Show small banner: "📱 Local Mode - Sign up to backup data"

**Signup/Login Screen:**
- ✅ Show signup/login options
- ✅ Preview current local stats: "You have X Gitas distributed locally"
- ✅ Message: "Sign up to backup your data to the cloud"

**History Screen:**
- ✅ Show all local entries (RoomDB)
- ✅ Edit/Delete functionality (local RoomDB only)
- ✅ Optional: Small indicator showing local-only mode

**Edit Screen:**
- ✅ Edit daily entries (local RoomDB only)
- ✅ No remote sync operations

---

## Data Consistency & Sync Logic

### Sync Strategy Overview

**Key Principle: Two User Types**

1. **Logged Out Users (Guest Mode)**
   - Local RoomDB ONLY
   - NO Firebase/Firestore operations
   - Data stays on device
   - Simple and fast

2. **Logged In Users (Authenticated)**
   - Local RoomDB + Remote Firestore
   - Sync on app launch
   - Data backed up to cloud

**Two Types of Sync:**

1. **On Login/Signup (Initial Sync)**
   - Push ALL local data to Firebase
   - Then merge with remote (if remote has data)
   - Use timestamp-based per-field comparison
   - Ensure both local and remote have merged data

2. **On App Launch (Regular Sync)**
   - Only for logged in users
   - Compare local and remote using timestamps
   - Push/pull all records at once
   - Update both local and remote

### Timestamp-Based Merge Algorithm

```kotlin
fun mergeEntries(local: GitaDailyEntry, remote: GitaDailyEntry): GitaDailyEntry {
    // For Hindi field
    val hindi = when {
        remote.hindiLocalTimestamp > local.hindiLocalTimestamp -> remote.hindi
        local.hindiLocalTimestamp > remote.hindiLocalTimestamp -> local.hindi
        else -> maxOf(local.hindi, remote.hindi) // If equal, take max (safety)
    }
    
    // For English field
    val english = when {
        remote.englishLocalTimestamp > local.englishLocalTimestamp -> remote.english
        local.englishLocalTimestamp > remote.englishLocalTimestamp -> local.english
        else -> maxOf(local.english, remote.english) // If equal, take max (safety)
    }
    
    // Update timestamps to max of both
    val hindiTs = maxOf(local.hindiLocalTimestamp, remote.hindiLocalTimestamp)
    val englishTs = maxOf(local.englishLocalTimestamp, remote.englishLocalTimestamp)
    
    return local.copy(
        hindi = hindi,
        english = english,
        hindiLocalTimestamp = hindiTs,
        englishLocalTimestamp = englishTs
    )
}
```

### Implementation Strategy: Conditional Firebase Operations

**Key Insight:** GitaRepository must check authentication state before ANY Firebase operation.

```kotlin
class GitaRepository(
    private val gitaDailyDao: GitaDailyDao,
    private val remoteRepository: FirebaseGitaRepository,
    private val authRepository: AuthRepository, // ADD THIS
    private val coroutineScope: CoroutineScope
) {
    
    /**
     * Check if user is logged in before ANY Firebase operation
     */
    private fun isUserLoggedIn(): Boolean {
        return authRepository.isUserLoggedIn()
    }
    
    /**
     * Increment operations: Always update local, conditionally update remote
     */
    suspend fun incrementHindiCount() {
        val todayKey = GitaDailyEntry.getTodayDateKey()
        val currentTime = System.currentTimeMillis()

        // Always update local DB
        val existingEntry = gitaDailyDao.getEntryByDate(todayKey)
        if (existingEntry != null) {
            val updatedEntry = existingEntry.copy(
                hindi = existingEntry.hindi + 1,
                hindiLocalTimestamp = currentTime
            )
            gitaDailyDao.updateEntry(updatedEntry)
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                remoteRepository.updateDailyEntry(updatedEntry)
            }
        } else {
            val newEntry = GitaDailyEntry(
                date = todayKey,
                hindi = 1,
                english = 0,
                hindiLocalTimestamp = currentTime,
                englishLocalTimestamp = 0
            )
            gitaDailyDao.insertEntry(newEntry)
            
            // ONLY sync to remote if user is logged in
            if (isUserLoggedIn()) {
                remoteRepository.setDailyEntry(newEntry)
            }
        }
    }
    
    // Same pattern for incrementEnglishCount, updateHindiCountForDate, etc.
}
```

### Sync on Login/Signup Flow

```kotlin
suspend fun syncOnLogin() {
    // This is called ONLY when user logs in/signs up
    // At this point, user is authenticated
    
    // 1. Get all local entries (created while logged out)
    val localEntries = gitaDailyDao.getAllEntries()
    
    // 2. Push ALL local entries to Firebase
    if (localEntries.isNotEmpty()) {
        localEntries.forEach { entry ->
            remoteRepository.setDailyEntry(entry)
        }
    }
    
    // 3. Get remote entries (might have data from previous sessions)
    val remoteEntries = remoteRepository.getAllDailyEntries()
    
    // 4. If remote has data, merge with local
    if (remoteEntries.isNotEmpty()) {
        mergeLocalAndRemote(localEntries, remoteEntries)
    }
    
    // 5. Final sync to ensure consistency
    syncOnAppLaunch()
}

suspend fun syncOnAppLaunch() {
    // This is called on every app launch
    // ONLY proceed if user is logged in
    if (!isUserLoggedIn()) {
        return // Skip sync for logged out users
    }
    
    // Get both local and remote
    val localEntries = gitaDailyDao.getAllEntries()
    val remoteEntries = remoteRepository.getAllDailyEntries()
    
    // Merge and update both sides
    mergeLocalAndRemote(localEntries, remoteEntries)
}

private suspend fun mergeLocalAndRemote(
    localEntries: List<GitaDailyEntry>,
    remoteEntries: List<GitaDailyEntry>
) {
    // Create maps for easier lookup
    val localMap = localEntries.associateBy { it.date }
    val remoteMap = remoteEntries.associateBy { it.date }
    
    // Get all unique dates
    val allDates = (localMap.keys + remoteMap.keys).toSet()
    
    for (date in allDates) {
        val local = localMap[date]
        val remote = remoteMap[date]
        
        when {
            // Case 1: Only local exists → Push to remote
            local != null && remote == null -> {
                remoteRepository.setDailyEntry(local)
            }
            
            // Case 2: Only remote exists → Pull to local
            local == null && remote != null -> {
                gitaDailyDao.insertEntry(remote)
            }
            
            // Case 3: Both exist → Merge per field
            local != null && remote != null -> {
                val merged = mergeEntries(local, remote)
                
                // Update both if changed
                if (merged != local) {
                    gitaDailyDao.updateEntry(merged)
                }
                if (merged != remote) {
                    remoteRepository.updateDailyEntry(merged)
                }
            }
        }
    }
}
```

### Detailed Merge Algorithm Pseudocode

```
For each daily entry (date):
    
    IF (local exists AND remote doesn't exist):
        → Push local entry to remote
        → Done
    
    IF (remote exists AND local doesn't exist):
        → Pull remote entry to local
        → Done
    
    IF (both local and remote exist):
        → Compare Hindi field:
            IF (local.hindiTimestamp > remote.hindiTimestamp):
                → Use local.hindi value
            ELSE IF (remote.hindiTimestamp > local.hindiTimestamp):
                → Use remote.hindi value
            ELSE (timestamps equal):
                → Use max(local.hindi, remote.hindi) as safety
        
        → Compare English field:
            IF (local.englishTimestamp > remote.englishTimestamp):
                → Use local.english value
            ELSE IF (remote.englishTimestamp > local.englishTimestamp):
                → Use remote.english value
            ELSE (timestamps equal):
                → Use max(local.english, remote.english) as safety
        
        → Create merged entry with winning values
        → Update local DB if changed
        → Update remote DB if changed
        → Done
```

---

## User Profile Management

### Profile Data Structure

**Remote (Firestore):**
```
users/{userId}/
  profile/
    name: String
    email: String?
    phone: String?
    authMethod: String (EMAIL/PHONE/GOOGLE)
    createdAt: Timestamp
    updatedAt: Timestamp
```

**Local (DataStore/SharedPreferences):**
```
user_profile_name: String
user_profile_email: String?
user_profile_phone: String?
user_profile_auth_method: String
```

### Profile Operations

1. **On Signup:**
   - Create profile in Firestore
   - Store profile locally

2. **On Login:**
   - Fetch profile from Firestore
   - Update local profile

3. **On Profile Update:**
   - Update Firestore profile
   - Update local profile
   - Update Firebase user display name (if name changed)

4. **On Logout:**
   - Clear local profile
   - Keep remote profile (for re-login)

---

## Logout Behavior

### What Happens on Logout

1. **Clear Firebase Session:**
   - `auth.signOut()`
   - `googleSignInClient.signOut()`

2. **KEEP Local Data (Important Change):**
   - ✅ **DO NOT clear RoomDB** - Keep all daily entries
   - ✅ Clear local user profile
   - ✅ Clear login state flag
   - **Rationale:** User can continue using app in local mode, retaining their distribution records

3. **Keep Remote Data:**
   - Remote Firestore data remains (for re-login)
   - User can re-login and retrieve cloud data

4. **Navigate to Home:**
   - User continues using app in "guest mode"
   - Show "Sign Up / Login" button (replaces Profile button)
   - Local data is still visible and usable

### Logout Confirmation

- Show confirmation dialog: "Are you sure you want to logout? You'll continue in local mode. Your data will remain on this device and you can re-login anytime to sync with the cloud."

### Re-login After Logout

- User logs back in with same credentials
- App pushes ALL local data to Firebase (including data created while logged out)
- App merges with remote data
- User gets combined data from both sources

---

## Edge Cases & Error Handling

### Edge Case 1: Network Failure During Signup
- **Behavior:** Store user locally, mark as "pending sync"
- **Recovery:** On next app launch with network, sync profile to remote

### Edge Case 2: Network Failure During Login
- **Behavior:** Allow login if Firebase auth succeeds, but show warning about sync failure
- **Recovery:** Retry sync in background, show notification when sync completes

### Edge Case 3: Conflicting Data During Merge
- **Behavior:** Use timestamp-based merge (newer wins)
- **Fallback:** If timestamps are equal, use max value (safety)

### Edge Case 4: User Deletes Account
- **Behavior:** 
  - Delete Firestore user data
  - Clear local data
  - Navigate to Signup screen

### Edge Case 5: Multiple Devices
- **Behavior:** 
  - Each device syncs independently
  - Timestamp-based merge ensures consistency
  - Last write wins per field

---

## Implementation Checklist

### Phase 1: User Profile Management
- [ ] Create `UserProfile` data class
- [ ] Create local profile storage using DataStore or SharedPreferences
- [ ] Store profile in Firestore: `users/{userId}/profile` document
- [ ] Update `AuthRepository` to handle profile creation/fetch/update
- [ ] Create `ProfileScreen.kt` composable
- [ ] Create `ProfileViewModel.kt` with profile state management
- [ ] Update `HomeScreen.kt`:
  - Show user name if logged in, "Guest" if logged out
  - Show "Profile" icon button if logged in
  - Show "Sign Up" icon button if logged out

### Phase 2: Enhanced Sync Logic
- [ ] Add `authRepository` dependency to `GitaRepository`
- [ ] Update ALL data operations in `GitaRepository` to check `isUserLoggedIn()`
- [ ] Update `incrementHindiCount()` and `incrementEnglishCount()` to conditionally sync
- [ ] Update `updateHindiCountForDate()` and `updateEnglishCountForDate()` to conditionally sync
- [ ] Update `clearHindiCountForDate()` and `clearEnglishCountForDate()` to conditionally sync
- [ ] Update `deleteEntry()` to conditionally sync
- [ ] Rewrite `syncOnLogin()` to push ALL local data first, then merge
- [ ] Create `syncOnAppLaunch()` that checks auth state before syncing
- [ ] Update `MainViewModel` or `HomeViewModel` to call `syncOnAppLaunch()` on init
- [ ] Update `clearOnLogout()` to NOT clear local RoomDB (only clear profile)
- [ ] Handle network failures gracefully (try-catch blocks)

### Phase 3: Navigation Updates
- [ ] Add `Profile` screen route to `Screen.kt`
- [ ] Update `MainActivity.kt` navigation graph to include Profile route
- [ ] Update navigation from HomeScreen:
  - If logged in → Navigate to Profile
  - If logged out → Navigate to Signup

### Phase 4: UI Updates
- [ ] Update `HomeScreen.kt`:
  - Add logic to check `authRepository.isUserLoggedIn()`
  - Show Profile icon if logged in, Sign Up icon if logged out
  - Show user name from profile if logged in, "Guest" if logged out
- [ ] Create `ProfileScreen.kt` composable:
  - Display user info (name, email/phone, auth method)
  - Edit name functionality
  - Logout button with confirmation
- [ ] Optional: Add banner to History/Edit screens for logged out users
- [ ] Optional: Add sync status indicator

### Phase 5: Koin DI Updates
- [ ] Update `AppModule.kt`:
  - Add `UserProfilePreferences` singleton (for local profile storage)
  - Update `GitaRepository` factory to include `authRepository` dependency
  - Add `ProfileViewModel` factory

### Phase 6: Testing
- [ ] Test Scenario 1: Fresh install → Immediate register
- [ ] Test Scenario 2: Fresh install → Use app → Register
- [ ] Test Scenario 3: Existing user → Fresh install
- [ ] Test Scenario 4: Logout → Use app → Re-login
- [ ] Test Scenario 5: Normal usage
- [ ] Test edge cases (network failures, conflicts, etc.)

---

## Decisions Made

1. **Skip Auth Feature:** ✅ KEEP IT
   - Users can use app without authentication
   - Data stored locally only (no Firebase operations)
   - Clear UI indication that data is local-only

2. **Profile Screen:** ✅ SEPARATE SCREEN
   - For logged in users: Replace "Signup" button with "Profile" button in HomeScreen
   - For logged out users: Show "Sign Up / Login" button

3. **Sync Frequency:** ✅ ON APP LAUNCH ONLY
   - Sync only when app starts
   - No periodic background sync
   - No real-time sync during app usage

4. **Offline Queue:** ✅ NOT REQUIRED
   - Simple timestamp comparison
   - Push/pull all records at once during sync
   - No complex queue management

5. **User Types:** ✅ TWO DISTINCT TYPES
   - **Logged Out Users:** Local DB only, NO Firebase operations
   - **Logged In Users:** Local + Remote DB, synced on launch

6. **Login Transition:** ✅ PUSH ALL LOCAL DATA
   - When user logs in, push ALL local records to Firebase
   - Then continue normal sync behavior

---

## Summary Data Flow Table

| Scenario | Local DB | Remote DB | Sync Behavior | UI State |
|----------|----------|-----------|---------------|----------|
| **Fresh install → Immediate register** | Empty → Empty | Empty → Empty | No sync needed | Logged in, Profile button |
| **Fresh install → Use app → Register** | Has data → Has data | Empty → Has data | Push ALL local to remote, then merge | Logged in, Profile button |
| **Existing user → Fresh install → Login** | Empty → Has data | Has data → Has data | Pull ALL remote to local | Logged in, Profile button |
| **Logout → Use app → Re-login** | Has data → Has data | Has data → Has data | Push ALL local to remote, then merge | Logged in, Profile button |
| **Logged out user (Guest)** | Has data | NO ACCESS | NO sync | Logged out, Sign Up button |
| **Logged in user (Normal)** | Has data | Has data | Sync on app launch | Logged in, Profile button |

## Summary

This design ensures:
- ✅ **Zero Firebase operations for logged out users** - Fast and simple local-only mode
- ✅ **No data loss during login/signup** - All local data is pushed to cloud
- ✅ **Proper merge strategy** - Timestamp-based per-field comparison
- ✅ **Clear UI distinction** - Profile button vs Sign Up button
- ✅ **User profile management** - Stored locally and in Firestore
- ✅ **Data retention on logout** - Local data is NOT cleared, user can continue in guest mode
- ✅ **Graceful error handling** - Network failures don't break the app
- ✅ **Production-ready sync logic** - Simple, predictable, and reliable

The key innovations:
1. **Conditional Firebase operations** - Check auth state before ANY remote call
2. **Push-first-then-merge on login** - Ensures no local data is lost
3. **Sync only on app launch** - Simple and efficient, no complex background jobs
4. **Logout doesn't clear local data** - User can continue using app in guest mode

---

## Critical Implementation Notes

### 1. Thread Safety
- All sync operations must run on background threads (suspend functions)
- Use `viewModelScope.launch` or `coroutineScope.launch`
- Never block the UI thread

### 2. Error Handling
```kotlin
try {
    remoteRepository.updateDailyEntry(entry)
} catch (e: Exception) {
    // Log error but don't crash
    Log.e("GitaRepository", "Failed to sync entry", e)
    // Continue with local operations
}
```

### 3. Network State
- Don't assume network is always available
- Wrap all Firebase operations in try-catch
- If sync fails, local data is still safe
- Next app launch will retry sync

### 4. Timestamp Precision
- Use `System.currentTimeMillis()` for timestamps
- Timestamps must be Long (milliseconds since epoch)
- Don't use `Date()` or `Calendar()` directly in comparisons

### 5. Firebase Security Rules
```javascript
// Firestore security rules for users/{userId}/gita_daily_entries
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/gita_daily_entries/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    match /users/{userId}/profile {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

### 6. Profile Name Validation
- Minimum 2 characters
- Maximum 50 characters
- Trim whitespace
- No empty strings

### 7. Logout Considerations
- User might have unsaved changes
- Show confirmation dialog
- Clarify that local data is kept
- Don't surprise users

### 8. App Launch Sync Timing
- Call `syncOnAppLaunch()` in `HomeViewModel.init` or `MainViewModel.init`
- Don't block app startup
- Run sync in background
- Show loading indicator only if sync takes > 2 seconds

### 9. Data Migration
- Existing users might have old data format
- Ensure backward compatibility
- Test with existing production data

### 10. Testing Checklist
- [ ] Test with no network
- [ ] Test with slow network
- [ ] Test rapid login/logout
- [ ] Test multiple devices same account
- [ ] Test data conflicts (edit on two devices while offline)
- [ ] Test fresh install
- [ ] Test uninstall/reinstall
- [ ] Test guest mode usage
- [ ] Test profile editing
- [ ] Test logout confirmation

---

## Potential Issues & Solutions

### Issue 1: User Logs Out Mid-Sync
**Solution:** Check auth state before each Firebase operation. If logout happens mid-sync, remaining operations are skipped.

### Issue 2: Data Loss During Uninstall
**Solution:** Can't prevent (OS behavior). Encourage users to login for cloud backup.

### Issue 3: Sync Takes Too Long on Launch
**Solution:** 
- Show subtle loading indicator
- Don't block UI
- Sync in background
- User can still use app while syncing

### Issue 4: Conflicting Edits on Multiple Devices
**Solution:** 
- Timestamp-based merge handles this
- Newer edit wins per field
- If timestamps equal, use max value

### Issue 5: User Deletes App Data (Settings → Clear Data)
**Solution:** 
- Same as fresh install
- Local data lost
- On re-login, pull remote data

### Issue 6: Firebase Quota Limits
**Solution:** 
- Batch operations where possible
- Sync only on launch (not on every change)
- Monitor Firebase usage

### Issue 7: Profile Name Not Syncing
**Solution:** 
- Profile is separate from Gita data
- Stored in different Firestore collection
- Has its own sync logic

---

## Questions to Clarify Before Implementation

1. **Logout Data Retention - CONFIRMED:**
   - ✅ Keep local data on logout
   - User can continue in guest mode

2. **Profile Picture - OPEN:**
   - Should we support profile pictures?
   - Recommendation: Skip for v1, add in v2

3. **Multiple Device Sync - CONFIRMED:**
   - ✅ Timestamp-based merge
   - Newer edit wins

4. **Data Export - OPEN:**
   - Should users be able to export their data?
   - Recommendation: Add CSV export in Profile screen

5. **Account Deletion - OPEN:**
   - What happens to user data?
   - Recommendation: Immediate deletion from Firestore, clear local DB

6. **Sync Status Indicator - OPTIONAL:**
   - Show sync status in UI?
   - Recommendation: Optional, add if time permits

7. **Offline Banner - OPTIONAL:**
   - Show banner when offline?
   - Recommendation: Optional, add if time permits

---

## Ready to Implement - File Modification Summary

### Files to Create (New)
1. **`UserProfile.kt`** - Data class for user profile
2. **`UserProfilePreferences.kt`** - Local storage for user profile (DataStore or SharedPreferences)
3. **`ProfileScreen.kt`** - Composable UI for profile screen
4. **`ProfileViewModel.kt`** - ViewModel for profile screen
5. **`ProfileState.kt`** - UI state for profile screen
6. **`ProfileIntent.kt`** - User intents for profile screen

### Files to Modify (Existing)
1. **`GitaRepository.kt`**
   - Add `authRepository` dependency
   - Add `isUserLoggedIn()` check before ALL Firebase operations
   - Update `incrementHindiCount()` and `incrementEnglishCount()`
   - Update `updateHindiCountForDate()` and `updateEnglishCountForDate()`
   - Update `clearHindiCountForDate()` and `clearEnglishCountForDate()`
   - Update `deleteEntry()`
   - Rewrite `syncOnLogin()` to push all local data first
   - Create `syncOnAppLaunch()` with auth check
   - Update `clearOnLogout()` to NOT clear RoomDB

2. **`HomeScreen.kt`**
   - Add logic to check auth state
   - Show "Profile" icon if logged in, "Sign Up" icon if logged out
   - Update `onNavigateToSignup` to `onNavigateToProfileOrSignup`
   - Show user name if logged in, "Guest" if logged out

3. **`HomeViewModel.kt`**
   - Add `authRepository` dependency
   - Add `userProfile` flow to display name
   - Call `gitaRepository.syncOnAppLaunch()` in init
   - Add function to get auth state

4. **`AuthRepository.kt`**
   - Add `getCurrentUserProfile()` function
   - Add `updateUserProfile()` function
   - Add `deleteAccount()` function (optional)
   - Update `signOut()` to NOT call `gitaRepository.clearOnLogout()`

5. **`AppModule.kt`**
   - Add `UserProfilePreferences` singleton
   - Update `GitaRepository` factory to include `authRepository`
   - Add `ProfileViewModel` factory

6. **`Screen.kt`**
   - Add `object Profile : Screen("profile")`

7. **`MainActivity.kt`**
   - Add `Profile` route to navigation graph
   - Update navigation logic from HomeScreen

8. **`FirebaseGitaRepository.kt`**
   - Ensure all operations use `users/{userId}/gita_daily_entries` collection
   - Add error handling for all operations

### Implementation Order

**Phase 1: User Profile (No Breaking Changes)**
1. Create `UserProfile.kt`, `UserProfilePreferences.kt`
2. Update `AuthRepository.kt` to store/fetch profile
3. Test profile storage locally

**Phase 2: Profile Screen (New Feature)**
1. Create `ProfileScreen.kt`, `ProfileViewModel.kt`, `ProfileState.kt`, `ProfileIntent.kt`
2. Add Profile route to navigation
3. Test profile screen in isolation

**Phase 3: Conditional Sync (Critical)**
1. Update `GitaRepository.kt` with auth checks
2. Update all data operations
3. Test logged in vs logged out behavior
4. Test sync on login/launch

**Phase 4: UI Integration**
1. Update `HomeScreen.kt` to show correct button
2. Update `HomeViewModel.kt` to provide auth state
3. Update navigation logic
4. Test complete user flow

**Phase 5: Testing & Polish**
1. Test all scenarios from analysis
2. Add loading indicators
3. Add error handling
4. Test network failures
5. Test multiple devices

### Estimated Effort
- Phase 1: 2-3 hours
- Phase 2: 3-4 hours
- Phase 3: 4-5 hours (critical, requires careful testing)
- Phase 4: 2-3 hours
- Phase 5: 4-6 hours (thorough testing)
- **Total: 15-21 hours**

---

## Final Checklist Before Implementation

- [x] All scenarios analyzed
- [x] Expected behavior documented
- [x] Sync strategy defined
- [x] UI behavior specified
- [x] Data flow mapped
- [x] Edge cases identified
- [x] Implementation checklist created
- [x] File modification list created
- [ ] Get user confirmation on open questions
- [ ] Begin implementation

