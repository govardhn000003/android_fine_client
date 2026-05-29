package com.mifos.feature.groups.editGroup

import com.mifos.room.entities.client.ClientEntity
import kotlinx.serialization.Serializable

data class GroupEditState(
    var searchQuery: String = "",
    var searchResults: List<ClientEntity> = emptyList(),
    var selectedClient: ClientEntity? = null,
    val isLoading: Boolean = false
)

