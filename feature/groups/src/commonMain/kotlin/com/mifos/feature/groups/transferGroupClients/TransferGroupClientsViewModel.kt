package com.mifos.feature.groups.transferGroupClients

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mifos.core.common.utils.DataState
import com.mifos.core.data.repository.TransferGroupClientRepository
import com.mifos.core.model.objects.groups.GetAllGroupsIdFilterResponse
import com.mifos.core.model.objects.groups.TransferGroupClientsPayload
import com.mifos.room.entities.client.ClientEntity
import com.mifos.room.entities.group.GroupEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class TransferGroupClientsViewModel(
    private val repository: TransferGroupClientRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TransferClientUiState>(TransferClientUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _groupClients = MutableStateFlow<List<ClientEntity>>(emptyList())
    val groupClients = _groupClients.asStateFlow()

    private val _allGroups = MutableStateFlow<List<GetAllGroupsIdFilterResponse>>(emptyList())
    val allGroups = _allGroups.asStateFlow()

    //val allGroups = _allGroups.asStateFlow()
    
    //  Load group clients using DataManagerGroups pattern
    fun loadGroupClients(
        groupId: Int,
    ) = viewModelScope.launch {

        _uiState.value = TransferClientUiState.Loading

        repository
            .getGroupClients(groupId)
            .catch { exception ->

                _uiState.value =
                    TransferClientUiState.Error(
                        exception.message ?: "Failed to load clients",
                    )
            }
            .collect { response ->

                _groupClients.value =
                    response.clientMembers ?: emptyList()

                _uiState.value =
                    TransferClientUiState.Idle
            }
    }

    //  Transfer using your repository pattern — asDataStateFlow()
    fun transferClient(
        sourceGroupId: Int,
        payload: TransferGroupClientsPayload,
    ) = viewModelScope.launch {

        _uiState.value = TransferClientUiState.Loading

        repository
            .transferClient(
                sourceGroupId,
                payload,
            )
            .catch { exception ->

                _uiState.value =
                    TransferClientUiState.Error(
                        exception.message ?: "Transfer failed",
                    )
            }
            .collect { response ->

                // response.resourceId available here

                _uiState.value =
                    TransferClientUiState.Success
            }
    }

    fun loadAllGroupsFilterByIdName() = viewModelScope.launch {

        _uiState.value = TransferClientUiState.Loading

        repository
            .getAllGroupsFilterByIdName()
            .catch { exception ->

                _uiState.value =
                    TransferClientUiState.Error(
                        exception.message ?: "Failed to load groups",
                    )
            }
            .collect { result ->

                when (result) {
                    is DataState.Loading -> {
                        _uiState.value =
                            TransferClientUiState.Loading
                    }
                    is DataState.Success -> {
                        _allGroups.value =
                            result.data
                        _uiState.value =
                            TransferClientUiState.Idle
                    }
                    is DataState.Error -> {
                        _uiState.value =
                            TransferClientUiState.Error(
                                result.exception.message
                                    ?: "Failed to load groups",
                            )
                    }
                }
            }
    }

    //  Load all groups using DataManagerGroups pattern
    /*
        fun loadAllGroups() = viewModelScope.launch {
            repository.getAllGroups().collect { result ->
                when (result) {
                    is DataState.Loading -> { */
    /* already handled by uiState *//*

                }

                is DataState.Success -> _allGroups.value = result.data
                is DataState.Error -> _uiState.value =
                    TransferClientUiState.Error("Failed to load groups")
            }
        }
    }
*/

}

sealed interface TransferClientUiState {
    data object Idle : TransferClientUiState
    data object Loading : TransferClientUiState
    data object Success : TransferClientUiState
    data class Error(val message: String) : TransferClientUiState
}

