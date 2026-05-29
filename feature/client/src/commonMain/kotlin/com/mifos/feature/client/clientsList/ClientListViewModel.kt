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

import androidclient.feature.client.generated.resources.Res
import androidclient.feature.client.generated.resources.feature_client_failed_to_load_client
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.filter
import androidx.paging.map
import co.touchlab.kermit.Logger
import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.Page
import com.mifos.core.data.repository.ClientDetailsRepository
import com.mifos.core.data.repository.ClientListRepository
import com.mifos.core.datastore.UserPreferencesRepository
import com.mifos.core.network.datamanager.DataManagerGroups.UpdateGroupRequest
import com.mifos.core.network.model.GroupClientsResponse
import com.mifos.core.network.model.Status
import com.mifos.core.network.model.toGroupDateEntity
import com.mifos.core.ui.util.BaseViewModel
import com.mifos.core.ui.util.imageToByteArray
import com.mifos.core.ui.util.toDateString
import com.mifos.feature.client.clientsList.ClientListEvent.*
import com.mifos.feature.client.clientsList.ClientListState.DialogState
import com.mifos.room.entities.client.ClientEntity
import com.mifos.room.entities.client.ClientStatusEntity
import com.mifos.room.entities.group.GroupDateEntity
import com.mifos.room.entities.group.GroupEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.runCatching

