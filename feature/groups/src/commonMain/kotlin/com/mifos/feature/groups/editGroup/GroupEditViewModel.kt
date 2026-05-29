package com.mifos.feature.groups.editGroup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mifos.core.data.repository.GroupDetailsRepository
import com.mifos.room.entities.client.ClientEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

class GroupEditViewModel(val repository: GroupDetailsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(GroupEditState())
    val state: StateFlow<GroupEditState> = _state
    private var currentGroupId: Int = -1
    //val searchResults: List<ClientEntity>

    private fun updateState(update: (GroupEditState) -> GroupEditState) {
        _state.update(update)
    }

    //  FIX 1: loadInitialData
    fun loadInitialData(groupId: Int) {
        currentGroupId = groupId

        // If you want, load existing group members here
        // viewModelScope.launch { ... }
    }

    //  Actual API call
    private fun searchClients(query: String) {
        viewModelScope.launch {

            updateState { it.copy(isLoading = true) }

            runCatching {
                repository.searchClients(query) // implement this
            }.onSuccess { result ->

                updateState {
                    it.copy(
                        searchResults = result,
                        isLoading = false
                    )
                }

            }.onFailure {

                updateState { it.copy(isLoading = false) }
            }
        }
    }

    // ✅ FIX 3: Add Client
    fun addClientToGroup(client: ClientEntity) {

        updateState {
            it.copy(
                selectedClient = client,
                searchQuery = client.displayName ?: "",
                searchResults = emptyList()
            )
        }

        //  Call API if needed
        viewModelScope.launch {
                repository.addClientToGroup(currentGroupId, client.id)
        }
    }

    private var searchJob: Job? = null

    fun onSearchQueryChanged(query: String) {

        updateState { it.copy(searchQuery = query) }

        searchJob?.cancel()

        if (query.length < 2) {
            updateState { it.copy(searchResults = emptyList()) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(200)
            searchClients(query)
        }

    }

    override fun onCleared() {
        searchJob?.cancel() // Clear the JOB, when View-Model is destroyed.
        super.onCleared()
    }

}

