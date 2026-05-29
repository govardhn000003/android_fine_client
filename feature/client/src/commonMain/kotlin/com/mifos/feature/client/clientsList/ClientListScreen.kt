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
import androidclient.feature.client.generated.resources.account_number_prefix
import androidclient.feature.client.generated.resources.string_not_available
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import com.mifos.core.designsystem.component.BasicDialogState
import com.mifos.core.designsystem.component.MifosBasicDialog
import com.mifos.core.designsystem.component.MifosMenuDropDownItem2
import com.mifos.core.designsystem.component.MifosOutlinedTextField
import com.mifos.core.designsystem.component.MifosScaffold
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.designsystem.theme.AppColors
import com.mifos.core.designsystem.theme.DesignToken
import com.mifos.core.designsystem.theme.MifosTypography
import com.mifos.core.ui.components.MifosEmptyCard
import com.mifos.core.ui.components.MifosIcon
import com.mifos.core.ui.components.MifosProgressIndicator
import com.mifos.core.ui.components.MifosRowCard
import com.mifos.core.ui.util.EventsEffect
import com.mifos.core.ui.util.TextUtil
import com.mifos.feature.client.clientsList.ClientListAction.AddClientToGroup
import com.mifos.feature.client.clientsList.ClientListAction.SubmitAddClient
import com.mifos.feature.groups.editGroup.ClientDetailRow
import com.mifos.room.entities.client.ClientEntity
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavController
import com.mifos.core.designsystem.component.MifosOutlinedTextField2
import com.mifos.core.designsystem.component.MifosSweetError
import com.mifos.core.designsystem.component.MifosTextFieldConfig
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import co.touchlab.kermit.Logger

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ClientListScreen(
    onBackPressed: () -> Unit,       // ADD this,
    navController: NavController,
    groupId: Int?,
    createNewClient: () -> Unit,
    onClientClick: (Int) -> Unit,
    onNavigateToGroupEdit: (Int) -> Unit,
    addLoanAccount: (Int) -> Unit, //Group Loan Account
    addSavingsAccount: (groupId: Int, clientId: Int, isGroupAccount: Boolean) -> Unit,
    onTransferClients: (Int) -> Unit,
    modifier: Modifier = Modifier,
    //onGroupUpdated: () -> Unit,
    viewModel: ClientListViewModel = koinViewModel(),
) {

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbarHostState by remember { mutableStateOf(SnackbarHostState()) }

    //val lifecycleOwner = LocalLifecycleOwner.current
    //  IMPORTANT: Load based on groupId
    val currentBackStackEntry =
        navController.currentBackStackEntry

// ✅ Collect as State — reacts to value changes not flow reference changes
    val clientsUpdated by navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow("CLIENTS_UPDATED", false)
        ?.collectAsStateWithLifecycle()
        ?: remember { mutableStateOf(false) }

    Logger.d("@@@", Throwable("CLSCC: $clientsUpdated"))
    // ✅ React to clientsUpdated flag change
    LaunchedEffect(clientsUpdated) {
        if (clientsUpdated && groupId != null) {
            // ✅ Reset loaded flag so ForceReload works

            viewModel.trySendAction(ClientListAction.ForceReloadGroupClients)
            //  Clear the flag after consuming it
            currentBackStackEntry
                ?.savedStateHandle
                ?.set("CLIENTS_UPDATED", false)
        }
    }
    //  Initial load — unchanged, (It never run when visit the screen again by "on Back Pressed.", It will run When "groupID" Changes. )

    LaunchedEffect(groupId) {

        if (groupId != null) {
            viewModel.trySendAction(ClientListAction.LoadGroupClients(groupId))
        } else {
            viewModel.trySendAction(ClientListAction.LoadClients)
        }
    }
    EventsEffect(viewModel.eventFlow) { event ->
        when (event) {

            is ClientListEvent.OnClientClick -> {
                onClientClick(event.clientId)
            }

            ClientListEvent.NavigateToCreateClient -> {
                createNewClient()

            }

            is ClientListEvent.OnNavigateToGroupEdit -> {
                onNavigateToGroupEdit(event.groupId)
            }

            is ClientListEvent.ShowToast -> {
                scope.launch {
                    snackbarHostState.showSnackbar(event.message)
                }
            }

            is ClientListEvent.GroupUpdated -> {
                    //onGroupUpdated() // Passing "Call Back", leads to Clean Architecture.
            }
        }
    }

    if (state.isFilterVisible) {

        FilterBottomSheet(
            onDismissRequest = { viewModel.trySendAction(ClientListAction.ToggleFilterVisibility) },
            sheetState = sheetState,
            handleFilterClick = { value, filterType ->
                viewModel.trySendAction(ClientListAction.HandleFilterClick(value, filterType))
            },
            selectedStatuses = state.selectedStatus,
            selectedSort = state.sort,
            handleSortClick = { viewModel.trySendAction(ClientListAction.HandleSortClick(it)) },
            officeNames = state.officeNames,
            selectedOffices = state.selectedOffices,
            clearFilters = { viewModel.trySendAction(ClientListAction.ClearFilters) },
        )
    }

    MifosScaffold(
        snackbarHostState = snackbarHostState,
    ) { paddingValues ->

        Box(
            //  Use Box as root
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {

            //  Main UI
            Column(
                modifier = Modifier.fillMaxSize(),
            ) {

                ClientListContentScreen(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    onAction = { viewModel.trySendAction(it) },
                    toggleFilterVisibility = {
                        viewModel.trySendAction(ClientListAction.ToggleFilterVisibility)
                    },
                    onUpdateOffices = {
                        viewModel.trySendAction(ClientListAction.OnUpdateOffice(it))
                    },
                    transferGroupClients = onTransferClients,
                    groupId = groupId,
                    viewModel = viewModel,
                    addLoanAccount = addLoanAccount, //Group Loan Ac
                    addSavingsAccount = {gId, clientId, isGroupAccount ->
                        addSavingsAccount(gId?.toInt() ?: 0, clientId, isGroupAccount)}, // Adding Savings AC.
                )
            }

            //  Dialog OVERLAY (correct place)
            ClientListDialogs(
                dialogState = state.dialogState,
                onDismissRequest = {
                    viewModel.trySendAction(ClientListAction.OnDismissDialog)
                },
            )

            // ADD HERE (NEW)
            EditGroupDialog(
                state = state,
                onAction = { viewModel.trySendAction(it) },
                onDismiss = {
                    viewModel.trySendAction(ClientListAction.CloseEditGroupDialog) // Closing the Dialog.
                },
            )
        }
    }

    /*
        ClientListContentScreen(
            modifier = modifier,
            state = state,
            onAction = remember(viewModel) { { viewModel.trySendAction(it) } },
            toggleFilterVisibility = { viewModel.trySendAction(ClientListAction.ToggleFilterVisibility) },
            onUpdateOffices = { viewModel.trySendAction(ClientListAction.OnUpdateOffice(it)) },
            groupId = groupId,
            viewModel = viewModel
            )

                ClientListDialogs(
            dialogState = state.dialogState,
            onDismissRequest = remember(viewModel) {
                { viewModel.trySendAction(ClientListAction.OnDismissDialog) }
            },
        )

    */

}

@Composable
private fun ClientActions(
    state: ClientListState,
    onAction: (ClientListAction) -> Unit,
    modifier: Modifier = Modifier,
    toggleFilterVisibility: () -> Unit,
    groupId: Int?,
    onMenuClick: (MenuItems) -> Unit,
    viewModel: ClientListViewModel,
) {
    val interactionSource = remember { MutableInteractionSource() }
    var showMenu by remember { mutableStateOf(false) }
    var showAddClientDialog by remember { mutableStateOf(false) }
    //var showEditGroupDialog by remember {mutableStateOf(false)}

    var showApplicationsMenu by remember { mutableStateOf(false) }
    var applicationsItemOffset by remember { mutableStateOf(Offset.Zero) }
    var applicationsItemSize by remember { mutableStateOf(IntSize.Zero) }


    Row(
        modifier = modifier.fillMaxWidth().padding(DesignToken.padding.large),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).wrapContentHeight(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (!state.isSearchActive) {

                Row(
                    modifier = Modifier.clickable(interactionSource, indication = null) {
                        if (groupId != null) { // Group Clients Showing Case.
                            // Show An Add Group Member Alert.
                            showAddClientDialog = true

                            //onAction(ClientListAction.NavigateToGroupEdit(groupId)) //  FIX: Navigate to "ManageGroupMembersScreen"
                        } else {  // All Clients Showing Case
                            onAction(ClientListAction.NavigateToCreateClient)
                        }
                    },
                    horizontalArrangement = Arrangement.spacedBy(DesignToken.padding.small),
                ) {
                    Text(
                        text = if (groupId != null) "Add Members" else "Clients",
                        style = MifosTypography.titleMediumEmphasized,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 13.5.sp,
                    )
                    Icon(
                        imageVector = if (groupId != null) MifosIcons.Edit else MifosIcons.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(DesignToken.sizes.iconMiny),
                    )

                }
                /*
                                Icon(
                                    imageVector = MifosIcons.Search,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(DesignToken.sizes.iconAverage)
                                        .clickable{
                                            onAction(ClientListAction.ActivateSearch)
                                        },
                                )
                */
            }
            /*
                        else{
                            MifosSearchBar(
                                query = state.searchQuery,
                                onQueryChange = {
                                    onAction(ClientListAction.OnQueryChange(it))
                                },
                                onBackClick = {
                                    onAction(ClientListAction.DismissSearch)
                                },
                                onSearchClick = {

                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
            */
        }

        Spacer(Modifier.width(DesignToken.padding.largeIncreased))

        if (groupId != null) {  //  Group Clients → Three Dots icon

            Box { //  Anchor container
                IconButton(
                    modifier = Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                    ) { },
                    onClick = { showMenu = true },
                ) {
                    Icon(
                        imageVector = MifosIcons.MoreVert,
                        contentDescription = "Menu",
                        modifier = Modifier.size(DesignToken.sizes.iconAverage),
                    )
                }
                //  Dropdown attached to icon
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                ) {

                    MifosMenuDropDownItem2(
                        option = "Edit",
                        onClick = {
                            showMenu = false
                            onAction(ClientListAction.OpenEditGroupDialog)
                        },   //  USE THIS
                        leadingIcon = MifosIcons.Edit,
                    )

                    MifosMenuDropDownItem2(
                        option = "Transfer Clients",
                        onClick = {
                            onMenuClick(MenuItems.TRANSFER_CLIENTS)
                            showMenu = false },
                        leadingIcon = MifosIcons.Group,
                    )
                        //  APPLICATIONS ITEM (with submenu trigger)
                    DropdownMenuItem(
                        modifier = Modifier.onGloballyPositioned { coordinates ->
                            applicationsItemOffset = coordinates.positionInParent()
                            applicationsItemSize = coordinates.size
                        },
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row {
                                    Icon(MifosIcons.AccountBalance, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Applications")
                                }

                                Icon(
                                    imageVector = MifosIcons.ArrowForward,
                                    contentDescription = null,
                                )
                            }
                        },
                        onClick = {
                            showApplicationsMenu = true
                        },
                    )

                    /*
                    MifosMenuDropDownItem2(
                        option = "Applications",
                        onClick = { showMenu = false },
                        leadingIcon = MifosIcons.AccountBalance, //  choose suitable
                        showArrow = true                         //  arrow added
                    )
*/

                    MifosMenuDropDownItem2(
                        option = "More",
                        onClick = { showMenu = false },
                        //leadingIcon = MifosIcons.MoreHoriz,
                        showArrow = true,                         //  arrow added
                    )
                }

                // Sub Menu (for "Applications" option.)

                DropdownMenu(
                    expanded = showApplicationsMenu,
                    onDismissRequest = { showApplicationsMenu = false },
                    offset = with(LocalDensity.current) {
                        DpOffset(
                            x = applicationsItemSize.width.toDp() - 25.toDp(),  //  right side
                            y = applicationsItemOffset.y.toDp() + 88.toDp(),    //  aligned vertically
                        )
                    },
                    //offset = DpOffset(x = 160.dp, y = (-120).dp) //  adjust positioning
                ) {

/*
                    DropdownMenuItem(
                        text = { Text("Bulk JLG Loan Application") },
                        onClick = {
                            onMenuClick(com.mifos.feature.groups.groupDetails.MenuItems.BULK)
                            showApplicationsMenu = false
                            showMenu = false
                        },
                    )
*/

                    DropdownMenuItem(
                        text = { Text("Group Saving Application") },
                        onClick = {
                            onMenuClick(MenuItems.ADD_SAVINGS_ACCOUNT)
                            //addSavingsAccount(groupId, 0, true)
                            showApplicationsMenu = false
                            showMenu = false
                        },
                    )

                    DropdownMenuItem(
                        text = { Text("Group Loan Application") },
                        onClick = {
                            showApplicationsMenu = false
                            showMenu = false
                            onMenuClick(MenuItems.ADD_LOAN_ACCOUNT)
                            //addLoanAccount(groupId)
                        },
                    )

                    DropdownMenuItem(
                        text = { Text("GLIM Application") },
                        onClick = {
                            showApplicationsMenu = false
                            showMenu = false
                            onMenuClick(MenuItems.GLIM_ACCOUNT)

                        },
                    )

                    DropdownMenuItem(
                        text = { Text("GSIM Application") },
                        onClick = {
                            showApplicationsMenu = false
                            showMenu = false
                            onMenuClick(MenuItems.GSIM_ACCOUNT)

                        },
                    )
                }
            }
        } else {
            //  All Clients → Filter icon
            Icon(
                imageVector = MifosIcons.Filter,
                contentDescription = "Filter",
                modifier = Modifier
                    .size(DesignToken.sizes.iconAverage)
                    .clickable(interactionSource, indication = null) {
                        toggleFilterVisibility()
                    },
            )
        }

    }

    if (showAddClientDialog) {

        val keyboardController = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current

        AlertDialog(
            onDismissRequest = { showAddClientDialog = false },

            title = {
                Text(
                    "Add Clients",
                    style = MaterialTheme.typography.titleLarge,
                )
            },

            confirmButton = {
                TextButton(
                    enabled = state.selectedClient != null,
                    onClick = {
                        state.selectedClient?.let {
                            onAction(SubmitAddClient(it))
                            showAddClientDialog = false
                        }
                    },
                ) {
                    Text("Add")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = { showAddClientDialog = false },
                ) {
                    Text("Cancel")
                }
            },

            text = {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight(),
                ) {

                    // SEARCH FIELD
                    Box {

                        MifosOutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = {
                                onAction(ClientListAction.OnSearchQueryChange(it))
                            },
                            label = "Search by Name / ID / Phone",
                            //  KEY PART
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Done, // or Next (explained below)
                            ),

                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboardController?.hide()   //  hide keyboard
                                    focusManager.clearFocus()    //  remove cursor focus
                                },
                                onNext = {
                                    keyboardController?.hide()   //  for Next button case
                                    focusManager.clearFocus()
                                },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        //  DROPDOWN RESULTS
                        if (state.searchResults.isNotEmpty()) {

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 56.dp),
                                elevation = CardDefaults.cardElevation(6.dp),
                            ) {

                                LazyColumn(
                                    modifier = Modifier.heightIn(max = 250.dp),
                                ) {

                                    items(state.searchResults) { client ->

                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    onAction(
                                                        AddClientToGroup(
                                                            client,
                                                        ),
                                                    )  // ← UI only
                                                    /*onAction(
                                                        SubmitAddClient(client) // It calls Api, It is not required.
                                                    )*/
                                                }
                                                .padding(12.dp),
                                        ) {

                                            Text(
                                                text = client.displayName ?: "-",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                            )

                                            client.accountNo?.let {
                                                Text(
                                                    text = "Acc: $it",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }

                                        Divider(
                                            thickness = 0.5.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Text(
                        "Client Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    Spacer(Modifier.height(12.dp))

                    ClientDetailRow(
                        label = "Name",
                        value = state.selectedClient?.displayName,
                    )

                    ClientDetailRow(
                        label = "Id",
                        value = state.selectedClient?.id?.toString(),
                    )

                    ClientDetailRow(
                        label = "Office",
                        value = state.selectedClient?.officeName,
                    )
                }
            },
        )

    }

}

@Composable
private fun ClientListContentScreen(
    state: ClientListState,
    modifier: Modifier = Modifier,
    onAction: (ClientListAction) -> Unit,
    toggleFilterVisibility: () -> Unit,
    onUpdateOffices: (List<String?>) -> Unit,
    transferGroupClients: (Int) -> Unit,
    groupId: Int?,
    addLoanAccount: (Int) -> Unit,
    addSavingsAccount: (groupId: Int?, clientId: Int, isGroupAccount: Boolean) -> Unit,
    viewModel: ClientListViewModel,
) {
    Column(modifier = Modifier.fillMaxSize()) {

        //  Always show header in group mode
        val shouldShowActions = groupId != null || !state.isEmpty
        if (shouldShowActions) {
            ClientActions(
                state = state,
                onAction = onAction,
                toggleFilterVisibility = toggleFilterVisibility,
                groupId = groupId,
                viewModel = viewModel,
                onMenuClick = { menu ->

                    when (menu) {
                        MenuItems.ADD_LOAN_ACCOUNT -> groupId?.let { addLoanAccount(it) }
                        MenuItems.ADD_SAVINGS_ACCOUNT -> groupId?.let { addSavingsAccount(it, 0, true) }
                        MenuItems.GLIM_ACCOUNT -> { }
                        MenuItems.GSIM_ACCOUNT -> groupId?.let { addSavingsAccount(it, 0, true) }
                        MenuItems.TRANSFER_CLIENTS -> { groupId?.let {transferGroupClients(it)} }

                    }
                },
            )
        }

        when {
            //  LOADING checked FIRST — before checking clients list
            state.isGroupLoading -> {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    MifosProgressIndicator()
                }
            }

            //  Error state with retry
            state.dialogState is ClientListState.DialogState.Error && groupId != null -> {
                MifosSweetError(
                    message = state.dialogState.message,
                ) {
                    //  Trigger ForceReload on retry click
                    onAction(ClientListAction.ForceReloadGroupClients)
                }
            }

            //  Group/local clients list
            state.groupClients.isNotEmpty() -> {
                ClientListContent(
                    clientsList = state.groupClients,
                    onClientClick = { clientId ->
                        onAction(ClientListAction.OnClientClick(clientId))
                    },
                    modifier = modifier.padding(DesignToken.padding.large),
                    fetchImage = { onAction(ClientListAction.FetchImage(it)) },
                    images = state.clientImages,
                    viewModel = viewModel,
                )
            }

            //  Paginated all-clients flow
            state.clientsFlow != null -> {
                LazyColumnForClientListApi(
                    pagingFlow = state.clientsFlow,
                    onRefresh = { onAction(ClientListAction.RefreshClients) },
                    onClientSelect = { onAction(ClientListAction.OnClientClick(it)) },
                    modifier = Modifier,
                    fetchImage = { onAction(ClientListAction.FetchImage(it)) },
                    images = state.clientImages,
                    sort = state.sort,
                    onUpdateOffices = onUpdateOffices,
                )
            }
            state.clients.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {

                    MifosEmptyCard("No clients found")
                }
            }
            //  Empty — only when not loading
//            else -> {
//                Box(
//                    modifier = Modifier.fillMaxSize(),
//                    contentAlignment = Alignment.Center,
//                ) {
//
//                    MifosEmptyCard("No clients found")
//                }
//            }
        }
    }
}

