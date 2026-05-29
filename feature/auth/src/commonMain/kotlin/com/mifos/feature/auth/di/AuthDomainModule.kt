package com.mifos.feature.auth.di

import com.mifos.feature.auth.domain.LogoutUseCase
import org.koin.dsl.module

val authDomainModule = module {

    factory {
        LogoutUseCase(
            repository = get()
        )
    }
}
