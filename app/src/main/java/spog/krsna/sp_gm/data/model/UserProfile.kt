package spog.krsna.sp_gm.data.model

data class UserProfile(
    val name: String = "",
    val authMethod: AuthMethod = AuthMethod.UNKNOWN
) {
    enum class AuthMethod {
        EMAIL,
        PHONE,
        GOOGLE,
        UNKNOWN
    }
}

