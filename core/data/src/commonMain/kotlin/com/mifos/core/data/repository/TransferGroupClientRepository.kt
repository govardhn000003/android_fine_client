package com.mifos.core.data.repository

import com.mifos.core.common.utils.DataState
import com.mifos.core.model.objects.groups.GetAllGroupsIdFilterResponse
import com.mifos.core.model.objects.groups.TransferClientsResponse
import com.mifos.core.model.objects.groups.TransferGroupClientsPayload
import com.mifos.room.entities.group.GroupEntity
import com.mifos.room.entities.group.GroupWithAssociations
import kotlinx.coroutines.flow.Flow

interface TransferGroupClientRepository {
    fun transferClient(clientId: Int, payload: TransferGroupClientsPayload): Flow<TransferClientsResponse>
    //  Load clients of current group to show in dropdown
    fun getGroupClients(groupId: Int): Flow<GroupWithAssociations>

    //  Load all groups to show destination dropdown
    fun getAllGroupsFilterByIdName(): Flow<DataState<List<GetAllGroupsIdFilterResponse>>>

}