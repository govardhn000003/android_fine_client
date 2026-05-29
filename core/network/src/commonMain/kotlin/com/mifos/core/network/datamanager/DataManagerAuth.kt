/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.network.datamanager

import co.touchlab.kermit.Logger
import com.mifos.core.network.BaseApiManager
import com.mifos.core.network.model.OtpDeliveryResponse
import com.mifos.core.network.model.PostAuthenticationRequest
import com.mifos.core.network.model.PostAuthenticationResponse
import com.mifos.core.network.model.TwoFactorTokenResponse

/**
 * Created by Rajan Maurya on 19/02/17.
 */
class DataManagerAuth(
    private val baseApiManager: BaseApiManager,
) {
    /**
     * @param username Username
     * @param password Password
     * @return Basic OAuth
     */
    suspend fun login(username: String, password: String): PostAuthenticationResponse {
        val body = PostAuthenticationRequest(username = username, password = password)
        return baseApiManager.clientService.authenticate(body, true)
    }

    suspend fun requestOtp( baseToken: String, ): OtpDeliveryResponse {
        Logger.d("requestOtp", Throwable("requestOtp_AuthHeader = $baseToken"))
        return baseApiManager.clientService.requestOtp( authHeader = "Basic $baseToken", deliveryMethod = "email", )
    }

    suspend fun validateOtp( baseToken: String, otpToken: String, ): TwoFactorTokenResponse {
        return baseApiManager.clientService.validateOtp( authHeader = "Basic $baseToken", otpToken = otpToken, )
    }

    /*suspend fun logout() {
        baseApiManager.post(
            url = "/authentication/logout"
        )
    }*/
}
