package com.mifos.feature.groups.transferGroupClients

import androidx.compose.runtime.Composable
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.mifos.core.common.utils.DateHelper
import com.mifos.core.designsystem.component.MifosScaffold
import com.mifos.room.entities.client.ClientEntity
import com.mifos.room.entities.group.GroupEntity
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.flow.StateFlow
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mifos.core.designsystem.component.MifosOutlinedTextField
import com.mifos.core.designsystem.component.MifosTextFieldDropdown
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.model.objects.groups.GetAllGroupsIdFilterResponse
import com.mifos.core.model.objects.groups.TransferClientItem
import com.mifos.core.model.objects.groups.TransferGroupClientsPayload
import com.mifos.core.ui.components.MifosProgressIndicator


@OptIn(ExperimentalTime::class)
@Composable
fun TransferGroupClientsScreen(
    groupId: Int,
    onBackPressed: () -> Unit,
    onTransferSuccess: () -> Unit,
    viewModel: TransferGroupClientsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val clients by viewModel.groupClients.collectAsStateWithLifecycle()
    val groups by viewModel.allGroups.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.loadGroupClients(groupId)
        viewModel.loadAllGroupsFilterByIdName()
    }

    LaunchedEffect(state) {
        when (state) {
            is TransferClientUiState.Success -> {
                snackbarHostState.showSnackbar("Client transferred successfully")
                onTransferSuccess()
            }
            is TransferClientUiState.Error -> {
                snackbarHostState.showSnackbar((state as TransferClientUiState.Error).message)
            }
            else -> Unit
        }
    }

    MifosScaffold(
        title = "Transfer Clients",
        onBackPressed = onBackPressed,
        snackbarHostState = snackbarHostState,
    ) { paddingValues ->

        TransferClientContent(
            modifier = Modifier.padding(paddingValues),
            clients = clients,
            groups = groups,
            isLoading = state is TransferClientUiState.Loading,
            onTransfer = { clientId, destinationGroupId, inheritOfficer, note ->
                viewModel.transferClient(
                    sourceGroupId = groupId,
                    payload = TransferGroupClientsPayload(
                        destinationGroupId = destinationGroupId,
                        clients = clientId.map {
                            TransferClientItem(id = it)
                        },
                        inheritDestinationGroupLoanOfficer = true,
                        transferActiveLoans = true,
                    ),
                )
            },
            onCancel = onBackPressed,
        )
    }
}

@Composable
private fun TransferClientContent(
    modifier: Modifier = Modifier,
    clients: List<ClientEntity>,
    groups: List<GetAllGroupsIdFilterResponse>,
    isLoading: Boolean,
    onTransfer: (
        clientIds: List<Int>,
        destinationGroupId: Int,
        inheritOfficer: Boolean,
        note: String?,
    ) -> Unit,
    onCancel: () -> Unit,
) {
    //var selectedClient by remember { mutableStateOf<ClientEntity?>(null) }
    val selectedClientIds = remember {
        mutableStateListOf<Int>()
    }
    var selectedClientText by remember { mutableStateOf("") }
    var selectedGroupId by remember { mutableStateOf<Int?>(null) }
    var selectedGroupText by remember { mutableStateOf("") }
    var inheritOfficer by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // ── Select Client ──
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Select Client for Transfer *",
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 13.sp
                )
                Icon(modifier = Modifier.padding(end = 4.dp),
                    imageVector = MifosIcons.ArrowDropDown,
                    contentDescription = "Expand Clients",
                )
            }
            /*Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
            )*/
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp),

                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(clients) { client ->

                    val checked =
                        selectedClientIds.contains(client.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                if (checked) {

                                    selectedClientIds.remove(client.id)

                                } else {

                                    client.id?.let {
                                        selectedClientIds.add(it)
                                    }
                                }
                            }
                            .padding(vertical = 4.dp),

                        verticalAlignment = Alignment.CenterVertically,
                    ) {

                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->

                                if (isChecked) {

                                    client.id?.let {
                                        selectedClientIds.add(it)
                                    }

                                } else {

                                    selectedClientIds.remove(client.id)
                                }
                            },
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = client.displayName
                                ?: client.accountNo
                                ?: "-",
                        )
                    }
                }
            }
            // ── Inherit Loan Officer Checkbox ──
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Checkbox(
                    checked = inheritOfficer,
                    onCheckedChange = { inheritOfficer = it },
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Inherit Group Loan Officer?",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            // ── Destination Group ──
            MifosTextFieldDropdown(
                value = selectedGroupText,
                onValueChanged = { selectedGroupText = it },
                onOptionSelected = { index, value ->
                    selectedGroupText = value
                    selectedGroupId = groups[index].id
                },
                label = "Destination Group *",
                options = groups.map { it.name ?: "-" },
                readOnly = true,
            )

            // ── Note (optional) ──
            MifosOutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = "Note (optional)",
                error = null,
                keyboardType = KeyboardType.Text,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── Action Buttons ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        if (selectedClientIds.isEmpty()) {
                            return@Button
                        }
                        val destinationGroupId =
                            selectedGroupId ?: return@Button

                        onTransfer(
                            selectedClientIds,
                            destinationGroupId,
                            inheritOfficer,
                            note.ifEmpty { null },
                        )
                    },

                    enabled = selectedClientIds.isNotEmpty()
                            && selectedGroupId != null,

                    modifier = Modifier.weight(1f),
                ) {
                    Text("Submit")
                }
/*                Button(
                    onClick = {
                        if (selectedClientIds.isEmpty()) {
                            return@Button
                        }
                        //val clientId = selectedClient?.id ?: return@Button
                        val groupId = selectedGroup?.id ?: return@Button

                        onTransfer(
                            clientId,
                            groupId,
                            inheritOfficer,
                            note.ifEmpty { null },
                        )
                    },
                    enabled = selectedClient != null && selectedGroup != null,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Submit")
                }*/
            }
        }

        // ── Loading Overlay ──
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center,
            ) {
                MifosProgressIndicator()
            }
        }
    }
}
