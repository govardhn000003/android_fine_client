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

import androidx.paging.PagingData
import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.Page
import com.mifos.core.network.datamanager.DataManagerGroups.UpdateGroupRequest
import com.mifos.core.network.model.GroupClientsResponse
import com.mifos.room.entities.client.ClientEntity
import kotlinx.coroutines.flow.Flow

/**
 * Created by Aditya Gupta on 08/08/23.
 */
interface ClientListRepository {

    fun getAllClients(): Flow<PagingData<ClientEntity>>

    fun allDatabaseClients(): Flow<DataState<Page<ClientEntity>>>

    suspend fun getGroupClients(groupId: Int): GroupClientsResponse//List<ClientEntity>

    suspend fun searchClients(query: String): List<ClientEntity>

    suspend fun addClientToGroup(groupId: Int, clientId: Int)

    // Edit Group basic Info.
    suspend fun updateGroup(
        groupId: Int,
        request: UpdateGroupRequest
    )

    //fun getGroupClients(groupId: Int): Flow<PagingData<ClientEntity>>
    //suspend fun submitEkyc(documentName: String, filePath: String): Boolean

}
