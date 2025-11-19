package spog.krsna.sp_gm.data.local

import android.content.Context
import android.content.SharedPreferences

class PledgePreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("pledge_prefs", Context.MODE_PRIVATE)

    fun savePledge(amount: Int) {
        prefs.edit()
            .putInt("pledge_amount", amount)
            .apply()
    }

    fun getPledge(): Int {
        return prefs.getInt("pledge_amount", 0)
    }

    fun clearPledge() {
        prefs.edit().clear().apply()
    }
}

