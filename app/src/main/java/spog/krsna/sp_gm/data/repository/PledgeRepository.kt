package spog.krsna.sp_gm.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import spog.krsna.sp_gm.data.local.PledgePreferences

class PledgeRepository(
    private val pledgePreferences: PledgePreferences,
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    private val _pledgeAmount = MutableStateFlow(0)
    val pledgeAmount: Flow<Int> = _pledgeAmount.asStateFlow()

    init {
        loadPledge()
    }

    private fun loadPledge() {
        val pledge = pledgePreferences.getPledge()
        _pledgeAmount.value = pledge
    }

    fun getPledge(): Int {
        return pledgePreferences.getPledge()
    }

    fun savePledge(amount: Int) {
        pledgePreferences.savePledge(amount)
        _pledgeAmount.value = amount
    }

    suspend fun savePledgeToRemote(amount: Int) {
        try {
            val userId = auth.currentUser?.uid ?: return
            
            firestore.collection("users")
                .document(userId)
                .update("pledge", amount)
                .await()
            
            Log.d("PledgeRepository", "Pledge saved to remote: $amount")
        } catch (e: Exception) {
            Log.e("PledgeRepository", "Error saving pledge to remote", e)
            throw e
        }
    }

    suspend fun fetchPledgeFromRemote(): Int? {
        return try {
            val userId = auth.currentUser?.uid ?: return null
            
            val document = firestore.collection("users")
                .document(userId)
                .get()
                .await()
            
            val pledge = document.getLong("pledge")?.toInt()
            Log.d("PledgeRepository", "Fetched pledge from remote: $pledge")
            pledge
        } catch (e: Exception) {
            Log.e("PledgeRepository", "Error fetching pledge from remote", e)
            null
        }
    }

    fun clearPledge() {
        pledgePreferences.clearPledge()
        _pledgeAmount.value = 0
    }
}

