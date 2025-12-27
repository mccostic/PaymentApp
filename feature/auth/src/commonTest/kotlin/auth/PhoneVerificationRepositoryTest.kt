package auth

import com.mypayment.gh.core.network.ApiResult
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.auth.data.PhoneVerificationRepositoryImpl
import org.mypayment.gh.feature.auth.domain.PhoneVerificationRepository
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PhoneVerificationRepositoryTest {

    private lateinit var api: FakePhoneVerificationApi
    private lateinit var tokenRepo: FakeTokenRepository
    private lateinit var repository: PhoneVerificationRepository

    @BeforeTest
    fun setup() {
        api = FakePhoneVerificationApi()
        tokenRepo = FakeTokenRepository()
        repository = PhoneVerificationRepositoryImpl(api, tokenRepo)
    }

    @Test
    fun `sendVerificationCode saves token and returns success`() = runTest {
        val result = repository.sendVerificationCode("0241234567")

        assertTrue(result is ApiResult.Success)

        val data = result.data!!
        assertEquals("0241234567", data.phoneNumber)
        assertEquals("req-123", data.requestId)

        assertEquals("0241234567", tokenRepo.savedPhone)
        assertEquals("req-123", tokenRepo.savedRequestId)
    }
}
