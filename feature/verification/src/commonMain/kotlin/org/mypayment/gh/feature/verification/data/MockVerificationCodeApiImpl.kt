package org.mypayment.gh.feature.verification.data

import kotlinx.coroutines.delay
import org.mypayment.gh.feature.verification.domain.VerificationCodeApi
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel
import kotlin.random.Random

class MockVerificationCodeApiImpl : VerificationCodeApi {

    // Known test users (simulate database)
    private val existingUsers = mutableSetOf(
        "+1234567890",
        "0241234567"
    )

    override suspend fun verifyCode(
        phoneNumber: String,
        code: String,
        requestId: String
    ): VerificationResultDomainModel {
        // Simulate network delay
        delay(800)

        println("📱 MOCK: Verifying code '$code' for $phoneNumber with requestId $requestId")

        // Check if code matches (if we have the mock phone API)

        // For testing, accept "123456" as valid code, or match stored code
        val isValidCode = code == "123456"

        if (!isValidCode) {
            throw IllegalArgumentException("Invalid verification code")
        }

        // Check if user exists
        val isNewUser = !existingUsers.contains(phoneNumber)

        // If new user, add to existing users
        if (isNewUser) {
            existingUsers.add(phoneNumber)
        }

        // Generate mock token and userId
        val token = generateToken()
        val userId = generateUserId(phoneNumber)

        println("📱 MOCK: Verification successful!")
        println("📱 MOCK: Token: $token")
        println("📱 MOCK: User ID: $userId")
        println("📱 MOCK: Is new user: $isNewUser")

        return VerificationResultDomainModel(
            token = token,
            userId = userId,
            isNewUser = isNewUser,
            phoneNumber = phoneNumber
        )
    }

    private fun generateToken(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
        return (1..64)
            .map { chars[Random.nextInt(chars.length)] }
            .joinToString("")
    }

    private fun generateUserId(phoneNumber: String): String {
        // Generate consistent userId based on phone number
        return "user_${phoneNumber.hashCode().toString().replace("-", "")}"
    }
}
