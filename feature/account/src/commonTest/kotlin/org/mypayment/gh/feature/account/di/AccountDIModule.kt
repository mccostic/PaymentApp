package org.mypayment.gh.feature.account.di

import org.koin.dsl.module
import org.mypayment.gh.feature.account.FakeAccountRepository
import org.mypayment.gh.feature.account.domain.AccountRepository
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCase
import org.mypayment.gh.feature.account.domain.usecase.AddAccountUseCaseImpl
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCase
import org.mypayment.gh.feature.account.domain.usecase.GetAccountsUseCaseImpl

val testDashboardModule = module {
    // Fake repository
    single<AccountRepository> { FakeAccountRepository() }

    // Real use cases (they will use the fake repository)
    single<GetAccountsUseCase> { GetAccountsUseCaseImpl(get()) }
    single<AddAccountUseCase> { AddAccountUseCaseImpl(get()) }
}