internal class ClientListViewModel(
    private val repository: ClientListRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val clientDetailsRepo: ClientDetailsRepository,
) : BaseViewModel<ClientListState, ClientListEvent, ClientListAction>(
    initialState = ClientListState(
        dialogState = null,
        groupClients = emptyList(),
        clients = emptyList(),
        isOnline = false,
        clientsFlow = null,
        unfilteredClients = emptyList(),
        isSearchLoading = false,
        searchResults = emptyList(),
        groupOfficeId = 0
    ),
) {

    private val _events = MutableSharedFlow<ClientListEvent>()
    val events = _events.asSharedFlow()

    fun setGroupId(groupId: Int) {
        currentGroupId = groupId

    }

    private var currentGroupId: Int = -1

    override fun handleAction(action: ClientListAction) {
        when (action) {
            is ClientListAction.RefreshClients -> refreshClients()
            is ClientListAction.OnDismissDialog -> dismissDialog()
            is ClientListAction.OnClientClick -> sendEvent(OnClientClick(action.clientId))
            is ClientListAction.Internal.ReceiveClientResult -> handleClientResult(action.result)
            is ClientListAction.Internal.ReceiveClientResultFromDb -> handleClientResultFromDb(
                action.result,
            )

            is ClientListAction.FetchImage -> fetchClientImage(action.clientId)
            is ClientListAction.LoadGroupClients -> {
                //  Set groupId first
                setGroupId(action.groupId)
                //  Then load — processGroupClients already clears stale state now
                //  Only load if not already loaded for this groupId
                if (!state.isGroupDataLoaded || state.selectedGroup?.id != action.groupId) {
                    processGroupClients(action.groupId)
                }

            }

            ClientListAction.LoadClients -> {
                loadClients()
            }

            ClientListAction.ActivateSearch -> {
                updateState {
                    it.copy(
                        isSearchActive = true,
                    )
                }
            }

            ClientListAction.DismissSearch -> {
                updateState {
                    it.copy(
                        isSearchActive = false,
                    )
                }
            }

            ClientListAction.NavigateToCreateClient -> sendEvent(NavigateToCreateClient)

            is ClientListAction.OnQueryChange -> {
                updateState {
                    it.copy(
                        searchQuery = action.query,
                    )
                }
            }

            ClientListAction.ToggleFilterVisibility -> toggleFilterVisibility()
            is ClientListAction.HandleSortClick -> handleSortClick(action.sort)
            is ClientListAction.OnUpdateOffice -> onUpdateOffice(action.offices)
            is ClientListAction.HandleFilterClick -> handleFilterClick(
                action.filter,
                action.filterType,
            )

            ClientListAction.ClearFilters -> clearFilters()

            is ClientListAction.NavigateToGroupEdit -> {
                sendEvent(OnNavigateToGroupEdit(action.groupId))
            }

            is ClientListAction.OnSearchQueryChange -> {
                onSearchQueryChanged(action.query)
            }

            is ClientListAction.AddClientToGroup -> { //For Select a client (UI state Update)
                selectClient(action.client)  //  UI state only, NO API call here.
            }

            is ClientListAction.SubmitAddClient -> {
                addClientToGroupApi(action.client)
            }
                // Edit Group basic Info.
            ClientListAction.OpenEditGroupDialog -> {

                val group = state.selectedGroup

                if (group != null) {
                        // Better To Store "GroupEntity", When you Loaded Group Data.
                    updateState {
                        it.copy(
                            showEditGroupDialog = true,

                            groupName = it.groupName,
                            groupStaff = group.staffName ?: "",

                            //  FIX: safe call
                            activatedOn = if(group.activationDate.isNotEmpty()){group.activationDate.toDateString()} else "",
                            //submittedOn = group.submittedOn?.toDateString() ?: "",

                            externalId = group.externalId ?: ""
                        )

                    }
                }else {
                    sendEvent(ShowToast("Group data not loaded"))
                }
            }

            ClientListAction.CloseEditGroupDialog -> {
                updateState { it.copy(showEditGroupDialog = false) }
            }

            is ClientListAction.OnGroupNameChange -> {
                updateState { it.copy(groupName = action.name) }
            }

            is ClientListAction.OnGroupStaffIdChange -> {
                updateState { it.copy(groupStaffId = action.staff) }
            }

            is ClientListAction.OnExternalIdChange -> {
                updateState { it.copy(externalId = action.externalId) }
            }

            ClientListAction.SubmitGroupEdit -> {
                updateGroup()
            }

            is ClientListAction.ForceReloadGroupClients -> {
                //  Reset flag and reload
                //  Reset flag so processGroupClients actually runs
                updateState {
                    it.copy(
                        isGroupDataLoaded = false,
                        isGroupLoading = true,     //  show spinner immediately
                        groupClients = emptyList(), //  clear stale list
                        clients = emptyList(),
                    )
                }

                processGroupClients(currentGroupId)
            }
        }
    }

    private fun updateState(update: (ClientListState) -> ClientListState) {
        mutableStateFlow.update(update)
    }

    private fun dismissDialog() {
        updateState { it.copy(dialogState = null) }
    }

    private fun refreshClients() = loadClients()

    private fun loadClients() {
        viewModelScope.launch {
            val userStatus = userPreferencesRepository.userInfo.first().userStatus
            if (userStatus) {
                processClientsFromDb()
            } else {
                processClientsFromApi()
            }
        }
    }

    // Load Client data in PAGE WISE.
    private fun processClientsFromApi() {

        viewModelScope.launch {

            runCatching {

                repository.getAllClients()

            }.onSuccess { result ->

                sendAction(
                    ClientListAction.Internal.ReceiveClientResult(result),
                )

            }.onFailure {

                updateState {

                    it.copy(
                        dialogState = DialogState.Error(
                            "Failed to load clients",
                        ),
                    )
                }
            }
        }
    }

    // LOAD ALL Clients.

    private fun processClientsFromDb() {
        viewModelScope.launch {
            repository.allDatabaseClients().collect { result ->
                sendAction(ClientListAction.Internal.ReceiveClientResultFromDb(result))
            }
        }
    }

    // Group Clients Info.
    private fun processGroupClients(groupId: Int) {
        viewModelScope.launch {

            //  Clear stale clients AND set loading
            updateState {
                it.copy(
                    isGroupLoading = true,
                    clients = emptyList(),        //  Clear stale data
                    groupClients = emptyList(),   //  Clear stale data
                    clientsFlow = null,
                    dialogState = null,
                )
            }

            runCatching {
                repository.getGroupClients(groupId)
            }.onSuccess { response ->

                val clients = response.clientMembers.map { member ->
                    ClientEntity(
                        id = member.id ?: 0,
                        accountNo = member.accountNo,
                        displayName = member.displayName,
                        officeName = response.officeName,
                        officeId = response.officeId ?: 0,
                        status = member.status,
                        externalId = member.externalId,
                        mobileNo = member.mobileNo,
                    )
                }

                val selectedGroupEntity = response.toGroupEntity()
                val staffIdText = response.staffId?.toString() ?: ""

                updateState {
                    it.copy(
                        isGroupLoading = false,
                        isGroupDataLoaded = true,
                        groupClients = clients,
                        clients = clients,
                        dialogState = null,
                        showEditGroupDialog = false,
                        clientsFlow = null,
                        groupOfficeId = response.officeId,
                        selectedGroup = selectedGroupEntity,
                        groupName = TextFieldValue(
                            text = response.groupName ?: "",
                            selection = TextRange((response.groupName ?: "").length),
                        ),
                        externalId = "",
                        groupStaffId = TextFieldValue(
                            text = staffIdText,
                            selection = TextRange(staffIdText.length),
                        ),
                        groupStaffName = response.staffName ?: "",
                        groupStaffIdInput = response.staffId?.toString() ?: "",
                    )
                }

            }.onFailure { throwable ->
                updateState {
                    it.copy(
                        isGroupLoading = false,
                        isGroupDataLoaded = false, // Allow For Retry
                        dialogState = DialogState.Error(
                            throwable.message ?: "Error loading group clients",
                        ),
                    )
                }
            }
        }
    }

    private fun handleClientResultFromDb(result: DataState<Page<ClientEntity>>) {
        when (result) {
            is DataState.Loading ->{
                //  DO NOTHING for group mode
            }
            is DataState.Error -> updateState {
                it.copy(
                    dialogState = DialogState.Error(
                        result.exception.message
                            ?: Res.string.feature_client_failed_to_load_client.toString(),
                    ),
                )
            }

            is DataState.Success -> updateState {
                val data = result.data.pageItems
                if (data.isEmpty()) {
                    it.copy(isEmpty = true, dialogState = null)
                } else {
                    it.copy(clients = data, dialogState = null, unfilteredClients = data)
                }
            }
        }
    }


private fun handleClientResult(
    result: Flow<PagingData<ClientEntity>>,
) {
    updateState {
        it.copy(
            clientsFlow = result,
            dialogState = null,
            unfilteredClientsFlow = result,
        )
    }
}

    private fun fetchClientImage(clientId: Int) {
        viewModelScope.launch {
            clientDetailsRepo.getImage(clientId).collect { result ->
                when (result) {
                    is DataState.Error -> {}
                    DataState.Loading -> {}
                    is DataState.Success -> {
                        val imageBytes = imageToByteArray(result.data)
                        updateState { state ->
                            state.copy(
                                clientImages = state.clientImages + (clientId to imageBytes),
                            )
                        }
                    }
                }
            }
        }
    }

    private fun handleSortClick(sort: SortTypes?) {
        updateState {
            val sortedList = when (sort) {
                SortTypes.NAME -> it.clients.sortedBy { it.displayName?.lowercase() }
                SortTypes.ACCOUNT_NUMBER -> it.clients.sortedBy { it.accountNo }
                SortTypes.EXTERNAL_ID -> it.clients.sortedBy { it.externalId }
                else -> it.clients
            }

            it.copy(
                sort = sort,
                clients = sortedList,
            )
        }
    }

    private fun toggleFilterVisibility() {
        updateState {
            it.copy(
                isFilterVisible = !it.isFilterVisible,
            )
        }
    }

    private fun onUpdateOffice(offices: List<String?>) {
        updateState {
            it.copy(
                officeNames = (offices + it.officeNames).distinct().sortedBy { it },
            )
        }
    }

    private fun handleFilterClick(filter: String, filterType: FilterType) {
        updateState {
            val newSelectedStatus = if (filterType == FilterType.STATUS) {
                if (filter in it.selectedStatus) {
                    it.selectedStatus - filter
                } else {
                    it.selectedStatus + filter
                }
            } else {
                it.selectedStatus
            }
            val newSelectedOffices = if (filterType == FilterType.OFFICE) {
                if (filter in it.selectedOffices) {
                    it.selectedOffices - filter
                } else {
                    it.selectedOffices + filter
                }
            } else {
                it.selectedOffices
            }

            fun keep(client: ClientEntity): Boolean {
                val statusMatch =
                    newSelectedStatus.isEmpty() || client.status?.value in newSelectedStatus
                val officeMatch = newSelectedOffices.isEmpty() || (client.officeName
                    ?: "Null") in newSelectedOffices

                return statusMatch && officeMatch
            }

            val filteredList = it.unfilteredClients.filter { client ->
                keep(client)
            }

            val filteredFlow = it.unfilteredClientsFlow?.map { clients ->
                clients.filter { client ->
                    keep(client)
                }
            }
            it.copy(
                selectedStatus = newSelectedStatus,
                selectedOffices = newSelectedOffices,
                clients = filteredList,
                clientsFlow = filteredFlow,
            )
        }
    }

    private fun clearFilters() {
        updateState {
            it.copy(
                clients = it.unfilteredClients,
                clientsFlow = it.unfilteredClientsFlow,
                sort = null,
                selectedStatus = emptyList(),
                selectedOffices = emptyList(),
            )
        }
    }

    fun GroupClientsResponse.toGroupEntity(): GroupEntity {
        return GroupEntity(
            id = groupId,

            accountNo = accountNo,

            name = groupName,

            active = active,

            sync = false, // default

            status = status?.toClientStatusEntity(), // map this

            activationDate = activationDate ?: emptyList(),

            officeId = officeId,
            officeName = officeName,

            centerId = centerId,
            centerName = centerName,

            staffId = staffId,
            staffName = staffName,

            hierarchy = hierarchy,

            groupLevel = groupLevel?.toIntOrNull() ?: 0,

            timeline = null,

            groupDate = timeline?.toGroupDateEntity(groupId),

            externalId = null // API not giving here
        )
    }

    fun Status.toClientStatusEntity(): ClientStatusEntity {
        return ClientStatusEntity(
            id = 0,
            value = this.value,
            code = this.code
        )
    }


    // Load Ones Filter locally.
    private fun searchClients(query: String) {
        val filtered = state.groupClients.filter {
            it.displayName?.contains(query, ignoreCase = true) == true ||
                    it.accountNo?.contains(query) == true ||
                    it.externalId?.contains(query) == true
        }
    }

    //  FIX 3: Add Client
    fun addClientToGroupApi(client: ClientEntity) {

        updateState {
            it.copy(
                selectedClient = client,
                searchQuery = client.displayName ?: "",
                searchResults = emptyList(),
            )
        }
            //  Call API if needed
        viewModelScope.launch {

            updateState { it.copy(isSearchLoading = true) }

            runCatching {
                repository.addClientToGroup(currentGroupId, client.id)
            }.onSuccess {

                //  Update UI immediately
                updateState { currentState ->

                    val updatedList = currentState.groupClients + client

                    currentState.copy(
                        isSearchLoading = false,
                        groupClients = updatedList,   // Update group list
                        clients = updatedList,        // Update UI list
                        searchResults = emptyList(),
                        searchQuery = ""
                    )
                }

                // EMIT EVENT
                sendEvent(ShowToast("Client added successfully"))
/*
                _events.emit(
                    ShowToast("Client added to group successfully")
                )
*/
            }.onFailure {

                updateState { it.copy(isSearchLoading = false) }
                sendEvent(ClientListEvent.ShowToast("Failed add Client"))
                // Optional: show error
            }
        }
    }

    private var searchJob: Job? = null

    private fun onSearchQueryChanged(query: String) {
        updateState { it.copy(searchQuery = query) }
        searchJob?.cancel()
        if (query.length < 2) {
            updateState { it.copy(searchResults = emptyList()) }
            return
        }
        searchJob = viewModelScope.launch {

            delay(300)
            updateState { it.copy(isSearchLoading = true) }

            runCatching {
                repository.searchClients(query)   //  CORRECT
            }.onSuccess { apiResult ->

                //val groupClientIds = state.groupClients.map { it.id }.toSet()
                //Logger.
                Logger.d("@@@", Throwable("CCCLLL: ${apiResult.size}"))

                /*val groupOfficeId = state.groupOfficeId
                val filtered = apiResult.filter { client ->
                    client.officeId == groupOfficeId &&
                    client.id !in groupClientIds   //  Remove already added clients
                }*/

                val groupClients = state.groupClients

                val filteredResults = apiResult.filter { searchClient ->
                    groupClients.none { it.id == searchClient.id }
                }

                updateState {
                    it.copy(
                        searchResults = filteredResults,   //  FILTERED
                        isSearchLoading = false
                    )
                }

            }.onFailure {
                updateState { it.copy(isSearchLoading = false) }
            }
        }
    }

    override fun onCleared() {
        searchJob?.cancel() // Clear the JOB, when View-Model is destroyed.
        super.onCleared()
    }

    private fun selectClient(client: ClientEntity) {

        updateState {
            it.copy(
                selectedClient = client,
                searchQuery = client.displayName ?: "",
                searchResults = emptyList(),
            )
        }
    }

    private fun updateGroup() {
        //  Read state snapshot BEFORE launching coroutine
        val groupId = currentGroupId
        val name = state.groupName.text.toString().trim()
        val externalId = state.externalId
        val staffId = state.groupStaffId.text.toString().trim()   // store staffId (TextFieldValue), not display name

        //  Guard: don't proceed if groupId not set
        if (groupId == -1) {
            viewModelScope.launch {
                sendEvent(ShowToast("Group ID not found. Please try again."))
            }
            return
        }

        //  Launch coroutine OUTSIDE updateState
        viewModelScope.launch {
            //updateState { it.copy(dialogState = DialogState.Loading) }

            runCatching {
                repository.updateGroup(
                    groupId = groupId,
                    request = UpdateGroupRequest(
                        name = name.toString(),
                        externalId = externalId,
                        staffId = staffId.toInt(),
                    )
                )
            }.onSuccess {
                updateState { it.copy(dialogState = null, showEditGroupDialog = false) }
                sendEvent(ShowToast("Group updated successfully"))

                    // IMPORTANT , Send Updated Event to Previous Screens.
                sendEvent(GroupUpdated)
                //  Refresh group clients after update
                processGroupClients(groupId)

            }.onFailure { throwable ->
                updateState { it.copy(dialogState = null) }
                val message = when {
                    throwable.message?.contains("400") == true -> "Invalid data. Check group name."
                    throwable.message?.contains("403") == true -> "Permission denied."
                    throwable.message?.contains("404") == true -> "Group not found."
                    else -> "Failed to update group: ${throwable.message}"
                }
                sendEvent(ShowToast(message))
            }
        }
    }
}

