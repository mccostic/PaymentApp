package org.mypayment.gh.feature.verification.data


import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.mypayment.gh.feature.verification.data.mapper.VerificationCodeResponseMapper
import org.mypayment.gh.feature.verification.data.model.VerificationCodeRequest
import org.mypayment.gh.feature.verification.data.model.VerificationCodeResponse
import org.mypayment.gh.feature.verification.domain.VerificationCodeApi
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel

class VerificationCodeApiImpl(private val http: HttpClient, private val base: String, private val mapper: VerificationCodeResponseMapper) :
    VerificationCodeApi {
    override suspend fun verifyCode(phoneNumber: String, code: String, requestId: String): VerificationResultDomainModel {
        val dto: VerificationCodeResponse =  http.post("$base/auth/verify-code") {
            contentType(ContentType.Application.Json)
            setBody(VerificationCodeRequest(phoneNumber = phoneNumber, requestId = requestId, code = code))
        }.body()
        println("*********************************************** ${dto}")
        return mapper.map(dto)
    }
}