@Composable
private fun ClientListContent(
    clientsList: List<ClientEntity>,
    onClientClick: (Int) -> Unit,
    fetchImage: (Int) -> Unit,
    images: Map<Int, ByteArray?>,
    modifier: Modifier = Modifier,
    viewModel: ClientListViewModel,
) {

    LazyColumn(
        modifier = modifier.fillMaxSize(),
    ) {
        items(items = clientsList) { client ->
            LaunchedEffect(client.id) {
                fetchImage(client.id)
            }
            ClientItem(
                client = client,
                byteArray = images[client.id],
                onClientClick = onClientClick,
                )
        }
    }
}

@Composable
fun ClientItem(client: ClientEntity, byteArray: ByteArray?, onClientClick: (Int) -> Unit) {

    MifosRowCard(
        title = client.displayName ?: "",
        byteArray = byteArray,
        leftValues = listOf(
            TextUtil(
                text = stringResource(
                    Res.string.account_number_prefix,
                    (client.accountNo ?: stringResource(Res.string.string_not_available)),
                ),
                style = MifosTypography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            ),
            TextUtil(
                text = client.officeName ?: stringResource(Res.string.string_not_available),
                style = MifosTypography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            ),
        ),
        rightValues = buildList {
            client.status?.value?.let { status ->
                add(
                    TextUtil(
                        text = status,
                        style = MifosTypography.labelSmall,
                        color = when (status) {
                            "Active" -> AppColors.customEnable
                            "Pending" -> AppColors.customYellow
                            else -> MaterialTheme.colorScheme.error
                        },
                    ),
                )
            }

            client.externalId?.takeIf { it.isNotBlank() }?.let { externalId ->
                add(
                    TextUtil(
                        text = externalId,
                        style = MifosTypography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    ),
                )
            }
        },
        modifier = Modifier
            .clickable {
                onClientClick(client.id)
            }
            .padding(DesignToken.padding.large),
    )
}

