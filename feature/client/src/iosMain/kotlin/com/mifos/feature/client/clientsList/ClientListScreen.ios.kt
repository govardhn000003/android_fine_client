/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.client.clientsList

import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.paging.PagingData
import com.mifos.room.entities.client.ClientEntity
import kotlinx.coroutines.flow.Flow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import org.koin.compose.viewmodel.koinViewModel


@Composable
internal actual fun LazyColumnForClientListApi(
    pagingFlow: Flow<PagingData<ClientEntity>>,
    onRefresh: () -> Unit,
    onClientSelect: (Int) -> Unit,
    fetchImage: (Int) -> Unit,
    images: Map<Int, ByteArray?>,
    modifier: Modifier,
    sort: SortTypes?,
    onUpdateOffices: (List<String?>) -> Unit,
) { // Gov-Edited this one.

    // 🔥 Local state (manual list)

    val clientList = remember { mutableStateListOf<ClientEntity>() }
    val viewModel: ClientListViewModel = koinViewModel()

    //val clientList by viewModel.clientList.collectAsState()

    var page by remember { mutableStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var hasMoreData by remember { mutableStateOf(true) }

    //  Initial Load
/*
    LaunchedEffect(Unit) {
        loadMoreClients(
            page = page,
            onResult = { newItems ->
                clientList.addAll(newItems)
                page++
                isLoading = false
                hasMoreData = newItems.isNotEmpty()
            }
        )
    }

    LazyColumn {

        // 🔹 Client Items
        items(clientList) { client ->

            ClientItemRow(
                client = client,
                isSelected = selectedItems.contains(client),
                isSelectionMode = isInSelectionMode,
                onClick = {
                    if (isInSelectionMode) {
                        if (selectedItems.contains(client)) {
                            selectedItems.remove(client)
                        } else {
                            selectedItems.add(client)
                        }
                    } else {
                        onClientSelect(client.id ?: -1)
                    }
                },
                onLongClick = {
                    selectedMode()
                    selectedItems.add(client)
                }
            )
        }

        // 🔹 Load More Trigger
        item {

            if (hasMoreData) {

                LaunchedEffect(clientList.size) {
                    if (!isLoading) {
                        isLoading = true

                        loadMoreClients(
                            page = page,
                            onResult = { newItems ->
                                clientList.addAll(newItems)
                                page++
                                isLoading = false
                                hasMoreData = newItems.isNotEmpty()
                            }
                        )
                    }
                }

                // 🔹 Loader UI
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
*/

}

@Composable
fun ClientItemRow(
    client: ClientEntity,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(16.dp)
    ) {

        Text(
            text = client.displayName ?: "-",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
