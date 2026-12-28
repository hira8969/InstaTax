package ai.instatax.mobile.data

actual object FirebasePhoneBridge {
    actual fun isAvailable(): Boolean = false

    actual suspend fun sendOtp(e164Phone: String): Result<PhoneSendOutcome> =
        Result.failure(IllegalStateException("Firebase Phone Auth not configured on iOS yet"))

    actual suspend fun verifyOtp(otp: String): Result<String> =
        Result.failure(IllegalStateException("Firebase Phone Auth not configured on iOS yet"))
}

