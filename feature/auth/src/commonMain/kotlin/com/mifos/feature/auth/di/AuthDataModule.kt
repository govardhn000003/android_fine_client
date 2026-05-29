package com.mifos.feature.auth.di

import com.mifos.feature.auth.data.LogoutRepositoryImpl
import com.mifos.feature.auth.domain.LogoutRepository
import org.koin.dsl.module

val authDataModule = module {

    single<LogoutRepository> {
        LogoutRepositoryImpl(
            userPreferencesRepository = get()
        )
    }
}
