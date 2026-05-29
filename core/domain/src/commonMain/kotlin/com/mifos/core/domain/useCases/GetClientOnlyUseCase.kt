package com.mifos.core.domain.useCases

import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.asDataStateFlow
import com.mifos.core.data.repository.ClientDetailsRepository
import com.mifos.room.entities.client.ClientEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GetClientOnlyUseCase(
    private val repository: ClientDetailsRepository,
) {

    operator fun invoke(clientId: Int): Flow<DataState<ClientEntity>> = flow {
        val client = repository.getClient(clientId)
        emit(client)
    }.asDataStateFlow()

}