package ai.instatax.mobile.data

import android.app.Activity
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import java.lang.ref.WeakReference
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

object AndroidActivityHolder {
    private var ref: WeakReference<Activity>? = null
    fun set(activity: Activity) {
        ref = WeakReference(activity)
    }
    fun get(): Activity? = ref?.get()
}

actual object FirebasePhoneBridge {
    private var storedVerificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null

    actual fun isAvailable(): Boolean {
        val activity = AndroidActivityHolder.get() ?: return false
        return runCatching {
            if (FirebaseApp.getApps(activity).isEmpty()) {
                FirebaseApp.initializeApp(activity) != null
            } else {
                true
            }
        }.getOrDefault(false)
    }

    actual suspend fun sendOtp(e164Phone: String): Result<PhoneSendOutcome> {
        val activity = AndroidActivityHolder.get()
            ?: return Result.failure(IllegalStateException("Activity unavailable for Firebase OTP"))
        val auth = FirebaseAuth.getInstance()

        return suspendCancellableCoroutine { cont ->
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    auth.signInWithCredential(credential)
                        .addOnSuccessListener { result ->
                            result.user?.getIdToken(true)
                                ?.addOnSuccessListener { tokenRes ->
                                    val token = tokenRes.token
                                    if (cont.isActive) {
                                        if (!token.isNullOrBlank()) {
                                            cont.resume(Result.success(PhoneSendOutcome.InstantVerified(token)))
                                        } else {
                                            cont.resume(Result.failure(IllegalStateException("Empty Firebase token")))
                                        }
                                    }
                                }
                                ?.addOnFailureListener { err ->
                                    if (cont.isActive) cont.resume(Result.failure(err))
                                }
                        }
                        .addOnFailureListener { err ->
                            if (cont.isActive) cont.resume(Result.failure(err))
                        }
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    if (cont.isActive) cont.resume(Result.failure(e))
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    storedVerificationId = verificationId
                    resendToken = token
                    if (cont.isActive) cont.resume(Result.success(PhoneSendOutcome.CodeSent))
                }
            }

            val builder = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(e164Phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)

            resendToken?.let { builder.setForceResendingToken(it) }
            PhoneAuthProvider.verifyPhoneNumber(builder.build())
        }
    }

    actual suspend fun verifyOtp(otp: String): Result<String> {
        val vId = storedVerificationId
            ?: return Result.failure(IllegalStateException("OTP session expired. Tap Resend OTP."))
        val auth = FirebaseAuth.getInstance()
        val credential = PhoneAuthProvider.getCredential(vId, otp)

        return suspendCancellableCoroutine { cont ->
            auth.signInWithCredential(credential)
                .addOnSuccessListener { result ->
                    result.user?.getIdToken(true)
                        ?.addOnSuccessListener { tokenRes ->
                            val token = tokenRes.token
                            if (cont.isActive) {
                                if (!token.isNullOrBlank()) {
                                    cont.resume(Result.success(token))
                                } else {
                                    cont.resume(Result.failure(IllegalStateException("Empty Firebase ID token")))
                                }
                            }
                        }
                        ?.addOnFailureListener { err ->
                            if (cont.isActive) cont.resume(Result.failure(err))
                        }
                }
                .addOnFailureListener { err ->
                    if (cont.isActive) cont.resume(Result.failure(err))
                }
        }
    }
}

