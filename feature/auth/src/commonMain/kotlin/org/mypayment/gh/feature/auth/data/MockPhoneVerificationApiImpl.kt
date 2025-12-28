package org.mypayment.gh.feature.auth.data

import kotlinx.coroutines.delay
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel
import kotlin.random.Random

class MockPhoneVerificationApiImpl : PhoneVerificationApi {

    // Store sent codes for verification (in real app, this would be server-side)
    private val sentCodes = mutableMapOf<String, String>()

    override suspend fun sendVerificationCode(phoneNumber: String): SendVerificationCodeDomainModel {
        // Simulate network delay
        delay(1000)

        // Validate phone number format (basic validation)
        if (!isValidPhoneNumber(phoneNumber)) {
            throw IllegalArgumentException("Invalid phone number format")
        }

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
    fun getStoredCode(phoneNumber: String, requestId: String): String? {
        return sentCodes["$phoneNumber:$requestId"]
    }

    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        // Basic validation - adjust based on your needs
        return phoneNumber.matches(Regex("^\\+?[1-9]\\d{1,14}$")) ||
                phoneNumber.matches(Regex("^0\\d{9}$"))
    }

    private fun generateVerificationCode(): String {
        return (100000..999999).random().toString()
    }

    private fun generateRequestId(): String {
        val chars = "abcdefghijklmnopqrstuvwxyz0123456789"
        return (1..16)
            .map { chars[Random.nextInt(chars.length)] }
            .joinToString("")
    }
}
