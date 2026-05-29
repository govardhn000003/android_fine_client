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

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import coil3.network.HttpException
import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.Page
import com.mifos.core.common.utils.asDataStateFlow
import com.mifos.core.data.pagingSource.ClientListPagingSource
import com.mifos.core.data.repository.ClientListRepository
import com.mifos.core.network.datamanager.DataManagerClient
import com.mifos.core.network.datamanager.DataManagerGroups.UpdateGroupRequest
import com.mifos.core.network.model.GroupClientsResponse
import com.mifos.room.entities.client.ClientEntity
//import io.github.vinceglb.filekit.core.FileKitFile
import kotlinx.coroutines.flow.Flow

/**
 * Created by Aditya Gupta on 08/08/23.
 */
class ClientListRepositoryImp(
    private val dataManagerClient: DataManagerClient,
) : ClientListRepository {

    override fun getAllClients(): Flow<PagingData<ClientEntity>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
            ),
            pagingSourceFactory = {
                ClientListPagingSource(dataManagerClient)
            },
        ).flow
    }

    override fun allDatabaseClients(): Flow<DataState<Page<ClientEntity>>> {
        return dataManagerClient.allDatabaseClients
            .asDataStateFlow()
    }

    override suspend fun getGroupClients(groupId: Int): GroupClientsResponse {
        return dataManagerClient.getGroupClients(groupId)
    }

    override suspend fun searchClients(query: String): List<ClientEntity> {
        return try {
            dataManagerClient.searchClients(query)
        } catch (e: Exception) {
            emptyList() // prevent crash in UI
        }
    }

    override suspend fun addClientToGroup(groupId: Int, clientId: Int) {
        try {
            dataManagerClient.addClientToGroup(groupId, clientId)
        } catch (e: Exception) {
            throw e // or handle/log if needed
        }
    }


    //  Return the response so errors bubble up properly
    override suspend fun updateGroup(
        groupId: Int,
        request: UpdateGroupRequest
    ) {
        try {
            dataManagerClient.updateGroup(groupId, request)
        } catch (e: HttpException) {
            // Re-throw so ViewModel's runCatching.onFailure catches it
            throw Exception("HTTP ${e.message}")
        } catch (e: Exception) {
            throw e  // re-throw all other exceptions
        }
    }

/*    override suspend fun updateGroup(
        groupId: Int,
        request: UpdateGroupRequest
    ) {
        dataManagerClient.updateGroup(groupId, request)
    }*/



    /*override fun getGroupClients(groupId: Int): Flow<PagingData<ClientEntity>> {
        return dataManagerClient.getGroupClients(groupId)
            .asDataStateFlow()*//*Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                GroupClientsPagingSource(apiService, groupId)
            }
        ).flow*//*
    }*/
}