data class ClientListState(
    val clients: List<ClientEntity>,
    val groupClients: List<ClientEntity>,
    val unfilteredClients: List<ClientEntity>,
    val clientsFlow: Flow<PagingData<ClientEntity>>?,
    val unfilteredClientsFlow: Flow<PagingData<ClientEntity>>? = null,
    val isOnline: Boolean,
    val isEmpty: Boolean = false,
    val isSearchActive: Boolean = false,
    val dialogState: DialogState? = null,
    val searchQuery: String = "",
    val clientImages: Map<Int, ByteArray?> = emptyMap(),
    val sort: SortTypes? = null,
    val selectedStatus: List<String> = emptyList(),
    val isFilterVisible: Boolean = false,
    val officeNames: List<String?> = emptyList(),
    val selectedOffices: List<String> = emptyList(),
    val isSearchLoading: Boolean,
    val searchResults: List<ClientEntity> = emptyList<ClientEntity>(),
    val selectedClient: ClientEntity? = null,
    val groupClientSearchQuery: String = "",
    val groupOfficeId: Int? = null,
    val groupName: TextFieldValue = TextFieldValue("") ,
    val groupStaff: String = "",
    val submittedOn: String = "",
    val activatedOn: String = "",
    val externalId: String = "",
    val showEditGroupDialog: Boolean = false,
    val isGroupLoading: Boolean = false,
    val selectedGroup: GroupEntity? = null,
    //val groupStaffId: Long? = null,
    val groupStaffId:TextFieldValue = TextFieldValue(""),
    val groupStaffIdInput: String = "",
    val groupStaffName: String = "",
    val isGroupDataLoaded: Boolean = false,
    ) {
    sealed interface DialogState {
        data class Error(val message: String) : DialogState
        //data object Loading : DialogState
    }
}

