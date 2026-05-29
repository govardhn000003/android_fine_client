/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.network

import com.mifos.core.datastore.UserPreferencesRepository
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpClientPlugin
import io.ktor.client.request.HttpRequestPipeline
import io.ktor.client.request.header
import io.ktor.util.AttributeKey

class MifosInterceptor(
    private val repository: UserPreferencesRepository,
) {
    companion object Plugin : HttpClientPlugin<ConfigMifos, MifosInterceptor> {

        const val HEADER_TENANT = "Fineract-Platform-TenantId"
        const val HEADER_AUTH = "Authorization"
        private const val CONTENT_TYPE = "Content-Type"
        // ✅ NEW constant
        private const val HEADER_TWO_FACTOR = "Fineract-Platform-TwoFactorAccessToken"


        override val key: AttributeKey<MifosInterceptor> = AttributeKey("MifosInterceptor")

        /*override fun install(plugin: MifosInterceptor, scope: HttpClient) {
            scope.requestPipeline.intercept(HttpRequestPipeline.State) {
                val tenant = plugin.repository.getServerConfig.value.tenant
                val requestUrl = context.url.toString()
                context.header(CONTENT_TYPE, "application/json")
                context.header("Accept", "application/json")
                context.header(HEADER_TENANT, tenant)

                if(!requestUrl.contains("authentication")) {
                    plugin.repository.token?.let { token ->
                        if (token.isNotEmpty()) {
                            context.headers[HEADER_AUTH] = token
                        }
                    }
                    // ✅ NEW — Add 2FA token for all non-auth requests
                        // Called automatically before EVERY API request.
                    plugin.repository.twoFactorToken?.let { twoFactorToken ->
                        if (twoFactorToken.isNotEmpty()) {
                            context.headers[HEADER_TWO_FACTOR] = twoFactorToken
                        }
                    }
                }
                proceed()
            }
        }*/

        override fun install(plugin: MifosInterceptor, scope: HttpClient) {
            scope.requestPipeline.intercept(HttpRequestPipeline.State) {
                val tenant = plugin.repository.getServerConfig.value.tenant
                val requestUrl = context.url.toString()

                context.header(CONTENT_TYPE, "application/json")
                context.header("Accept", "application/json")
                context.header(HEADER_TENANT, tenant)

                if (!requestUrl.contains("authentication")) {
                    //  Only add Authorization if not already set
                    // This prevents overwriting the manual header from requestOtp
                    if (context.headers[HEADER_AUTH] == null) {
                        plugin.repository.token?.let { token ->
                            if (token.isNotEmpty()) {
                                context.headers[HEADER_AUTH] = token
                            }
                        }
                    }

                    //  Only add 2FA token for non-twofactor endpoints
                    if (!requestUrl.contains("twofactor")) {
                        plugin.repository.twoFactorToken?.let { twoFactorToken ->
                            if (twoFactorToken.isNotEmpty()) {
                                context.headers[HEADER_TWO_FACTOR] = twoFactorToken
                            }
                        }
                    }
                }
                proceed()
            }
        }

        override fun prepare(block: ConfigMifos.() -> Unit): MifosInterceptor {
            val config = ConfigMifos().apply(block)
            return MifosInterceptor(config.repository)
        }
    }
}

class ConfigMifos {
    lateinit var repository: UserPreferencesRepository
}
