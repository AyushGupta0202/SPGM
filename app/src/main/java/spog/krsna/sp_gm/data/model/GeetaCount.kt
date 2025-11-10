package spog.krsna.sp_gm.data.model

data class GeetaCount(
    val hindi: Long = 0,
    val english: Long = 0
) {
    val total: Long
        get() = hindi + english
}

