package org.mypayment.gh.feature.verification

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.InMemoryTokenStore
import com.mypayment.gh.core.network.TokenRepositoryImpl
import io.ktor.client.request.HttpRequestData
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.verification.data.CompleteSignupApiImpl
import org.mypayment.gh.feature.verification.data.CompleteSignupRepositoryImpl
import org.mypayment.gh.feature.verification.data.MockCompleteSignupRepository
import org.mypayment.gh.feature.verification.data.MockVerificationCodeApiImpl
import org.mypayment.gh.feature.verification.data.MockVerificationCodeRepositoryImpl
import org.mypayment.gh.feature.verification.data.VerificationCodeApiImpl
import org.mypayment.gh.feature.verification.data.VerificationCodeRepositoryImpl
import org.mypayment.gh.feature.verification.data.mapper.UserInfoResponseToDomainMapper
import org.mypayment.gh.feature.verification.data.mapper.VerificationCodeResponseToDomainMapper
import org.mypayment.gh.feature.verification.data.model.UserInfoResponse
import org.mypayment.gh.feature.verification.data.model.VerificationCodeResponse
import org.mypayment.gh.feature.verification.domain.CompleteSignupRepository
import org.mypayment.gh.feature.verification.domain.CompleteSignupResult
import org.mypayment.gh.feature.verification.domain.CompleteSignupUseCaseImpl
import org.mypayment.gh.feature.verification.domain.UserInfoDomainModel
import org.mypayment.gh.feature.verification.domain.VerificationCodeApi
import org.mypayment.gh.feature.verification.domain.VerificationCodeRepository
import org.mypayment.gh.feature.verification.domain.VerificationFlow
import org.mypayment.gh.feature.verification.domain.VerificationResultDomainModel
import org.mypayment.gh.feature.verification.domain.VerifyCodeUseCaseImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class VerificationDataTest {

    private val tokens = TokenRepositoryImpl(InMemoryTokenStore())
    private val mapper = VerificationCodeResponseToDomainMapper(UserInfoResponseToDomainMapper())

    @Test
    fun `user mapper converts ids and the verified flag`() {
        val mapped = UserInfoResponseToDomainMapper().map(UserInfoResponse(7, "+1", "Ama", "Mensah", 1))

        assertEquals(UserInfoDomainModel("7", "+1", "Ama", "Mensah", true), mapped)
        assertEquals(UserInfoDomainModel(), UserInfoResponseToDomainMapper().map(UserInfoResponse()))
    }

    @Test
    fun `response mapper reads the flow and the user`() {
        val signup = mapper.map(VerificationCodeResponse(flow = "signup", signupTicket = "t"))
        assertEquals(VerificationFlow.SIGNUP, signup.flow)
        assertNull(signup.user)

        val login = mapper.map(VerificationCodeResponse(accessToken = "a", user = UserInfoResponse(phone = "+1")))
        assertEquals(VerificationFlow.LOGIN, login.flow)
        assertEquals("+1", login.phoneNumber)
        assertEquals("+1", login.user?.phoneNumber)
    }

    @Test
    fun `verify api posts the code`() = runTest {
        val requests = mutableListOf<HttpRequestData>()
        val http = mockClient(requests) { reply("""{"flow":"login","access_token":"a"}""") }

        val result = VerificationCodeApiImpl(http, "https://x", mapper).verifyCode("+1", "123456", "id")

        assertEquals("a", result.accessToken)
        assertEquals("https://x/api/auth/verify-otp", requests.single().url.toString())
        assertEquals("""{"phone":"+1","code":"123456"}""", requests.single().text)
    }

    @Test
    fun `verify repository saves the token on login only`() = runTest {
        var response = VerificationResultDomainModel(VerificationFlow.SIGNUP, accessToken = "signup")
        val repository = VerificationCodeRepositoryImpl(VerificationCodeApi { _, _, _ -> response }, tokens)

        repository.verifyCode("+1", "1", "")
        assertNull(tokens.access())

        response = VerificationResultDomainModel(VerificationFlow.LOGIN)
        repository.verifyCode("+1", "1", "")
        assertNull(tokens.access())

        response = VerificationResultDomainModel(VerificationFlow.LOGIN, accessToken = "a")
        assertIs<ApiResult.Success<VerificationResultDomainModel>>(repository.verifyCode("+1", "1", ""))
        assertEquals("a", tokens.access())
    }

    @Test
    fun `signup api reads the token and the user`() = runTest {
        val requests = mutableListOf<HttpRequestData>()
        val http = mockClient(requests) {
            reply("""{"access_token":"a","user":{"phone":"+1","first_name":"Ama","last_name":"Mensah","is_verified":1}}""")
        }

        val result = CompleteSignupApiImpl(http, "https://x").completeSignup("t", "Ama", "Mensah")

        assertEquals(CompleteSignupResult("a", "+1", "Ama", "Mensah", true), result)
        assertEquals("""{"signup_ticket":"t","first_name":"Ama","last_name":"Mensah"}""", requests.single().text)
    }

    @Test
    fun `signup repository saves the token and reports a missing one`() = runTest {
        val noUser = CompleteSignupRepositoryImpl(
            CompleteSignupApiImpl(mockClient { reply("""{"access_token":"a"}""") }, "https://x"), tokens
        )
        assertEquals(
            CompleteSignupResult("a"),
            assertIs<ApiResult.Success<CompleteSignupResult>>(noUser.completeSignup("t", "a", "b")).data
        )
        assertEquals("a", tokens.access())

        val noToken = CompleteSignupRepositoryImpl(
            CompleteSignupApiImpl(mockClient { reply("{}") }, "https://x"), tokens
        )
        assertIs<AppException.Unknown>(assertIs<ApiResult.Error>(noToken.completeSignup("t", "a", "b")).error)
    }

    @Test
    fun `use cases delegate to their repositories`() = runTest {
        val verified = ApiResult.Success(VerificationResultDomainModel(VerificationFlow.LOGIN))
        val verify = VerifyCodeUseCaseImpl(VerificationCodeRepository { _, _, _ -> verified })
        assertEquals(verified, verify("+1", "1", ""))

        val signedUp = ApiResult.Success(CompleteSignupResult("a"))
        val signup = CompleteSignupUseCaseImpl(CompleteSignupRepository { _, _, _ -> signedUp })
        assertEquals(signedUp, signup.invoke("t", "a", "b"))
    }

    @Test
    fun `mock signup saves a token`() = runTest {
        MockCompleteSignupRepository(tokens).completeSignup("t", "a", "b")

        assertEquals("mock-access-token-new-user", tokens.access())
    }

    @Test
    fun `mock verification signs up a new number and then logs it in`() = runTest {
        val repository = MockVerificationCodeRepositoryImpl(tokens, MockVerificationCodeApiImpl())

        val first = repository.verifyCode("+233200000000", "123456", "")
        assertEquals(VerificationFlow.SIGNUP, assertIs<ApiResult.Success<VerificationResultDomainModel>>(first).data.flow)
        assertNull(tokens.access())

        val second = repository.verifyCode("+233200000000", "123456", "")
        assertEquals(VerificationFlow.LOGIN, assertIs<ApiResult.Success<VerificationResultDomainModel>>(second).data.flow)
        assertEquals("mock-access-token", tokens.access())

        assertIs<ApiResult.Error>(repository.verifyCode("+233200000000", "000000", ""))
    }
}
