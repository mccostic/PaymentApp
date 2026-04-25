package org.mypayment.gh.feature.account.di

import org.koin.dsl.module
import org.mypayment.gh.feature.account.FakeAccountRepository
import org.mypayment.gh.feature.account.data.MockProviderRepository
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.ProviderRepository
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCase
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.GetProvidersUseCase
import org.mypayment.gh.feature.account.domain.usecase.GetProvidersUseCaseImpl

val testDashboardModule = module {
    single<AccountRepository> { FakeAccountRepository() }
    single<ProviderRepository> { MockProviderRepository() }

    single<GetAccountsUseCase> { GetAccountsUseCaseImpl(get()) }
    single<AddAccountUseCase> { AddAccountUseCaseImpl(get()) }
    single<GetProvidersUseCase> { GetProvidersUseCaseImpl(get()) }
}
