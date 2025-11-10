package spog.krsna.sp_gm.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import spog.krsna.sp_gm.data.model.GeetaCount

class FirebaseGeetaRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun getUserId(): String? = auth.currentUser?.uid

    suspend fun getCounts(): GeetaCount? {
        val userId = getUserId() ?: return null
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .get()
                .await()
            
            if (document.exists()) {
                GeetaCount(
                    hindi = document.getLong("hindi") ?: 0L,
                    english = document.getLong("english") ?: 0L
                )
            } else {
                GeetaCount(0, 0)
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun incrementHindiCount() {
        val userId = getUserId() ?: return
        try {
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .get()
                .await()
                .let { document ->
                    val currentHindi = document.getLong("hindi") ?: 0L
                    firestore.collection("users")
                        .document(userId)
                        .collection("geeta_counts")
                        .document("counts")
                        .set(mapOf("hindi" to (currentHindi + 1), "english" to (document.getLong("english") ?: 0L)))
                        .await()
                }
        } catch (e: Exception) {
            // If document doesn't exist, create it
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(mapOf("hindi" to 1L, "english" to 0L))
                .await()
        }
    }

    suspend fun incrementEnglishCount() {
        val userId = getUserId() ?: return
        try {
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .get()
                .await()
                .let { document ->
                    val currentEnglish = document.getLong("english") ?: 0L
                    firestore.collection("users")
                        .document(userId)
                        .collection("geeta_counts")
                        .document("counts")
                        .set(mapOf("hindi" to (document.getLong("hindi") ?: 0L), "english" to (currentEnglish + 1)))
                        .await()
                }
        } catch (e: Exception) {
            // If document doesn't exist, create it
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(mapOf("hindi" to 0L, "english" to 1L))
                .await()
        }
    }

    suspend fun setCounts(hindi: Long, english: Long) {
        val userId = getUserId() ?: return
        try {
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(mapOf("hindi" to hindi, "english" to english))
                .await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun updateHindiCount(count: Long) {
        val userId = getUserId() ?: return
        try {
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .get()
                .await()
                .let { document ->
                    val currentEnglish = document.getLong("english") ?: 0L
                    firestore.collection("users")
                        .document(userId)
                        .collection("geeta_counts")
                        .document("counts")
                        .set(mapOf("hindi" to count, "english" to currentEnglish))
                        .await()
                }
        } catch (e: Exception) {
            // If document doesn't exist, create it
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(mapOf("hindi" to count, "english" to 0L))
                .await()
        }
    }

    suspend fun updateEnglishCount(count: Long) {
        val userId = getUserId() ?: return
        try {
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .get()
                .await()
                .let { document ->
                    val currentHindi = document.getLong("hindi") ?: 0L
                    firestore.collection("users")
                        .document(userId)
                        .collection("geeta_counts")
                        .document("counts")
                        .set(mapOf("hindi" to currentHindi, "english" to count))
                        .await()
                }
        } catch (e: Exception) {
            // If document doesn't exist, create it
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(mapOf("hindi" to 0L, "english" to count))
                .await()
        }
    }

    suspend fun syncFromRemote(localCounts: GeetaCount): GeetaCount {
        val remoteCounts = getCounts() ?: return localCounts
        // Merge: take the maximum of local and remote
        return GeetaCount(
            hindi = maxOf(localCounts.hindi, remoteCounts.hindi),
            english = maxOf(localCounts.english, remoteCounts.english)
        )
    }
}

