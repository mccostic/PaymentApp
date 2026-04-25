package org.mypayment.gh.feature.verification.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import org.mypayment.gh.feature.verification.data.model.CompleteSignupRequest
import org.mypayment.gh.feature.verification.data.model.CompleteSignupResponse
import org.mypayment.gh.feature.verification.domain.CompleteSignupApi
import org.mypayment.gh.feature.verification.domain.CompleteSignupResult

class CompleteSignupApiImpl(
    private val http: HttpClient,
    private val base: String
) : CompleteSignupApi {

    override suspend fun completeSignup(
        signupTicket: String,
        firstName: String,
        lastName: String
    ): CompleteSignupResult {
        val dto: CompleteSignupResponse = http.post("$base/api/auth/complete-signup") {
            contentType(ContentType.Application.Json)
            setBody(CompleteSignupRequest(signupTicket = signupTicket, firstName = firstName, lastName = lastName))
        }.body()
        return CompleteSignupResult(
            accessToken = dto.accessToken ?: error("No access token in signup response"),
            phoneNumber = dto.user?.phoneNumber,
            firstName = dto.user?.firstName,
            lastName = dto.user?.lastName,
            isVerified = dto.user?.isVerified == 1
        )
    }
}