/* UI For Delete "Client From the Group".
@Composable
fun ClientItem(
    client: ClientEntity,
    byteArray: ByteArray?,
    isGroupMode: Boolean,
    onClientClick: (Int) -> Unit,
    onDeleteClick: (ClientEntity) -> Unit
) {

    MifosRowCard(
        title = client.displayName ?: "",
        byteArray = byteArray,

        leftValues = listOf(
            TextUtil(
                text = stringResource(
                    Res.string.account_number_prefix,
                    client.accountNo ?: stringResource(Res.string.string_not_available)
                ),
                style = MifosTypography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            ),
            TextUtil(
                text = client.officeName ?: stringResource(Res.string.string_not_available),
                style = MifosTypography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            ),
        ),

        //  Hide rightValues in group mode
        rightValues = if (!isGroupMode) {
            buildList {
                client.status?.value?.let { status ->
                    add(
                        TextUtil(
                            text = status,
                            style = MifosTypography.labelSmall,
                            color = when (status) {
                                "Active" -> AppColors.customEnable
                                "Pending" -> AppColors.customYellow
                                else -> MaterialTheme.colorScheme.error
                            },
                        )
                    )
                }

                client.externalId?.takeIf { it.isNotBlank() }?.let {
                    add(
                        TextUtil(
                            text = it,
                            style = MifosTypography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    )
                }
            }
        } else emptyList(),

        //  Add trailing delete icon in group mode
        trailing = {
            if (isGroupMode) {
                Icon(
                    imageVector = MifosIcons.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable {
                            onDeleteClick(client)
                        }
                )
            }
        },

        modifier = Modifier
            .clickable(enabled = !isGroupMode) {
                onClientClick(client.id)
            }
            .padding(DesignToken.padding.large),
    )
}
*/

