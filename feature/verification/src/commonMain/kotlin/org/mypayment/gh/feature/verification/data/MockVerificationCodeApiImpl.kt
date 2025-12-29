package org.mypayment.gh.feature.verification.data

import com.mypayment.gh.core.mvi.util.AppConstants.ACCEPTED_INPUT
import com.mypayment.gh.core.mvi.util.AppConstants.EIGHT_HUNDRED
import com.mypayment.gh.core.mvi.util.AppConstants.ONE
import com.mypayment.gh.core.mvi.util.AppConstants.SIXTY_FOUR
import kotlinx.coroutines.delay
import org.mypayment.gh.feature.verification.domain.VerificationCodeApi
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel
import kotlin.random.Random

class MockVerificationCodeApiImpl : VerificationCodeApi {

    // Known test users (simulate database)
    private val existingUsers = mutableSetOf("+1234567890", "0241234567")

    override suspend fun verifyCode(
        phoneNumber: String,
        code: String,
        requestId: String
    ): VerificationResultDomainModel {
        delay(EIGHT_HUNDRED)

        println("📱 MOCK: Verifying code '$code' for $phoneNumber with requestId $requestId")

        val isValidCode = code == "123456"
        require(isValidCode) { "Invalid verification code" }  // <-- fixed

        val isNewUser = !existingUsers.contains(phoneNumber)
        if (isNewUser) existingUsers.add(phoneNumber)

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

    private fun generateToken() = (ONE..SIXTY_FOUR).map { ACCEPTED_INPUT[Random.nextInt(ACCEPTED_INPUT.length)] }.joinToString("")

    private fun generateUserId(phoneNumber: String) = "user_${phoneNumber.hashCode().toString().replace("-", "")}"
}
