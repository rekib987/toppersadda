package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.auth.PhoneOtpAuthHelper
import com.example.auth.PhoneOtpCallbacks
import com.example.ui.components.PillTag
import com.example.ui.theme.StudyPalette
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay

@Composable
fun PhoneOtpVerificationCard(
    verifiedPhoneNumber: String,
    isPhoneVerified: Boolean,
    onPhoneVerified: (String) -> Unit,
    onClearVerifiedPhone: () -> Unit,
) {
    val context = LocalContext.current
    var selectedCountryCode by remember { mutableStateOf("+91") }
    var showCountryMenu by remember { mutableStateOf(false) }
    var phoneDigits by remember(verifiedPhoneNumber) {
        mutableStateOf(
            if (verifiedPhoneNumber.startsWith("+91")) verifiedPhoneNumber.removePrefix("+91")
            else verifiedPhoneNumber.filter { it.isDigit() }.takeLast(10)
        )
    }
    var otpCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var isSending by remember { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }
    var resendSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(resendSeconds) {
        if (resendSeconds > 0) {
            delay(1000L)
            resendSeconds -= 1
        }
    }

    val e164 = remember(selectedCountryCode, phoneDigits) {
        PhoneOtpAuthHelper.normalizeToE164(selectedCountryCode, phoneDigits)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isPhoneVerified) StudyPalette.ChemistrySoft.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("phone_otp_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = if (isPhoneVerified) Icons.Default.CheckCircle else Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = if (isPhoneVerified) StudyPalette.ChemistryGreen else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = "Phone OTP Verification",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (isPhoneVerified) "Verified: $verifiedPhoneNumber"
                            else "Optional SMS OTP verification via Firebase Auth",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isPhoneVerified) Color(0xFF065F46) else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (isPhoneVerified) {
                    PillTag(
                        text = "VERIFIED",
                        containerColor = StudyPalette.ChemistryGreen,
                        contentColor = Color.White,
                    )
                }
            }

            if (isPhoneVerified) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(
                        onClick = {
                            onClearVerifiedPhone()
                            verificationId = null
                            otpCode = ""
                            statusMessage = null
                        },
                        modifier = Modifier.testTag("phone_change_btn"),
                    ) {
                        Text("Change Number")
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { showCountryMenu = true }
                                .testTag("phone_country_code_btn"),
                        ) {
                            Text(
                                text = selectedCountryCode,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                            )
                        }
                        DropdownMenu(
                            expanded = showCountryMenu,
                            onDismissRequest = { showCountryMenu = false },
                        ) {
                            PhoneOtpAuthHelper.countryCodes.forEach { (code, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        selectedCountryCode = code
                                        showCountryMenu = false
                                    },
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = phoneDigits,
                        onValueChange = { input ->
                            phoneDigits = input.filter { it.isDigit() }.take(12)
                            statusMessage = null
                            isError = false
                        },
                        label = { Text("Phone Number") },
                        placeholder = { Text("10-digit mobile") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("phone_number_input"),
                    )
                }

                // Send / Resend OTP Button
                OutlinedButton(
                    onClick = {
                        isSending = true
                        statusMessage = null
                        isError = false
                        PhoneOtpAuthHelper.sendOtp(
                            context = context,
                            e164Phone = e164,
                            resendToken = resendToken,
                            callbacks = PhoneOtpCallbacks(
                                onCodeSent = { verId, token ->
                                    isSending = false
                                    verificationId = verId
                                    resendToken = token
                                    resendSeconds = 60
                                    isError = false
                                    statusMessage = "6-digit SMS OTP sent to $e164"
                                },
                                onAutoVerified = { verified ->
                                    isSending = false
                                    isVerifying = false
                                    onPhoneVerified(verified)
                                    Toast.makeText(context, "Phone verified!", Toast.LENGTH_SHORT).show()
                                },
                                onError = { msg ->
                                    isSending = false
                                    isError = true
                                    statusMessage = msg
                                },
                            ),
                        )
                    },
                    enabled = !isSending && !isVerifying && resendSeconds == 0 && phoneDigits.length >= 7,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("send_otp_btn"),
                ) {
                    if (isSending) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Sending OTP...")
                    } else {
                        Icon(Icons.Default.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = when {
                                resendSeconds > 0 -> "Resend OTP in ${resendSeconds}s"
                                verificationId != null -> "Resend OTP"
                                else -> "Send OTP to Phone"
                            },
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                // OTP Input (appears after real SMS OTP is dispatched)
                AnimatedVisibility(visible = verificationId != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { raw ->
                                otpCode = raw.filter { it.isDigit() }.take(6)
                                statusMessage = null
                                isError = false
                            },
                            label = { Text("Enter 6-Digit OTP") },
                            placeholder = { Text("6 digits from SMS") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_code_input"),
                        )
                        Button(
                            onClick = {
                                val verId = verificationId ?: return@Button
                                isVerifying = true
                                statusMessage = null
                                isError = false
                                PhoneOtpAuthHelper.verifyOtpCode(
                                    verificationId = verId,
                                    otpCode = otpCode,
                                    e164Phone = e164,
                                    onSuccess = { verified ->
                                        isVerifying = false
                                        otpCode = ""
                                        onPhoneVerified(verified)
                                        Toast.makeText(context, "Phone number verified!", Toast.LENGTH_SHORT).show()
                                    },
                                    onError = { msg ->
                                        isVerifying = false
                                        isError = true
                                        statusMessage = msg
                                    },
                                )
                            },
                            enabled = !isVerifying && otpCode.length == 6,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("verify_otp_btn"),
                        ) {
                            if (isVerifying) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Verifying...")
                            } else {
                                Text("Verify OTP", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                statusMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isError) MaterialTheme.colorScheme.errorContainer
                        else StudyPalette.ChemistrySoft.copy(alpha = 0.75f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isError) MaterialTheme.colorScheme.onErrorContainer else Color(0xFF065F46),
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
        }
    }
}
