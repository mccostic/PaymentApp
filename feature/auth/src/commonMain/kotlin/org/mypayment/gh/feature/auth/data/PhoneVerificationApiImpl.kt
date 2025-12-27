package org.mypayment.gh.feature.auth.data


import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.mypayment.gh.feature.auth.data.mapper.SendVerificationCodeResponseMapper
import org.mypayment.gh.feature.auth.data.model.SendVerificationCodeRequest
import org.mypayment.gh.feature.auth.data.model.SendVerificationCodeResponse
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel

class PhoneVerificationApiImpl(private val http: HttpClient, private val base: String, private val mapper: SendVerificationCodeResponseMapper) :
    PhoneVerificationApi {
    override suspend fun sendVerificationCode(phoneNumber: String): SendVerificationCodeDomainModel {
        val dto: SendVerificationCodeResponse =  http.post("$base/auth/send-verification") {
            contentType(ContentType.Application.Json)
            setBody(SendVerificationCodeRequest(phoneNumber = phoneNumber))
        }.body()
        return mapper.map(dto)
    }
}
