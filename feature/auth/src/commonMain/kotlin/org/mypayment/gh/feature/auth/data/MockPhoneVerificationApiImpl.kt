package org.mypayment.gh.feature.auth.data

import com.mypayment.gh.core.mvi.util.AppConstants.ONE_SECOND
import com.mypayment.gh.core.mvi.util.AppConstants.OTP_RANGE
import com.mypayment.gh.core.mvi.util.AppConstants.REQ_ID_ACCEPTED_CHARACTERS
import com.mypayment.gh.core.mvi.util.AppConstants.UNIQUE_ID
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel
import kotlin.random.Random

class MockPhoneVerificationApiImpl : PhoneVerificationApi {

    // Store sent codes for verification (in real app, this would be server-side)
    private val sentCodes = mutableMapOf<String, String>()

    override suspend fun sendVerificationCode(phoneNumber: String): SendVerificationCodeDomainModel {
        // Simulate network delay
        delay(ONE_SECOND)

        require(isValidPhoneNumber(phoneNumber)) { "Invalid verification code" }

        // Generate a random 6-digit code
        val code = generateVerificationCode()

        // Generate a request ID
        val requestId = generateRequestId()

        // Store the code for later verification
        sentCodes["$phoneNumber:$requestId"] = code

        // Print for debugging/testing (in real app, this would be sent via SMS)
        println("📱 MOCK: Verification code for $phoneNumber: $code")
        println("📱 MOCK: Request ID: $requestId")

        return SendVerificationCodeDomainModel(
            requestId = requestId,
            phoneNumber = phoneNumber,
            expiresIn = 300, // 5 minutes
            message = "Verification code sent successfully"
        )
    }

    // Helper to verify code (used by verification mock)
    @Suppress("unused")
    fun getStoredCode(phoneNumber: String, requestId: String) = sentCodes["$phoneNumber:$requestId"]

    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        val trimmed = phoneNumber.trim()
        return trimmed.matches(Regex("^\\+?[1-9]\\d{1,14}$")) ||
                trimmed.matches(Regex("^0\\d{9}$"))
    }

    private fun generateVerificationCode() = OTP_RANGE.random().toString()

    private fun generateRequestId() = UNIQUE_ID.map { REQ_ID_ACCEPTED_CHARACTERS[Random.nextInt(REQ_ID_ACCEPTED_CHARACTERS.length)] }.joinToString("")
}
