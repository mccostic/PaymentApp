package org.mypayment.gh.feature.auth.data

import kotlinx.coroutines.delay
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel

class MockPhoneVerificationApiImpl : PhoneVerificationApi {

    override suspend fun sendVerificationCode(phoneNumber: String): SendVerificationCodeDomainModel {
        delay(1000)
        require(isValidPhoneNumber(phoneNumber)) { "Invalid phone number" }
        println("MOCK: OTP sent to $phoneNumber")
        return SendVerificationCodeDomainModel(phoneNumber = phoneNumber, message = "OTP sent")
    }

    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        val trimmed = phoneNumber.trim()
        return trimmed.matches(Regex("^\\+?[1-9]\\d{1,14}$")) ||
                trimmed.matches(Regex("^0\\d{9}$"))
    }
}
