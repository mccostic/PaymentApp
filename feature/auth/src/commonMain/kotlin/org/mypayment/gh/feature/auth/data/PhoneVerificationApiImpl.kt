package org.mypayment.gh.feature.auth.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.mypayment.gh.feature.auth.data.model.SendVerificationCodeRequest
import org.mypayment.gh.feature.auth.data.model.SendVerificationCodeResponse
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel

class PhoneVerificationApiImpl(private val http: HttpClient, private val base: String) :
    PhoneVerificationApi {
    override suspend fun sendVerificationCode(phoneNumber: String): SendVerificationCodeDomainModel {
        val dto: SendVerificationCodeResponse = http.post("$base/api/auth/request-otp") {
            contentType(ContentType.Application.Json)
            setBody(SendVerificationCodeRequest(phone = phoneNumber))
        }.body()
        return SendVerificationCodeDomainModel(phoneNumber = phoneNumber, message = dto.message)
    }
}