@Composable
private fun ClientListDialogs(
    dialogState: ClientListState.DialogState?,
    onDismissRequest: () -> Unit,
) {
    when (dialogState) {
        /*is ClientListState.DialogState.Loading -> {

            //MifosProgressIndicator()
        }*/

        is ClientListState.DialogState.Error -> {
            MifosBasicDialog(
                visibilityState = BasicDialogState.Shown(
                    message = dialogState.message,
                ),
                onDismissRequest = onDismissRequest,
            )
        }

        null -> Unit
    }
}

@Composable
internal expect fun LazyColumnForClientListApi(
    pagingFlow: Flow<PagingData<ClientEntity>>,
    onRefresh: () -> Unit,
    onClientSelect: (Int) -> Unit,
    fetchImage: (Int) -> Unit,
    images: Map<Int, ByteArray?>,
    modifier: Modifier = Modifier,
    sort: SortTypes?,
    onUpdateOffices: (List<String?>) -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState,
    handleFilterClick: (String, FilterType) -> Unit,
    selectedStatuses: List<String>,
    selectedSort: SortTypes?,
    handleSortClick: (SortTypes) -> Unit,
    officeNames: List<String?>,
    selectedOffices: List<String>,
    clearFilters: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        val sortTypes = listOf(SortTypes.NAME, SortTypes.ACCOUNT_NUMBER, SortTypes.EXTERNAL_ID)
        val statusTypes = listOf("Active", "Pending", "Closed")

        Column(
            modifier = Modifier.padding(15.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
                    .padding(10.dp),
            ) {
                Text(
                    text = "Filters",
                    style = MifosTypography.titleLargeEmphasized,
                    color = MaterialTheme.colorScheme.primary,
                )
                Row {
                    IconButton(
                        onClick = {
                            clearFilters()
                            onDismissRequest()
                        },
                    ) {
                        Icon(
                            imageVector = MifosIcons.Redo,
                            contentDescription = "Clear",
                        )
                    }
                    IconButton(
                        onClick = onDismissRequest,
                    ) {
                        Icon(
                            imageVector = MifosIcons.Check,
                            contentDescription = "Apply",
                        )
                    }
                }
            }
            HorizontalDivider(Modifier.fillMaxWidth(), thickness = 1.5.dp)
            Column(
                modifier = Modifier.padding(10.dp),
            ) {
                var isExpanded by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable(
                            onClick = {
                                isExpanded = !isExpanded
                            },
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Sort by",
                        style = MifosTypography.titleMediumEmphasized,
                    )
                    if (isExpanded) {
                        Icon(
                            imageVector = MifosIcons.ArrowDropUp,
                            contentDescription = "",
                        )
                    } else {
                        Icon(
                            imageVector = MifosIcons.ArrowDropDown,
                            contentDescription = "",
                        )
                    }
                }
                AnimatedVisibility(
                    visible = isExpanded,
                ) {
                    Column {
                        sortTypes.forEach { sort ->
                            val isSelected = (sort == selectedSort)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Spacer(modifier = Modifier.width(10.dp))
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        handleSortClick(sort)
                                    },
                                )
                                Text(text = sort.value)
                            }
                        }
                    }
                }
            }
            HorizontalDivider(Modifier.fillMaxWidth(), thickness = 1.5.dp)
            Column(
                modifier = Modifier.padding(10.dp),
            ) {
                var isExpanded by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable(
                            onClick = {
                                isExpanded = !isExpanded
                            },
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Account Status",
                        style = MifosTypography.titleMediumEmphasized,
                    )
                    if (isExpanded) {
                        Icon(
                            imageVector = MifosIcons.ArrowDropUp,
                            contentDescription = "",
                        )
                    } else {
                        Icon(
                            imageVector = MifosIcons.ArrowDropDown,
                            contentDescription = "",
                        )
                    }
                }
                AnimatedVisibility(
                    visible = isExpanded,
                ) {
                    Column {
                        statusTypes.forEach { status ->
                            val isChecked = selectedStatuses.contains(status)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Spacer(modifier = Modifier.width(10.dp))
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = {
                                        handleFilterClick(
                                            status,
                                            FilterType.STATUS,
                                        )
                                    },
                                )
                                Text(text = status)
                            }
                        }
                    }
                }
            }
            HorizontalDivider(Modifier.fillMaxWidth(), thickness = 1.5.dp)

            Column(
                modifier = Modifier.padding(10.dp),
            ) {
                var isExpanded by remember { mutableStateOf(false) }
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clickable(
                            onClick = {
                                isExpanded = !isExpanded
                            },
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        "Office Name",
                        style = MifosTypography.titleMediumEmphasized,
                    )
                    if (isExpanded) {
                        Icon(
                            imageVector = MifosIcons.ArrowDropUp,
                            contentDescription = "",
                        )
                    } else {
                        Icon(
                            imageVector = MifosIcons.ArrowDropDown,
                            contentDescription = "",
                        )
                    }
                }

                AnimatedVisibility(
                    visible = isExpanded,
                ) {
                    Column {
                        officeNames.forEach { name ->
                            val isChecked = selectedOffices.contains(name)
                            if (name != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = {
                                            handleFilterClick(
                                                name,
                                                FilterType.OFFICE,
                                            )
                                        },
                                    )
                                    Text(text = name)
                                }
                            }
                        }
                    }
                }
            }
            HorizontalDivider(Modifier.fillMaxWidth(), thickness = 1.5.dp)
        }
    }
}

