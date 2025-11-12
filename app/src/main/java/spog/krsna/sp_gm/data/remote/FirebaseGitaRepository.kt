package spog.krsna.sp_gm.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.Timestamp
import kotlinx.coroutines.tasks.await
import spog.krsna.sp_gm.data.model.GitaDailyEntry
import java.util.Date

class FirebaseGitaRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun getUserId(): String? = auth.currentUser?.uid
    
    private fun getCollectionPath(): String {
        val userId = getUserId() ?: throw IllegalStateException("User not authenticated")
        return "users/$userId/gita_daily_entries"
    }
    
    /**
     * Get all daily entries from remote
     */
    suspend fun getAllDailyEntries(): List<GitaDailyEntry> {
        val userId = getUserId() ?: return emptyList()
        return try {
            val snapshot = firestore.collection("users")
                .document(userId)
                .collection("gita_daily_entries")
                .get()
                .await()
            
            snapshot.documents.mapNotNull { doc ->
                try {
                    GitaDailyEntry(
                        date = doc.getLong("date") ?: return@mapNotNull null,
                        hindi = doc.getLong("hindi") ?: 0L,
                        english = doc.getLong("english") ?: 0L,
                        hindiLocalTimestamp = 0L, // Will be set from local
                        englishLocalTimestamp = 0L, // Will be set from local
                        hindiRemoteTimestamp = (doc.getTimestamp("hindiTimestamp") as? Timestamp)?.toDate()?.time ?: 0L,
                        englishRemoteTimestamp = (doc.getTimestamp("englishTimestamp") as? Timestamp)?.toDate()?.time ?: 0L
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Get a specific daily entry by date
     */
    suspend fun getDailyEntry(dateKey: Long): GitaDailyEntry? {
        val userId = getUserId() ?: return null
        return try {
            val doc = firestore.collection("users")
                .document(userId)
                .collection("gita_daily_entries")
                .document(dateKey.toString())
                .get()
                .await()
            
            if (doc.exists()) {
                GitaDailyEntry(
                    date = doc.getLong("date") ?: return null,
                    hindi = doc.getLong("hindi") ?: 0L,
                    english = doc.getLong("english") ?: 0L,
                    hindiLocalTimestamp = 0L,
                    englishLocalTimestamp = 0L,
                    hindiRemoteTimestamp = (doc.getTimestamp("hindiTimestamp") as? Timestamp)?.toDate()?.time ?: 0L,
                    englishRemoteTimestamp = (doc.getTimestamp("englishTimestamp") as? Timestamp)?.toDate()?.time ?: 0L
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Set a daily entry (create or replace)
     */
    suspend fun setDailyEntry(entry: GitaDailyEntry) {
        val userId = getUserId() ?: return
        try {
            val data = hashMapOf<String, Any>(
                "date" to entry.date,
                "hindi" to entry.hindi,
                "english" to entry.english
            )
            
            // Set timestamps if provided
            if (entry.hindiLocalTimestamp > 0) {
                data["hindiTimestamp"] = Timestamp(Date(entry.hindiLocalTimestamp))
            } else {
                data["hindiTimestamp"] = FieldValue.serverTimestamp()
            }
            
            if (entry.englishLocalTimestamp > 0) {
                data["englishTimestamp"] = Timestamp(Date(entry.englishLocalTimestamp))
            } else {
                data["englishTimestamp"] = FieldValue.serverTimestamp()
            }
            
            firestore.collection("users")
                .document(userId)
                .collection("gita_daily_entries")
                .document(entry.date.toString())
                .set(data)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Update a daily entry
     */
    suspend fun updateDailyEntry(entry: GitaDailyEntry) {
        val userId = getUserId() ?: return
        try {
            val updates = hashMapOf<String, Any>(
                "hindi" to entry.hindi,
                "english" to entry.english
            )
            
            // Update timestamps
            if (entry.hindiLocalTimestamp > 0) {
                updates["hindiTimestamp"] = Timestamp(Date(entry.hindiLocalTimestamp))
            } else {
                updates["hindiTimestamp"] = FieldValue.serverTimestamp()
            }
            
            if (entry.englishLocalTimestamp > 0) {
                updates["englishTimestamp"] = Timestamp(Date(entry.englishLocalTimestamp))
            } else {
                updates["englishTimestamp"] = FieldValue.serverTimestamp()
            }
            
            firestore.collection("users")
                .document(userId)
                .collection("gita_daily_entries")
                .document(entry.date.toString())
                .update(updates)
                .await()
        } catch (e: Exception) {
            // If update fails, try to set the document
            setDailyEntry(entry)
        }
    }
    
    /**
     * Delete a daily entry
     */
    suspend fun deleteDailyEntry(dateKey: Long) {
        val userId = getUserId() ?: return
        try {
            firestore.collection("users")
                .document(userId)
                .collection("gita_daily_entries")
                .document(dateKey.toString())
                .delete()
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

