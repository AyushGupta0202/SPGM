package spog.krsna.sp_gm.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.identity.SignInClient
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import spog.krsna.sp_gm.data.local.UserProfilePreferences
import spog.krsna.sp_gm.data.model.UserProfile
import java.util.concurrent.TimeUnit

class AuthRepository(
    private val context: Context,
    private val profilePreferences: UserProfilePreferences
) {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val prefs: SharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    private val googleSignInClient: GoogleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.resources.getString(context.resources.getIdentifier("default_web_client_id", "string", context.packageName)))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun isUserLoggedIn(): Boolean = auth.currentUser != null

    fun saveLoginState() {
        prefs.edit().putBoolean("is_logged_in", true).apply()
    }

    fun clearLoginState() {
        prefs.edit().putBoolean("is_logged_in", false).apply()
    }

    fun shouldSkipAuth(): Boolean = prefs.getBoolean("skip_auth", false)

    fun setSkipAuth(skip: Boolean) {
        prefs.edit().putBoolean("skip_auth", skip).apply()
    }

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            result.user?.let {
                saveLoginState()
                Result.success(it)
            } ?: Result.failure(Exception("Sign in failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            result.user?.let {
                saveLoginState()
                Result.success(it)
            } ?: Result.failure(Exception("Sign up failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(account: GoogleSignInAccount): Result<FirebaseUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            val result = auth.signInWithCredential(credential).await()
            result.user?.let {
                saveLoginState()
                Result.success(it)
            } ?: Result.failure(Exception("Google sign in failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getGoogleSignInIntent(): android.content.Intent = googleSignInClient.signInIntent

    fun sendPhoneVerificationCode(
        phoneNumber: String,
        activity: android.app.Activity,
        callback: PhoneAuthProvider.OnVerificationStateChangedCallbacks
    ) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callback)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    suspend fun signInWithPhoneCredential(credential: PhoneAuthCredential): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithCredential(credential).await()
            result.user?.let {
                saveLoginState()
                Result.success(it)
            } ?: Result.failure(Exception("Phone sign in failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        auth.signOut()
        googleSignInClient.signOut()
        clearLoginState()
        profilePreferences.clearProfile()
    }
    
    // ===== Profile Management =====
    
    /**
     * Get current user profile from local storage
     */
    fun getCurrentUserProfile(): UserProfile? {
        return profilePreferences.getProfile()
    }
    
    /**
     * Save user profile to both local storage and Firestore
     */
    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        return try {
            // Save locally
            profilePreferences.saveProfile(profile)
            
            // Save to Firestore if user is logged in
            if (isUserLoggedIn()) {
                val userId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
                
                val profileData = hashMapOf(
                    "name" to profile.name,
                    "authMethod" to profile.authMethod.name,
                    "updatedAt" to com.google.firebase.Timestamp.now()
                )
                
                firestore.collection("users")
                    .document(userId)
                    .collection("profile")
                    .document("data")
                    .set(profileData)
                    .await()
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Fetch user profile from Firestore and save locally
     */
    suspend fun fetchUserProfileFromRemote(): Result<UserProfile> {
        return try {
            val userId = auth.currentUser?.uid ?: return Result.failure(Exception("User not logged in"))
            
            val document = firestore.collection("users")
                .document(userId)
                .collection("profile")
                .document("data")
                .get()
                .await()
            
            if (document.exists()) {
                val name = document.getString("name") ?: ""
                val authMethodString = document.getString("authMethod") ?: "UNKNOWN"
                
                val authMethod = try {
                    UserProfile.AuthMethod.valueOf(authMethodString)
                } catch (e: Exception) {
                    UserProfile.AuthMethod.UNKNOWN
                }
                
                val profile = UserProfile(name, authMethod)
                profilePreferences.saveProfile(profile)
                
                Result.success(profile)
            } else {
                Result.failure(Exception("Profile not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update user profile name
     */
    suspend fun updateUserName(newName: String): Result<Unit> {
        val currentProfile = getCurrentUserProfile() ?: return Result.failure(Exception("No profile found"))
        val updatedProfile = currentProfile.copy(name = newName)
        return saveUserProfile(updatedProfile)
    }
}

