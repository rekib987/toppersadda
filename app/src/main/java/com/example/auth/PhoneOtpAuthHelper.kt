package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthMissingActivityForRecaptchaException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

private const val PHONE_AUTH_TAG = "PhoneOtpAuth"

private val E164_REGEX = Regex("^\\+[1-9]\\d{7,14}$")
private val OTP_REGEX = Regex("^\\d{6}$")

data class PhoneOtpCallbacks(
    val onCodeSent: (verificationId: String, resendToken: PhoneAuthProvider.ForceResendingToken) -> Unit,
    val onAutoVerified: (verifiedE164: String) -> Unit,
    val onError: (message: String) -> Unit,
)

object PhoneOtpAuthHelper {
    val countryCodes: List<Pair<String, String>> = listOf(
        "+91" to "India (+91)",
        "+1" to "US/CA (+1)",
        "+44" to "UK (+44)",
        "+65" to "SG (+65)",
        "+971" to "UAE (+971)",
        "+880" to "BD (+880)",
    )

    fun normalizeToE164(countryCode: String, localDigits: String): String {
        val code = if (countryCode.startsWith("+")) countryCode.trim() else "+${countryCode.trim()}"
        val digits = localDigits.filter { it.isDigit() }
        return "$code$digits"
    }

    fun isValidE164(e164: String): Boolean = E164_REGEX.matches(e164)

    fun isValidOtp(otp: String): Boolean = OTP_REGEX.matches(otp.trim())

    fun sendOtp(
        context: Context,
        e164Phone: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        callbacks: PhoneOtpCallbacks,
    ) {
        if (!isValidE164(e164Phone)) {
            callbacks.onError("Enter a valid mobile number with country code.")
            return
        }
        val activity = context.findActivityOrNull()
        if (activity == null) {
            callbacks.onError("Unable to start verification from this screen. Please try again.")
            return
        }
        val auth = runCatching { FirebaseAuth.getInstance() }.getOrElse {
            Log.w(PHONE_AUTH_TAG, "FirebaseAuth unavailable")
            callbacks.onError("Phone verification requires Firebase setup. Please enable Phone Sign-In in Firebase Console.")
            return
        }

        val listener = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                signInWithCredential(
                    auth = auth,
                    credential = credential,
                    fallbackPhone = e164Phone,
                    onSuccess = callbacks.onAutoVerified,
                    onError = callbacks.onError,
                )
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.w(PHONE_AUTH_TAG, "Phone OTP verification failed: ${e.javaClass.simpleName}")
                callbacks.onError(friendlyMessage(e))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken,
            ) {
                callbacks.onCodeSent(verificationId, token)
            }
        }

        runCatching {
            val builder = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(e164Phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(listener)
            if (resendToken != null) {
                builder.setForceResendingToken(resendToken)
            }
            PhoneAuthProvider.verifyPhoneNumber(builder.build())
        }.onFailure { err ->
            Log.w(PHONE_AUTH_TAG, "Failed to launch PhoneAuthProvider: ${err.javaClass.simpleName}")
            callbacks.onError("Could not send SMS OTP right now. Confirm Phone Sign-In is enabled in Firebase Console.")
        }
    }

    fun verifyOtpCode(
        verificationId: String,
        otpCode: String,
        e164Phone: String,
        onSuccess: (verifiedE164: String) -> Unit,
        onError: (String) -> Unit,
    ) {
        val cleaned = otpCode.trim()
        if (!isValidOtp(cleaned)) {
            onError("Enter the 6-digit numeric OTP sent to your phone.")
            return
        }
        if (verificationId.isBlank()) {
            onError("Please request an OTP first.")
            return
        }
        val auth = runCatching { FirebaseAuth.getInstance() }.getOrElse {
            onError("Authentication service unavailable.")
            return
        }
        val credential = PhoneAuthProvider.getCredential(verificationId, cleaned)
        signInWithCredential(
            auth = auth,
            credential = credential,
            fallbackPhone = e164Phone,
            onSuccess = onSuccess,
            onError = onError,
        )
    }

    private fun signInWithCredential(
        auth: FirebaseAuth,
        credential: PhoneAuthCredential,
        fallbackPhone: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
    ) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val verified = task.result?.user?.phoneNumber?.takeIf { it.isNotBlank() } ?: fallbackPhone
                    onSuccess(verified)
                } else {
                    val err = task.exception
                    Log.w(PHONE_AUTH_TAG, "Credential sign-in failed: ${err?.javaClass?.simpleName}")
                    val msg = when (err) {
                        is FirebaseAuthInvalidCredentialsException -> "Incorrect OTP code. Please check the SMS and try again."
                        else -> "OTP verification failed. Please request a fresh code."
                    }
                    onError(msg)
                }
            }
    }

    private fun friendlyMessage(e: FirebaseException): String = when (e) {
        is FirebaseAuthInvalidCredentialsException -> "Invalid phone number format. Double-check country code and digits."
        is FirebaseTooManyRequestsException -> "Too many OTP requests right now. Please wait a minute and try again."
        is FirebaseAuthMissingActivityForRecaptchaException -> "App verification window unavailable. Please retry in portrait mode."
        else -> {
            val detail = e.message.orEmpty()
            if (detail.contains("not enabled", ignoreCase = true) ||
                detail.contains("OPERATION_NOT_ALLOWED", ignoreCase = true)
            ) {
                "Phone Sign-In is not enabled yet in Firebase Console. Enable Authentication → Sign-in method → Phone to receive live SMS OTPs."
            } else if (detail.contains("BILLING_NOT_ENABLED", ignoreCase = true)) {
                "Live SMS delivery needs Firebase Phone Auth enabled with billing or a test phone number in Firebase Console."
            } else {
                "Could not send OTP right now. Ensure Phone Sign-In is enabled in Firebase Console and try again."
            }
        }
    }
}

private tailrec fun Context.findActivityOrNull(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivityOrNull()
    else -> null
}
