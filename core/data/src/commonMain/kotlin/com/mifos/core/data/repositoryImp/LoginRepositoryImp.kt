/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.data.repositoryImp

import com.mifos.core.data.repository.LoginRepository
import com.mifos.core.network.datamanager.DataManagerAuth
import com.mifos.core.network.model.PostAuthenticationResponse
import com.mifos.core.common.utils.DataState
import com.mifos.core.network.model.OtpDeliveryResponse
import com.mifos.core.network.model.TwoFactorTokenResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Created by Aditya Gupta on 06/08/23.
 */

class LoginRepositoryImp(
    private val dataManagerAuth: DataManagerAuth,
) : LoginRepository {

    override suspend fun login(username: String, password: String): PostAuthenticationResponse {
        return dataManagerAuth.login(username.trim(), password.trim())
    }

    override fun requestOtp( baseToken: String, ): Flow<DataState<OtpDeliveryResponse>> = flow {
        emit(DataState.Loading)
        try {
            val response = dataManagerAuth.requestOtp(baseToken)
            emit(DataState.Success(response))

        }
        catch (e: Exception) { emit(DataState.Error(e)) }
    }

        // Validate OTP.
        override fun validateOtp( baseToken: String, otpToken: String ): Flow<DataState<TwoFactorTokenResponse>> = flow {
            emit(DataState.Loading)
            try {
                val response = dataManagerAuth.validateOtp( baseToken = baseToken, otpToken = otpToken, )
                emit( DataState.Success(response) )
            }
            catch (e: Exception) { emit(DataState.Error(e))
            }
        }

}
