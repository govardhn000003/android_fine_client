/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.network.di

import com.mifos.core.datastore.UserPreferencesRepository
import com.mifos.core.network.BaseApiManager
import com.mifos.core.network.KtorHttpClient
import com.mifos.core.network.KtorfitClient
import com.mifos.core.network.MifosInterceptor
import com.mifos.core.network.utils.FlowConverterFactory
import de.jensklingenberg.ktorfit.Ktorfit
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.dsl.module
import kotlin.coroutines.EmptyCoroutineContext.get
import com.mifos.core.network.apis.AuthApi
import com.mifos.core.network.services.UserService
import com.mifos.core.network.apis.UsersApi


val NetworkModule = module {
    //val baseUrl = AppConfig.BASE_URL

    single<HttpClient>(KtorClient) {
        val preferencesRepository = get<UserPreferencesRepository>()

        KtorHttpClient.config {
            install(Auth)
            install(MifosInterceptor) {
                repository = preferencesRepository
            }
        }
    }

    single<String>(BaseUrl) {
        val preferencesRepository = get<UserPreferencesRepository>()
        preferencesRepository.instanceUrl
    }

    single<KtorfitClient>(MifosClient) {
        KtorfitClient.builder()
            .httpClient(get(KtorClient))
            .baseURL(get<String>(BaseUrl))
            .build()
    }

    single { BaseApiManager.build(get()) }

    single { BaseApiManager(get(), get()) }
    //For the Above two statements, It currently Registers Both as separate single bindings — this is a bug,
    // you're registering two instances of the same class. Koin will use whichever is resolved first, and the other is wasted allocation. Clean this up as part of the migration.
    single<Ktorfit> {
        Ktorfit.Builder()
            .baseUrl(get<String>(BaseUrl))  // get<String>(BaseUrl)
            .httpClient(get<HttpClient>(KtorClient))
            .converterFactories(FlowConverterFactory())
            .build()
    }

    //  APIs (ADD THIS — missing in your code)
    single<AuthApi> {
        get<Ktorfit>().create()
    }

    single<UsersApi> {
        get<Ktorfit>().create()
    }
    //  Service layer (ADD THIS)
    single {
        UserService(
            usersApi = get(),
            authApi = get()
        )
    }

    /*//  APIs (ADD THIS — missing in your code)
    single<AuthApi> {
        get<Ktorfit>().create()
    }

    single<UsersApi> {
        get<Ktorfit>().create()
    }
    //  Service layer (ADD THIS)
    single {
        UserService(
            usersApi = get(),
            authApi = get()
        )
    }*/

    /*
            install(ContentNegotiation) {
                json(
                    Json {
                        encodeDefaults = true   // THIS FIXES YOUR ISSUE
                        ignoreUnknownKeys = true
                    }
                )
            }

            install(Auth)

            install(MifosInterceptor) {
                repository = preferencesRepository
            }
*/

}


