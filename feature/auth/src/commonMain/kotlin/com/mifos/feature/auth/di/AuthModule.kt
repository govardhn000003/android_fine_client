/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.auth.di

import com.mifos.core.data.repository.LoginRepository
import com.mifos.core.data.repositoryImp.LoginRepositoryImp
import com.mifos.core.domain.useCases.PasswordValidationUseCase
import com.mifos.core.domain.useCases.UsernameValidationUseCase
import com.mifos.core.domain.useCases.login.LoginUseCase
import com.mifos.core.domain.useCases.login.RequestOtpUseCase
import com.mifos.core.domain.useCases.login.ValidateOtpUseCase
import com.mifos.feature.auth.login.LoginViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val AuthModule = module {

    single<LoginRepository> {
        LoginRepositoryImp(
            dataManagerAuth = get(),   //  DataManagerAuth injected
        )
    }

    // ─── UseCases ─────────────────────────────────────────────────

    //  Existing
    factory { LoginUseCase(
        loginRepository = get()
    ) }

    factory { UsernameValidationUseCase() }
    factory { PasswordValidationUseCase() }

    //  NEW — Add These Two
    factory { RequestOtpUseCase(authRepository = get()) }
    factory { ValidateOtpUseCase(authRepository = get()) }

    // ─── ViewModel ────────────────────────────────────────────────
    //  This stays same — viewModelOf auto-resolves all params
    viewModelOf(::LoginViewModel)

    viewModelOf(::LoginViewModel)
}