/*
    EventsEffect(viewModel.eventFlow) { event ->
        when (event) {
            is ClientListEvent.OnClientClick -> onClientClick(event.clientId)
            ClientListEvent.NavigateToCreateClient -> createNewClient()
            //ClientListEvent.NavigateToAddEkyc -> addEKyc()
            is ClientListEvent.OnNavigateToGroupEdit -> onNavigateToGroupEdit(event.groupId)
        }
    }
*/

@Composable
fun EditGroupDialog(
    state: ClientListState,
    onAction: (ClientListAction) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!state.showEditGroupDialog) return
    val staffFocusRequester = remember { FocusRequester() }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = {
            Text(
                text = "Edit Group",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {

                //  NAME
                MifosOutlinedTextField2(
                    value = state.groupName,
                    onValueChange = {
                        onAction(ClientListAction.OnGroupNameChange(it))
                    },
                    label = "Group Name",
                    modifier = Modifier.fillMaxWidth(),
                    config = MifosTextFieldConfig(
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next,   //  NEXT button
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = {
                                staffFocusRequester.requestFocus()   //  move focus
                            },
                        ),
                    ),
                )

                Spacer(Modifier.height(12.dp))

                //  STAFF
                MifosOutlinedTextField(
                    value = state.groupStaff,
                    onValueChange = {
                        //onAction(ClientListAction.OnGroupStaffIdChange(it))
                    },
                    label = "Staff",
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                )

                Spacer(Modifier.height(12.dp))

                //  SUBMITTED ON

                Spacer(Modifier.height(12.dp))

                //  ACTIVATION DATE
                MifosOutlinedTextField(
                    value = state.activatedOn,
                    onValueChange = {},
                    label = "Activation Date",
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                )

                Spacer(Modifier.height(12.dp))

                // EXTERNAL ID
                /*
                                MifosOutlinedTextField(
                                    value = state.externalId,
                                    onValueChange = {
                                        onAction(ClientListAction.OnExternalIdChange(it))
                                    },
                                    label = "Staff Id",
                                    modifier = Modifier.fillMaxWidth()
                                )
                */

                val focusManager = LocalFocusManager.current

                MifosOutlinedTextField2(
                    value = state.groupStaffId,
                    onValueChange = { input ->

                        //  validate using input.text
                        if (input.text.isEmpty() || input.text.all { it.isDigit() }) {
                            onAction(ClientListAction.OnGroupStaffIdChange(input))  // ✅ correct action
                        }
                    },
                    label = "Staff Id",
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(staffFocusRequester),
                    config = MifosTextFieldConfig(
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,   //  DONE button
                        ),

                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()   //  hide keyboard
                                onAction(ClientListAction.SubmitGroupEdit)  //  submit
                            },
                        ),
                    ),
                )
                Spacer(Modifier.height(20.dp))

                //  ACTION BUTTONS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(12.dp))

                    Button(
                        onClick = {
                            onAction(ClientListAction.SubmitGroupEdit)
                        },
                    ) {
                        Text("Update")
                    }
                }
            }
        },
    )
}

@Composable
fun ClientDetailRow(label: String, value: String?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {

        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = value ?: "-",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Divider(
            modifier = Modifier.padding(top = 6.dp),
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

enum class MenuItems {
                     TRANSFER_CLIENTS,
    ADD_LOAN_ACCOUNT,
    ADD_SAVINGS_ACCOUNT,
    GLIM_ACCOUNT,
    GSIM_ACCOUNT
}
