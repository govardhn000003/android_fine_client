/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.data.repository

import com.mifos.core.network.model.PostAuthenticationResponse
import com.mifos.core.common.utils.DataState
import com.mifos.core.network.model.OtpDeliveryResponse
import com.mifos.core.network.model.TwoFactorTokenResponse
import kotlinx.coroutines.flow.Flow

/**
 * Created by Aditya Gupta on 06/08/23.
 */

interface LoginRepository {

    suspend fun login(username: String, password: String): PostAuthenticationResponse
    fun requestOtp(baseToken: String): Flow<DataState<OtpDeliveryResponse>>
    fun validateOtp(baseToken: String, otpToken: String): Flow<DataState<TwoFactorTokenResponse>>

}
