package ai.instatax.mobile.data

sealed class PhoneSendOutcome {
    data object CodeSent : PhoneSendOutcome()
    data class InstantVerified(val idToken: String) : PhoneSendOutcome()
}

expect object FirebasePhoneBridge {
    fun isAvailable(): Boolean
    suspend fun sendOtp(e164Phone: String): Result<PhoneSendOutcome>
    suspend fun verifyOtp(otp: String): Result<String>
}

