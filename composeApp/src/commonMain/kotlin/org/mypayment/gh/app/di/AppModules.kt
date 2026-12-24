package org.mypayment.gh.app.di

import com.mypayment.gh.core.network.engine
import io.ktor.client.HttpClient
import org.mypayment.gh.feature.auth.data.IpDetectCountryUseCase
import org.mypayment.gh.feature.auth.domain.DetectCountryUseCase
import org.mypayment.gh.feature.account.domain.usecase.SetAccountActiveUseCase
import com.mypayment.gh.core.designsystem.InMemoryThemeStore
import com.mypayment.gh.core.designsystem.ThemeStore
import com.mypayment.gh.core.network.KtorClientFactory
import com.mypayment.gh.core.network.TokenRepository
import com.mypayment.gh.core.network.TokenRepositoryImpl
import com.mypayment.gh.core.network.TokenStore
import com.mypayment.gh.core.network.UserStore
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import org.mypayment.gh.feature.account.data.AccountRepositoryImpl
import org.mypayment.gh.feature.account.data.ProviderRepositoryImpl
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.ProviderRepository
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCase
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.GetProvidersUseCase
import org.mypayment.gh.feature.account.domain.usecase.GetProvidersUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.UpdateAccountUseCase
import org.mypayment.gh.feature.account.domain.usecase.UpdateAccountUseCaseImpl
import org.mypayment.gh.feature.account.presentation.AccountsViewModel
import org.mypayment.gh.feature.account.presentation.AddAccountViewModel
import org.mypayment.gh.feature.auth.data.PhoneVerificationApiImpl
import org.mypayment.gh.feature.auth.data.PhoneVerificationRepositoryImpl
import org.mypayment.gh.feature.auth.domain.LogoutUseCase
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.PhoneVerificationRepository
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeImpl
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.auth.presentation.PhoneNumberViewModel
import org.mypayment.gh.feature.dashboard.presentation.DashboardViewModel
import org.mypayment.gh.feature.history.presentation.HistoryViewModel
import org.mypayment.gh.feature.profile.presentation.ProfileViewModel
import org.mypayment.gh.feature.request.data.PaymentRequestRepositoryImpl
import org.mypayment.gh.feature.request.data.PublicPayRepositoryImpl
import org.mypayment.gh.feature.request.domain.PaymentRequestRepository
import org.mypayment.gh.feature.request.domain.PublicPayRepository
import org.mypayment.gh.feature.request.domain.usecase.CreatePaymentRequestUseCase
import org.mypayment.gh.feature.request.domain.usecase.CreatePaymentRequestUseCaseImpl
import org.mypayment.gh.feature.request.domain.usecase.GetPaymentRequestsUseCase
import org.mypayment.gh.feature.request.domain.usecase.GetPaymentRequestsUseCaseImpl
import org.mypayment.gh.feature.request.presentation.CreateRequestViewModel
import org.mypayment.gh.feature.request.presentation.PublicPayViewModel
import org.mypayment.gh.feature.share.domain.usecase.GenerateQRCodeUseCase
import org.mypayment.gh.feature.share.domain.usecase.GenerateQRCodeUseCaseImpl
import org.mypayment.gh.feature.share.domain.usecase.QRCodeGenerator
import org.mypayment.gh.feature.share.presentation.SharePaymentViewModel
import org.mypayment.gh.feature.share.util.QRCodeBitmapProvider
import org.mypayment.gh.feature.share.util.QRCodeBitmapProviderImpl
import org.mypayment.gh.feature.verification.data.CompleteSignupApiImpl
import org.mypayment.gh.feature.verification.data.CompleteSignupRepositoryImpl
import org.mypayment.gh.feature.verification.data.VerificationCodeApiImpl
import org.mypayment.gh.feature.verification.data.VerificationCodeRepositoryImpl
import org.mypayment.gh.feature.verification.data.mapper.UserInfoResponseMapper
import org.mypayment.gh.feature.verification.data.mapper.UserInfoResponseToDomainMapper
import org.mypayment.gh.feature.verification.data.mapper.VerificationCodeResponseMapper
import org.mypayment.gh.feature.verification.data.mapper.VerificationCodeResponseToDomainMapper
import org.mypayment.gh.feature.verification.domain.CompleteSignupApi
import org.mypayment.gh.feature.verification.domain.CompleteSignupRepository
import org.mypayment.gh.feature.verification.domain.CompleteSignupUseCase
import org.mypayment.gh.feature.verification.domain.CompleteSignupUseCaseImpl
import org.mypayment.gh.feature.verification.domain.VerificationCodeApi
import org.mypayment.gh.feature.verification.domain.VerificationCodeRepository
import org.mypayment.gh.feature.verification.domain.VerifyCodeUseCase
import org.mypayment.gh.feature.verification.domain.VerifyCodeUseCaseImpl
import org.mypayment.gh.feature.verification.presentation.CompleteSignupViewModel
import org.mypayment.gh.feature.verification.presentation.VerificationViewModel

