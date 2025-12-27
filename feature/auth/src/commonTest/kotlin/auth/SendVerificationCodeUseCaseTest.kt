package auth

import com.mypayment.gh.core.network.ApiResult
import kotlinx.coroutines.test.runTest
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeDomainModel
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeImpl
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.auth.domain.SendVerificationException
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SendVerificationCodeUseCaseTest {

    private lateinit var fakeRepo: FakePhoneVerificationRepository
    private lateinit var useCase: SendVerificationCodeUseCase

    @BeforeTest
    fun setup() {
        fakeRepo = FakePhoneVerificationRepository()
        useCase = SendVerificationCodeImpl(fakeRepo)
    }

    @Test
    fun `invoke returns success result`() = runTest {
        val expected = SendVerificationCodeDomainModel(
            phoneNumber = "0241234567",
            requestId = "req-123"
        )

        fakeRepo.result = ApiResult.Success(expected)

        val result = useCase("0241234567")

        assertTrue(result is ApiResult.Success)
        assertEquals(expected, result.data)
    }

    @Test
    fun `invoke returns error result`() = runTest {
        val error = SendVerificationException.InvalidPhoneNumber()

        fakeRepo.result = ApiResult.Error(error)

        val result = useCase("invalid")

        assertTrue(result is ApiResult.Error)
        assertEquals(error, result.error)
    }
}

