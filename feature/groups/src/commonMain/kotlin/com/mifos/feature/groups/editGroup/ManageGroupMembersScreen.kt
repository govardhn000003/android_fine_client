package com.mifos.feature.groups.editGroup

import androidclient.feature.groups.generated.resources.Res
import androidclient.feature.groups.generated.resources.manage_members
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.mifos.core.designsystem.component.MifosOutlinedTextField
import com.mifos.core.designsystem.icon.MifosIcons
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.mifos.core.designsystem.component.MifosMenuDropDownItem
import com.mifos.core.designsystem.component.MifosScaffold
import com.mifos.core.designsystem.theme.DesignToken
import com.mifos.core.ui.components.MifosAlertDialog
import com.mifos.room.entities.client.ClientEntity
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.lazy.items

@Composable
fun ManageGroupMembersScreen(
    groupId: Int,
    navController: NavController,
    viewModel: GroupEditViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val interactionSource = remember { MutableInteractionSource() }

    //var showMenu by remember { mutableStateOf(false) }
    var showAddClientDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(groupId) {
        viewModel.loadInitialData(groupId)
    }

    MifosScaffold(
        title = stringResource(Res.string.manage_members), //  Title
        onBackPressed = {
            navController.popBackStack() // Back
        },
        actions = {
            //  Three dots menu
            Box(modifier = Modifier.clickable(
                interactionSource = interactionSource,
                indication = null) { }
            ) { //  Anchor container
                IconButton(
                    onClick = { showAddClientDialog = true }
                ) {
                    Icon(
                        imageVector = MifosIcons.Add,
                        contentDescription = "Menu",
                        modifier = Modifier
                            .size(DesignToken.sizes.iconMedium).padding(end = 6.dp)
                    )
                }
            }

        },
        snackbarHostState = snackbarHostState
    ) { paddingValues ->

         LazyColumn(modifier = Modifier
             .fillMaxSize()
             .padding(paddingValues)
             .padding(16.dp)) {

            items(state.searchResults) { client ->

                GroupClientRow(
                    client = client,
                    onDeleteClick = { clientId ->
                        //viewModel.removeClientFromGroup(clientId)
                    }
                )

                Divider()
            }
        }

        if (showAddClientDialog) {
            val searchResults: List<ClientEntity>? = null
            AlertDialog(
                onDismissRequest = { showAddClientDialog = false },
                title = { Text("Add Clients") },
                confirmButton = {}, // optional
                text = {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {

                        //  SEARCH FIELD
                        Box {
                            MifosOutlinedTextField(
                                value = state.searchQuery,
                                onValueChange = {
                                    viewModel.onSearchQueryChanged(it)
                                },
                                label = "Search by Name / ID",
                                modifier = Modifier.fillMaxWidth()
                            )

                            //  DROPDOWN RESULTS (IMPROVED STYLE)
                            if (state.searchResults.isNotEmpty()) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 56.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    elevation = CardDefaults.cardElevation(4.dp)
                                ) {

                                    LazyColumn(
                                        modifier = Modifier.heightIn(max = 220.dp)
                                    ) {
                                        val searchResults: List<ClientEntity> = state.searchResults
                                        items(searchResults) { client ->

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        viewModel.addClientToGroup(client)
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {

                                                Text(
                                                    text = client.displayName ?: "-",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium
                                                )

                                                client.accountNo?.let {
                                                    Text(
                                                        text = "Acc: $it",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            Divider(
                                                thickness = 0.5.dp,
                                                color = MaterialTheme.colorScheme.outlineVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))
                        //  SELECTED CLIENT DETAILS (BEAUTIFIED)
                        if (state.selectedClient != null) {

                            Text(
                                "Client Details",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(Modifier.height(12.dp))

                            ClientDetailRow("Name", state.selectedClient?.displayName?: "")
                            ClientDetailRow("Id", (state.selectedClient?.id?: 0).toString())
                            ClientDetailRow("Office", state.selectedClient?.officeName?: "")
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun GroupClientRow(
    client: ClientEntity,
    onDeleteClick: (Int) -> Unit
) {

    val indicatorColor =
        if (client.active == true) Color(0xFF4CAF50) // green
        else Color(0xFFF44336) // red

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Optional: open client profile */ }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {

        // Active status indicator
        Canvas(
            modifier = Modifier.size(12.dp)
        ) {
            drawCircle(color = indicatorColor)
        }

        Spacer(modifier = Modifier.width(16.dp))

        // 🔹 Client Info
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {

            // Name
            Text(
                text = client.displayName ?: "-",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
            )

            // Account number
            client.accountNo?.let {
                Text(
                    text = "Acc: $it",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Office
            client.officeName?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // 🔹 Delete Icon (instead of Arrow)
        IconButton(
            onClick = {
                client.id?.let { onDeleteClick(it) }
            }
        ) {
            Icon(
                imageVector = MifosIcons.Delete, //  Replace arrow
                contentDescription = "Delete Client",
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String?) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall)
        Text(value ?: "-", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ClientDetailRow(label: String, value: String?) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = value ?: "-",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.height(6.dp))

        Divider(
            thickness = 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}