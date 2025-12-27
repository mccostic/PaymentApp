package org.mypayment.gh.app.di


import com.mypayment.gh.core.network.InMemoryTokenStore
import com.mypayment.gh.core.network.KtorClientFactory
import com.mypayment.gh.core.network.TokenRepository
import com.mypayment.gh.core.network.TokenRepositoryImpl
import com.mypayment.gh.core.network.TokenStore
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import org.mypayment.gh.feature.account.data.MockAccountRepository
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCase
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCaseImpl
import org.mypayment.gh.feature.account.presentation.AddAccountViewModel
import org.mypayment.gh.feature.auth.data.MockPhoneVerificationApiImpl
import org.mypayment.gh.feature.auth.data.MockPhoneVerificationRepositoryImpl
import org.mypayment.gh.feature.auth.data.PhoneVerificationApiImpl
import org.mypayment.gh.feature.auth.data.PhoneVerificationRepositoryImpl
import org.mypayment.gh.feature.auth.data.mapper.SendVerificationCodeResponseMapper
import org.mypayment.gh.feature.auth.data.mapper.SendVerificationCodeResponseToDomainMapper
import org.mypayment.gh.feature.auth.domain.PhoneVerificationApi
import org.mypayment.gh.feature.auth.domain.PhoneVerificationRepository
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeImpl
import org.mypayment.gh.feature.auth.domain.SendVerificationCodeUseCase
import org.mypayment.gh.feature.auth.presentation.PhoneNumberViewModel
import org.mypayment.gh.feature.dashboard.presentation.DashboardViewModel
import org.mypayment.gh.feature.share.data.MockPaymentRequestRepository
import org.mypayment.gh.feature.share.domain.PaymentRequestRepository
import org.mypayment.gh.feature.share.domain.usecase.GeneratePaymentLinkUseCase
import org.mypayment.gh.feature.share.domain.usecase.GeneratePaymentLinkUseCaseImpl
import org.mypayment.gh.feature.share.domain.usecase.GenerateQRCodeUseCase
import org.mypayment.gh.feature.share.domain.usecase.GenerateQRCodeUseCaseImpl
import org.mypayment.gh.feature.share.domain.usecase.QRCodeGenerator
import org.mypayment.gh.feature.share.presentation.SharePaymentViewModel
import org.mypayment.gh.feature.share.util.ClipboardManager
import org.mypayment.gh.feature.share.util.QRCodeBitmapProvider
import org.mypayment.gh.feature.share.util.QRCodeBitmapProviderImpl
import org.mypayment.gh.feature.verification.data.MockVerificationCodeApiImpl
import org.mypayment.gh.feature.verification.data.MockVerificationCodeRepositoryImpl
import org.mypayment.gh.feature.verification.data.VerificationCodeApiImpl
import org.mypayment.gh.feature.verification.data.VerificationCodeRepositoryImpl
import org.mypayment.gh.feature.verification.data.mapper.UserInfoResponseMapper
import org.mypayment.gh.feature.verification.data.mapper.UserInfoResponseToDomainMapper
import org.mypayment.gh.feature.verification.data.mapper.VerificationCodeResponseMapper
import org.mypayment.gh.feature.verification.data.mapper.VerificationCodeResponseToDomainMapper
import org.mypayment.gh.feature.verification.domain.VerificationCodeApi
import org.mypayment.gh.feature.verification.domain.VerificationCodeRepository
import org.mypayment.gh.feature.verification.domain.VerifyCodeUseCase
import org.mypayment.gh.feature.verification.domain.VerifyCodeUseCaseImpl
import org.mypayment.gh.feature.verification.presentation.VerificationViewModel


const val BASE_URL = "http://10.0.2.2:3000"

val coreModule = module {
    single<TokenStore> { InMemoryTokenStore() }
    single<TokenRepository>{ TokenRepositoryImpl(get()) }
    single { KtorClientFactory(host = BASE_URL, tokens = get()).create() }
}

val authMappersModule = module {
    single<SendVerificationCodeResponseMapper>{ SendVerificationCodeResponseToDomainMapper() }
    //single<UserDomainUiMapper> { UserDomainToUiMapper() }
}

val authModule = module {
   /* single<PhoneVerificationApi>{
        PhoneVerificationApiImpl(
            get(),
            base = BASE_URL,
            get()
        )
    }
    single<PhoneVerificationRepository>{ PhoneVerificationRepositoryImpl(get(), get()) }*/

    //mock
    single<PhoneVerificationApi>{
        MockPhoneVerificationApiImpl()
    }
    single<PhoneVerificationRepository>{ MockPhoneVerificationRepositoryImpl(get()) }
    //end mock

    factory<SendVerificationCodeUseCase>{ SendVerificationCodeImpl(get()) }
    viewModelOf(::PhoneNumberViewModel)
}


//verify OTP
val verificationCodeMappersModule = module {
    single<UserInfoResponseMapper>{ UserInfoResponseToDomainMapper() }
    single<VerificationCodeResponseMapper>{ VerificationCodeResponseToDomainMapper(get()) }
    //single<UserDomainUiMapper> { UserDomainToUiMapper() }
}

val VerificationCodeModule = module {
   /* single<VerificationCodeApi>{
        VerificationCodeApiImpl(
            get(),
            base = BASE_URL,
            get()
        )
    }
    single<VerificationCodeRepository>{ VerificationCodeRepositoryImpl(get(), get()) }*/

    //mock
    single<VerificationCodeApi>{
        MockVerificationCodeApiImpl()
    }
    single<VerificationCodeRepository>{ MockVerificationCodeRepositoryImpl(get(), get()) }

    factory<VerifyCodeUseCase>{ VerifyCodeUseCaseImpl(get()) }
    viewModelOf(::VerificationViewModel)
}

val dashboardModule = module {
    factory<GetAccountsUseCase>{ GetAccountsUseCaseImpl(get()) }
    viewModelOf(::DashboardViewModel)
}

val addAccountModule = module {
    single<AccountRepository>{ MockAccountRepository() }

    factory<AddAccountUseCase>{ AddAccountUseCaseImpl(get()) }

    viewModelOf(::AddAccountViewModel)
}

val shareModule = module {
    single<PaymentRequestRepository>{ MockPaymentRequestRepository() }
    single<QRCodeGenerator>{ QRCodeGenerator() }
    factory<GeneratePaymentLinkUseCase>{ GeneratePaymentLinkUseCaseImpl(get()) }
    factory<GenerateQRCodeUseCase>{ GenerateQRCodeUseCaseImpl(get()) }
    factory<QRCodeBitmapProvider>{ QRCodeBitmapProviderImpl() }
    viewModelOf(::SharePaymentViewModel)
}

val appModule = module {
    includes(
        coreModule,
        authMappersModule,
        authModule,
        verificationCodeMappersModule,
        VerificationCodeModule,
        dashboardModule,
        addAccountModule,
        shareModule)
}
