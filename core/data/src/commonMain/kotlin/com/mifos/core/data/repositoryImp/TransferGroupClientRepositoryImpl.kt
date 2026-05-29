package com.mifos.core.data.repositoryImp

import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.asDataStateFlow
import com.mifos.core.data.repository.TransferGroupClientRepository
import com.mifos.core.model.objects.groups.GetAllGroupsIdFilterResponse
import com.mifos.core.model.objects.groups.TransferClientsResponse
import com.mifos.core.model.objects.groups.TransferGroupClientsPayload
import com.mifos.core.network.datamanager.DataManagerGroups
import com.mifos.room.entities.group.GroupEntity
import com.mifos.room.entities.group.GroupWithAssociations
import kotlinx.coroutines.flow.Flow

class TransferGroupClientRepositoryImpl(val dataManagerGroups: DataManagerGroups,
) : TransferGroupClientRepository {

    override fun transferClient(
        clientId: Int,
        payload: TransferGroupClientsPayload,
    ): Flow<TransferClientsResponse> {

        return dataManagerGroups
            .transferClientsBetweenGroups(
                clientId,
                payload,
            )
    }

    //  Get clients of a specific group
    override fun getGroupClients(groupId: Int): Flow<GroupWithAssociations> {
        return dataManagerGroups.getGroupWithAssociations(groupId)

    }

    //  Get all groups for destination dropdown
    override fun getAllGroupsFilterByIdName(): Flow<DataState<List<GetAllGroupsIdFilterResponse>>> {
        return dataManagerGroups.getAllGroupsFilterByIdName()
            .asDataStateFlow()
    }
    /* override fun getGroupWithAssociations(groupId: Int): Flow<DataState<GroupWithAssociations>> {
        return dataManagerGroups.getGroupWithAssociations(groupId)
            .asDataStateFlow()
    } */


    /* = flow {
emit(DataState.Loading)
try {
    // POST /api/v1/clients/{clientId}?command=proposeAndAcceptTransfer
    apiService.transferClient(clientId, payload)
    emit(DataState.Success(Unit))
} catch (e: Exception) {
    emit(DataState.Error(e))
}*/

}
