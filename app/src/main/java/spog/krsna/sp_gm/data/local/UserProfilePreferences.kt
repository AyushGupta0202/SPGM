package spog.krsna.sp_gm.data.local

import android.content.Context
import android.content.SharedPreferences
import spog.krsna.sp_gm.data.model.UserProfile

class UserProfilePreferences(context: Context) {
    private val prefs: SharedPreferences = 
        context.getSharedPreferences("user_profile_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_AUTH_METHOD = "auth_method"
    }
    
    fun saveProfile(profile: UserProfile) {
        prefs.edit()
            .putString(KEY_USER_NAME, profile.name)
            .putString(KEY_AUTH_METHOD, profile.authMethod.name)
            .apply()
    }
    
    fun getProfile(): UserProfile? {
        val name = prefs.getString(KEY_USER_NAME, null) ?: return null
        val authMethodString = prefs.getString(KEY_AUTH_METHOD, null) ?: return null
        
        val authMethod = try {
            UserProfile.AuthMethod.valueOf(authMethodString)
        } catch (e: Exception) {
            UserProfile.AuthMethod.UNKNOWN
        }
        
        return UserProfile(name, authMethod)
    }
    
    fun clearProfile() {
        prefs.edit()
            .remove(KEY_USER_NAME)
            .remove(KEY_AUTH_METHOD)
            .apply()
    }
    
    fun hasProfile(): Boolean {
        return prefs.contains(KEY_USER_NAME)
    }
}

