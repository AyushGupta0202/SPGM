package spog.krsna.sp_gm.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.Timestamp
import kotlinx.coroutines.tasks.await
import spog.krsna.sp_gm.data.model.GeetaCount
import java.util.Date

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

    /**
     * Data class for remote data with timestamps
     */
    data class RemoteGeetaCountWithTimestamps(
        val hindi: Long,
        val english: Long,
        val hindiRemoteTimestamp: Long,
        val englishRemoteTimestamp: Long
    )

    /**
     * Get counts with remote timestamps from Firestore
     */
    suspend fun getCountsWithTimestamps(): RemoteGeetaCountWithTimestamps? {
        val userId = getUserId() ?: return null
        return try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .get()
                .await()

            if (document.exists()) {
                // Convert Firestore Timestamp to Long (milliseconds)
                val hindiTs = when (val ts = document.get("hindiRemoteTimestamp")) {
                    is Timestamp -> ts.toDate().time
                    is Date -> ts.time
                    is Long -> ts
                    else -> 0L
                }
                
                val englishTs = when (val ts = document.get("englishRemoteTimestamp")) {
                    is Timestamp -> ts.toDate().time
                    is Date -> ts.time
                    is Long -> ts
                    else -> 0L
                }

                RemoteGeetaCountWithTimestamps(
                    hindi = document.getLong("hindi") ?: 0L,
                    english = document.getLong("english") ?: 0L,
                    hindiRemoteTimestamp = hindiTs,
                    englishRemoteTimestamp = englishTs
                )
            } else {
                // First time user - return zeros
                RemoteGeetaCountWithTimestamps(0, 0, 0, 0)
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Set counts with server timestamps
     */
    suspend fun setCountsWithTimestamps(
        hindi: Long,
        english: Long,
        updateHindiTimestamp: Boolean = true,
        updateEnglishTimestamp: Boolean = true
    ) {
        val userId = getUserId() ?: return
        try {
            val data = mutableMapOf<String, Any>(
                "hindi" to hindi,
                "english" to english
            )
            
            if (updateHindiTimestamp) {
                data["hindiRemoteTimestamp"] = FieldValue.serverTimestamp()
            }
            if (updateEnglishTimestamp) {
                data["englishRemoteTimestamp"] = FieldValue.serverTimestamp()
            }

            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(data)
                .await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    /**
     * Update hindi count with server timestamp
     */
    suspend fun updateHindiCountWithTimestamp(count: Long) {
        val userId = getUserId() ?: return
        try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .get()
                .await()

            val currentEnglish = document.getLong("english") ?: 0L
            val currentEnglishTs = when (val ts = document.get("englishRemoteTimestamp")) {
                is Timestamp -> ts.toDate().time
                is Date -> ts.time
                is Long -> ts
                else -> 0L
            }

            val data = mapOf(
                "hindi" to count,
                "english" to currentEnglish,
                "hindiRemoteTimestamp" to FieldValue.serverTimestamp(),
                "englishRemoteTimestamp" to (if (currentEnglishTs > 0) currentEnglishTs else FieldValue.serverTimestamp())
            )

            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(data)
                .await()
        } catch (e: Exception) {
            // If document doesn't exist, create it
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(mapOf(
                    "hindi" to count,
                    "english" to 0L,
                    "hindiRemoteTimestamp" to FieldValue.serverTimestamp(),
                    "englishRemoteTimestamp" to FieldValue.serverTimestamp()
                ))
                .await()
        }
    }

    /**
     * Update english count with server timestamp
     */
    suspend fun updateEnglishCountWithTimestamp(count: Long) {
        val userId = getUserId() ?: return
        try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .get()
                .await()

            val currentHindi = document.getLong("hindi") ?: 0L
            val currentHindiTs = when (val ts = document.get("hindiRemoteTimestamp")) {
                is Timestamp -> ts.toDate().time
                is Date -> ts.time
                is Long -> ts
                else -> 0L
            }

            val data = mapOf(
                "hindi" to currentHindi,
                "english" to count,
                "hindiRemoteTimestamp" to (if (currentHindiTs > 0) currentHindiTs else FieldValue.serverTimestamp()),
                "englishRemoteTimestamp" to FieldValue.serverTimestamp()
            )

            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(data)
                .await()
        } catch (e: Exception) {
            // If document doesn't exist, create it
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(mapOf(
                    "hindi" to 0L,
                    "english" to count,
                    "hindiRemoteTimestamp" to FieldValue.serverTimestamp(),
                    "englishRemoteTimestamp" to FieldValue.serverTimestamp()
                ))
                .await()
        }
    }

    /**
     * Increment hindi count with server timestamp
     */
    suspend fun incrementHindiCountWithTimestamp() {
        val userId = getUserId() ?: return
        try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .get()
                .await()

            val currentHindi = document.getLong("hindi") ?: 0L
            val currentEnglish = document.getLong("english") ?: 0L
            val currentEnglishTs = when (val ts = document.get("englishRemoteTimestamp")) {
                is Timestamp -> ts.toDate().time
                is Date -> ts.time
                is Long -> ts
                else -> 0L
            }

            val data = mapOf(
                "hindi" to (currentHindi + 1),
                "english" to currentEnglish,
                "hindiRemoteTimestamp" to FieldValue.serverTimestamp(),
                "englishRemoteTimestamp" to (if (currentEnglishTs > 0) currentEnglishTs else FieldValue.serverTimestamp())
            )

            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(data)
                .await()
        } catch (e: Exception) {
            // If document doesn't exist, create it
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(mapOf(
                    "hindi" to 1L,
                    "english" to 0L,
                    "hindiRemoteTimestamp" to FieldValue.serverTimestamp(),
                    "englishRemoteTimestamp" to FieldValue.serverTimestamp()
                ))
                .await()
        }
    }

    /**
     * Increment english count with server timestamp
     */
    suspend fun incrementEnglishCountWithTimestamp() {
        val userId = getUserId() ?: return
        try {
            val document = firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .get()
                .await()

            val currentHindi = document.getLong("hindi") ?: 0L
            val currentEnglish = document.getLong("english") ?: 0L
            val currentHindiTs = when (val ts = document.get("hindiRemoteTimestamp")) {
                is Timestamp -> ts.toDate().time
                is Date -> ts.time
                is Long -> ts
                else -> 0L
            }

            val data = mapOf(
                "hindi" to currentHindi,
                "english" to (currentEnglish + 1),
                "hindiRemoteTimestamp" to (if (currentHindiTs > 0) currentHindiTs else FieldValue.serverTimestamp()),
                "englishRemoteTimestamp" to FieldValue.serverTimestamp()
            )

            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(data)
                .await()
        } catch (e: Exception) {
            // If document doesn't exist, create it
            firestore.collection("users")
                .document(userId)
                .collection("geeta_counts")
                .document("counts")
                .set(mapOf(
                    "hindi" to 0L,
                    "english" to 1L,
                    "hindiRemoteTimestamp" to FieldValue.serverTimestamp(),
                    "englishRemoteTimestamp" to FieldValue.serverTimestamp()
                ))
                .await()
        }
    }
}

