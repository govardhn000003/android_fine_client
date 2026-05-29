/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager
import co.touchlab.kermit.Logger.Companion as KermitLogger

actual val KtorHttpClient: HttpClient
    get() = HttpClient(OkHttp) {

        engine {
            preconfigured = OkHttpClient.Builder()
                .sslSocketFactory(
                    SSLContext.getInstance("TLS").apply {
                        init(
                            null,
                            arrayOf(
                                object : X509TrustManager {
                                    override fun checkClientTrusted(
                                        chain: Array<X509Certificate>,
                                        authType: String
                                    ) {}

                                    override fun checkServerTrusted(
                                        chain: Array<X509Certificate>,
                                        authType: String
                                    ) {}

                                    override fun getAcceptedIssuers(): Array<X509Certificate> =
                                        emptyArray()
                                }
                            ),
                            SecureRandom()
                        )
                    }.socketFactory,
                    object : X509TrustManager {
                        override fun checkClientTrusted(
                            chain: Array<X509Certificate>,
                            authType: String
                        ) {}

                        override fun checkServerTrusted(
                            chain: Array<X509Certificate>,
                            authType: String
                        ) {}

                        override fun getAcceptedIssuers(): Array<X509Certificate> =
                            emptyArray()
                    }
                )
                .hostnameVerifier { _, _ -> true }
                .build()
        }

        install(HttpTimeout) {
            socketTimeoutMillis = 60_000
            requestTimeoutMillis = 60_000
            connectTimeoutMillis = 60_000
        }

        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    KermitLogger.d(tag = "KtorClient", messageString = message)
                }
            }
            level = LogLevel.ALL
        }

        install(ContentNegotiation) {
            json(
                Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                    explicitNulls = false
                },
            )
        }
    }
/*In the above, OkHttp rejects self-signed certificates by default

TLS handshake never completes

Ktor reports ConnectTimeoutException

Trust-all SSL fixes handshake

Connection proceeds normally*/


/*
actual val KtorHttpClient: HttpClient
    get() = HttpClient(OkHttp) {
        install(HttpTimeout) {
            socketTimeoutMillis = 60_000
            requestTimeoutMillis = 60_000
        }

        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.ALL
            logger = object : Logger {
                override fun log(message: String) {
                    KermitLogger.d(tag = "KtorClient", messageString = message)
                }
            }
        }

        install(ContentNegotiation) {
            json(
                Json {
                    prettyPrint = true
                    isLenient = true
                    ignoreUnknownKeys = true
                    explicitNulls = false
                },
            )
        }
    }
*/

/* This Above code:

Installs timeouts

Logging

JSON serialization*/