enum class SortTypes(val value: String) {
    NAME("Name"),
    ACCOUNT_NUMBER("Account Number"),
    EXTERNAL_ID("External ID"),
}

enum class FilterType(val value: String) {
    STATUS("Status"),
    OFFICE("Office"),
}

/**
 * UI events for the Client List screen.
 */
sealed interface ClientListEvent {
    data class OnClientClick(val clientId: Int) : ClientListEvent
    data object NavigateToCreateClient : ClientListEvent
    data class OnNavigateToGroupEdit(val groupId: Int) : ClientListEvent // ✅ NEW
    data class ShowToast(val message: String) : ClientListEvent
    object GroupUpdated: ClientListEvent
}

/**
 * Actions dispatched to the Client List ViewModel.
 */
sealed interface ClientListAction {
    data object ForceReloadGroupClients : ClientListAction

    data object RefreshClients : ClientListAction
    data object OnDismissDialog : ClientListAction
    data class OnClientClick(val clientId: Int) : ClientListAction
    data class FetchImage(val clientId: Int) : ClientListAction
    data object ActivateSearch : ClientListAction
    data object DismissSearch : ClientListAction
    data object NavigateToCreateClient : ClientListAction
    data class OnQueryChange(val query: String) : ClientListAction
    data object ToggleFilterVisibility : ClientListAction
    data class HandleFilterClick(val filter: String, val filterType: FilterType) : ClientListAction
    data class HandleSortClick(val sort: SortTypes) : ClientListAction
    data class OnUpdateOffice(val offices: List<String?>) : ClientListAction
    data object ClearFilters : ClientListAction
    data class LoadGroupClients(val groupId: Int) : ClientListAction
    data object LoadClients : ClientListAction
    data class NavigateToGroupEdit(val groupId: Int) : ClientListAction
    data class OnSearchQueryChange(val query: String) : ClientListAction

    data class AddClientToGroup(val client: ClientEntity) : ClientListAction

    data class SubmitAddClient(val client: ClientEntity) : ClientListAction

    data object OpenEditGroupDialog : ClientListAction
    data object CloseEditGroupDialog : ClientListAction

        // Field Update actions for the "Group Edit dialog".
    data class OnGroupNameChange(val name: TextFieldValue) : ClientListAction
    data class OnGroupStaffIdChange(val staff: TextFieldValue) : ClientListAction
    data class OnExternalIdChange(val externalId: String) : ClientListAction
    //data class OnStaffIdInputChange(val input: String) : ClientListAction  //  ADD "Staff ID" input Handling.

    data object SubmitGroupEdit : ClientListAction

    sealed class Internal : ClientListAction {
        data class ReceiveClientResult(val result: Flow<PagingData<ClientEntity>>) : Internal()
        data class ReceiveClientResultFromDb(val result: DataState<Page<ClientEntity>>) : Internal()
    }
    //val isInitialLoading: Boolean = false,

}
