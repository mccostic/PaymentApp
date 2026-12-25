package org.mypayment.gh.feature.auth

import com.mypayment.gh.core.network.ApiResult
import com.mypayment.gh.core.network.AppException
import com.mypayment.gh.core.network.InMemoryTokenStore
import com.mypayment.gh.core.network.InMemoryUserStore
import com.mypayment.gh.core.network.TokenRepositoryImpl
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.mypayment.gh.feature.auth.data.IpDetectCountryUseCase
import org.mypayment.gh.feature.auth.data.MockPhoneVerificationApiImpl
import org.mypayment.gh.feature.auth.data.MockPhoneVerificationRepositoryImpl
import org.mypayment.gh.feature.auth.data.PhoneVerificationApiImpl
import org.mypayment.gh.feature.auth.data.PhoneVerificationRepositoryImpl
import org.mypayment.gh.feature.auth.data.mapper.SendVerificationCodeResponseToDomainMapper
import org.mypayment.gh.feature.auth.data.model.SendVerificationCodeResponse
import org.mypayment.gh.feature.auth.domain.LogoutUseCase
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.PhoneVerificationRepository
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

class AuthDataTest {

    /** The lookup has a timeout, which the test clock would skip past while the reply is on its way. */
    private suspend fun <T> onRealClock(block: suspend () -> T): T = withContext(Dispatchers.Default) { block() }

    @Test
    fun `api posts the phone number and returns the server message`() = runTest {
        val requests = mutableListOf<HttpRequestData>()
        val api = PhoneVerificationApiImpl(mockClient(requests) { reply("""{"ok":true,"message":"sent"}""") }, "https://x")

        val result = api.sendVerificationCode("+233241234567")

        assertEquals(SendVerificationCodeDomainModel("+233241234567", "sent"), result)
        assertEquals("https://x/api/auth/request-otp", requests.single().url.toString())
        assertEquals("""{"phone":"+233241234567"}""", requests.single().text)
    }

    @Test
    fun `repository wraps success and server errors`() = runTest {
        val ok = PhoneVerificationRepositoryImpl(PhoneVerificationApi { SendVerificationCodeDomainModel(it) })
        assertIs<ApiResult.Success<SendVerificationCodeDomainModel>>(ok.sendVerificationCode("+1"))

        val failing = PhoneVerificationRepositoryImpl(
            PhoneVerificationApiImpl(
                mockClient { reply("""{"message":"Bad phone"}""", HttpStatusCode.UnprocessableEntity) },
                "https://x"
            )
        )
        val error = assertIs<ApiResult.Error>(failing.sendVerificationCode("+1")).error
        assertEquals("Bad phone", assertIs<AppException.Server>(error).apiError?.message)
    }

    @Test
    fun `use case delegates to the repository`() = runTest {
        val expected = ApiResult.Success(SendVerificationCodeDomainModel("+1"))
        val useCase = SendVerificationCodeImpl(PhoneVerificationRepository { expected })

        assertEquals(expected, useCase("+1"))
    }

    @Test
    fun `mapper keeps the message`() {
        val mapped = SendVerificationCodeResponseToDomainMapper().map(SendVerificationCodeResponse(message = "sent"))

        assertEquals(SendVerificationCodeDomainModel(phoneNumber = "", message = "sent"), mapped)
    }

    @Test
    fun `mock api accepts international and local numbers`() = runTest {
        val api = MockPhoneVerificationApiImpl()

        assertEquals("+233241234567", api.sendVerificationCode("+233241234567").phoneNumber)
        assertEquals("0241234567", api.sendVerificationCode("0241234567").phoneNumber)
        assertFailsWith<IllegalArgumentException> { api.sendVerificationCode("abc") }
    }

    @Test
    fun `mock repository reports the mock api result`() = runTest {
        val repository = MockPhoneVerificationRepositoryImpl(MockPhoneVerificationApiImpl())

        assertIs<ApiResult.Success<SendVerificationCodeDomainModel>>(repository.sendVerificationCode("+233241234567"))
        assertIs<ApiResult.Error>(repository.sendVerificationCode("abc"))
    }

    @Test
    fun `logout calls the server and clears the session`() = runTest {
        val tokens = TokenRepositoryImpl(InMemoryTokenStore()).apply { save("a", "r") }
        val users = InMemoryUserStore().apply { save("+1", "Ama", "Mensah") }
        val requests = mutableListOf<HttpRequestData>()

        val result = LogoutUseCase(mockClient(requests) { reply("{}") }, "https://x", tokens, users).invoke()

        assertIs<ApiResult.Success<Unit>>(result)
        assertEquals("https://x/api/auth/logout", requests.single().url.toString())
        assertNull(tokens.access())
        assertNull(users.getPhone())
    }

    @Test
    fun `failed logout keeps the session`() = runTest {
        val tokens = TokenRepositoryImpl(InMemoryTokenStore()).apply { save("a", "r") }
        val http = mockClient { reply("{}", HttpStatusCode.InternalServerError) }

        val result = LogoutUseCase(http, "https://x", tokens, InMemoryUserStore()).invoke()

        assertIs<ApiResult.Error>(result)
        assertEquals("a", tokens.access())
    }

    @Test
    fun `country is read from the ip lookup`() = runTest {
        val detect = IpDetectCountryUseCase(mockClient { reply("""{"ip":"1.2.3.4","country":"GH"}""") })

        assertEquals("GH", onRealClock { detect() })
    }

    @Test
    fun `country is unknown when the lookup fails or has no country`() = runTest {
        onRealClock {
            assertNull(IpDetectCountryUseCase(mockClient { reply("not json") })())
            assertNull(IpDetectCountryUseCase(mockClient { reply("{}") })())
            assertNull(IpDetectCountryUseCase(mockClient { awaitCancellation() })())
        }
    }

    @Test
    fun `cancellation of the lookup is not swallowed`() = runTest {
        val detect = IpDetectCountryUseCase(mockClient { throw CancellationException("cancelled") })

        onRealClock { assertFailsWith<CancellationException> { detect() } }
    }
}