const val BASE_URL = "https://bankapi.pbadministration.nl/public"
const val API_HOST = "bankapi.pbadministration.nl"
const val API_KEY = "change-me-to-a-32-char-random-secret"

class DeepLinkHandler {
    var pendingPayToken: String? = null
}

val coreModule = module {
    // TokenStore and UserStore are provided by platform-specific DataStore modules
    single<TokenRepository> { TokenRepositoryImpl(get()) }
    single<ThemeStore> { InMemoryThemeStore() }
    single { KtorClientFactory(host = API_HOST, tokens = get(), apiKey = API_KEY).create() }
    single { DeepLinkHandler() }
}

val authModule = module {
    single<PhoneVerificationApi> { PhoneVerificationApiImpl(get(), base = BASE_URL) }
    single<PhoneVerificationRepository> { PhoneVerificationRepositoryImpl(get()) }
    factory<SendVerificationCodeUseCase> { SendVerificationCodeImpl(get()) }
    single { LogoutUseCase(get(), BASE_URL, get(), get()) }
    // A plain client, so our API key and token are not sent to the lookup service.
    single<DetectCountryUseCase> { IpDetectCountryUseCase(HttpClient(engine())) }
    viewModelOf(::PhoneNumberViewModel)
}

val verificationModule = module {
    single<UserInfoResponseMapper> { UserInfoResponseToDomainMapper() }
    single<VerificationCodeResponseMapper> { VerificationCodeResponseToDomainMapper(get()) }
    single<VerificationCodeApi> { VerificationCodeApiImpl(get(), base = BASE_URL, get()) }
    single<VerificationCodeRepository> { VerificationCodeRepositoryImpl(get(), get()) }
    factory<VerifyCodeUseCase> { VerifyCodeUseCaseImpl(get()) }
    viewModelOf(::VerificationViewModel)
}

val completeSignupModule = module {
    single<CompleteSignupApi> { CompleteSignupApiImpl(get(), base = BASE_URL) }
    single<CompleteSignupRepository> { CompleteSignupRepositoryImpl(get(), get()) }
    factory<CompleteSignupUseCase> { CompleteSignupUseCaseImpl(get()) }
    viewModelOf(::CompleteSignupViewModel)
}

val dashboardModule = module {
    viewModelOf(::DashboardViewModel)
}

val accountModule = module {
    single<ProviderRepository> { ProviderRepositoryImpl(get(), base = BASE_URL) }
    single<AccountRepository> { AccountRepositoryImpl(get(), base = BASE_URL) }
    factory<GetProvidersUseCase> { GetProvidersUseCaseImpl(get()) }
    factory<AddAccountUseCase> { AddAccountUseCaseImpl(get()) }
    factory<GetAccountsUseCase> { GetAccountsUseCaseImpl(get()) }
    factory<UpdateAccountUseCase> { UpdateAccountUseCaseImpl(get()) }
    single { SetAccountActiveUseCase(get()) }
    viewModelOf(::AddAccountViewModel)
    viewModelOf(::AccountsViewModel)
}

val historyModule = module {
    factory<GetPaymentRequestsUseCase> { GetPaymentRequestsUseCaseImpl(get()) }
    viewModelOf(::HistoryViewModel)
}

val profileModule = module {
    viewModelOf(::ProfileViewModel)
}

val paymentRequestModule = module {
    single<PaymentRequestRepository> { PaymentRequestRepositoryImpl(get(), base = BASE_URL) }
    factory<CreatePaymentRequestUseCase> { CreatePaymentRequestUseCaseImpl(get()) }
    viewModelOf(::CreateRequestViewModel)
}

val publicPayModule = module {
    single<PublicPayRepository> { PublicPayRepositoryImpl(get(), base = BASE_URL) }
    viewModelOf(::PublicPayViewModel)
}

val shareModule = module {
    single<QRCodeGenerator> { QRCodeGenerator() }
    factory<GenerateQRCodeUseCase> { GenerateQRCodeUseCaseImpl(get()) }
    factory<QRCodeBitmapProvider> { QRCodeBitmapProviderImpl() }
    viewModelOf(::SharePaymentViewModel)
}

val appModule = module {
    includes(
        coreModule,
        authModule,
        verificationModule,
        completeSignupModule,
        dashboardModule,
        accountModule,
        historyModule,
        profileModule,
        paymentRequestModule,
        publicPayModule,
        shareModule
    )
}
