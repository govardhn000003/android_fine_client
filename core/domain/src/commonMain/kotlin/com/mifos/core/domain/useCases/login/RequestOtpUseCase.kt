package com.mifos.core.domain.useCases.login

import com.mifos.core.common.utils.DataState
import com.mifos.core.data.repository.LoginRepository
import com.mifos.core.network.model.OtpDeliveryResponse
import kotlinx.coroutines.flow.Flow

class RequestOtpUseCase(
    private val authRepository: LoginRepository,
) {
    operator fun invoke(baseToken: String): Flow<DataState<OtpDeliveryResponse>> {
        return authRepository.requestOtp(baseToken)
    }
}