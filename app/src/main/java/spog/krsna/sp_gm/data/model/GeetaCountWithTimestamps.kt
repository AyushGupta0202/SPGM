package spog.krsna.sp_gm.data.model

/**
 * Extended model that includes timestamps for each field.
 * Used for sync operations to determine which data is newer.
 */
data class GeetaCountWithTimestamps(
    val hindi: Long = 0,
    val english: Long = 0,
    val hindiLocalTimestamp: Long = 0,    // When local hindi was last modified
    val englishLocalTimestamp: Long = 0    // When local english was last modified
) {
    fun toGeetaCount(): GeetaCount = GeetaCount(hindi, english)
    
    companion object {
        fun fromGeetaCount(count: GeetaCount, hindiTs: Long = 0, englishTs: Long = 0) =
            GeetaCountWithTimestamps(
                hindi = count.hindi,
                english = count.english,
                hindiLocalTimestamp = hindiTs,
                englishLocalTimestamp = englishTs
            )
    }
}

