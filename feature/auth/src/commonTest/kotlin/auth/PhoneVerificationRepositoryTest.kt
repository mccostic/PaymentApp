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
    private lateinit var repository: PhoneVerificationRepository

    @BeforeTest
    fun setup() {
        api = FakePhoneVerificationApi()
        repository = PhoneVerificationRepositoryImpl(api)
    }

    @Test
    fun `sendVerificationCode returns success with phone number`() = runTest {
        val result = repository.sendVerificationCode("0241234567")

        assertTrue(result is ApiResult.Success)
        assertEquals("0241234567", result.data.phoneNumber)
    }
}
