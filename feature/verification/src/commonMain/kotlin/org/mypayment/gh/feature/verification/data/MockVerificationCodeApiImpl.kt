package org.mypayment.gh.feature.verification.data

import kotlinx.coroutines.delay
import org.mypayment.gh.feature.verification.domain.VerificationCodeApi
import org.mypayment.gh.feature.verification.domain.VerificationFlow
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel

class MockVerificationCodeApiImpl : VerificationCodeApi {

    private val existingUsers = mutableSetOf("+31612345678", "+233241234567")

    override suspend fun verifyCode(
        phoneNumber: String,
        code: String,
        requestId: String
    ): VerificationResultDomainModel {
        delay(800)
        require(code == "123456") { "Invalid verification code" }

        val isNewUser = !existingUsers.contains(phoneNumber)
        if (isNewUser) existingUsers.add(phoneNumber)

        return if (isNewUser) {
            VerificationResultDomainModel(
                flow = VerificationFlow.SIGNUP,
                signupTicket = "mock-signup-ticket-${phoneNumber.takeLast(4)}",
                phoneNumber = phoneNumber
            )
        } else {
            VerificationResultDomainModel(
                flow = VerificationFlow.LOGIN,
                accessToken = "mock-access-token",
                phoneNumber = phoneNumber
            )
        }
    }
}
