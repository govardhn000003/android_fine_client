package com.mifos.core.domain.useCases.login

import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.asDataStateFlow
import com.mifos.core.data.repository.LoginRepository
import com.mifos.core.network.model.PostAuthenticationResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Created by Aditya Gupta on 11/02/24.
 */

class LoginUseCase(
    private val loginRepository: LoginRepository,
) {
    operator fun invoke(
        username: String,
        password: String,
    ): Flow<DataState<PostAuthenticationResponse>> = flow {
        emit(loginRepository.login(username, password))
    }.asDataStateFlow()
}