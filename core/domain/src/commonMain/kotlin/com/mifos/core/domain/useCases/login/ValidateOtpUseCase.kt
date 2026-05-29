package com.mifos.core.domain.useCases.login

import com.mifos.core.common.utils.DataState
import com.mifos.core.data.repository.LoginRepository
import com.mifos.core.network.model.TwoFactorTokenResponse
import kotlinx.coroutines.flow.Flow

class ValidateOtpUseCase(
    private val authRepository: LoginRepository,
) {
    operator fun invoke(
        baseToken: String,
        otpToken: String,
    ): Flow<DataState<TwoFactorTokenResponse>> {
        return authRepository.validateOtp(baseToken, otpToken)
    }
}