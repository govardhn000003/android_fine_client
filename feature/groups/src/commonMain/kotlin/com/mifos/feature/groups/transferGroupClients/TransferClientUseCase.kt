package com.mifos.feature.groups.transferGroupClients

import com.mifos.core.data.repository.TransferGroupClientRepository
import com.mifos.core.model.objects.groups.TransferGroupClientsPayload

class TransferClientUseCase(private val repository: TransferGroupClientRepository,
) { // This class, encapsulate Business logic. optionally validate inputs
        // Avoid direct repository usage in ViewModel.

    operator fun invoke(clientId: Int, payload: TransferGroupClientsPayload) =
        repository.transferClient(clientId, payload)

}
