package com.mifos.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.mifos.core.designsystem.icon.MifosIcons

@Composable
fun GroupClientsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onTransferClients: () -> Unit,
    onApplications: () -> Unit,
    onMore: () -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
    ) {

        DropdownMenuItem(
            text = { Text("Edit") },
            leadingIcon = { Icon(MifosIcons.Edit, contentDescription = null) },
            onClick = {
                onDismiss()
                onEdit()
            }
        )

        DropdownMenuItem(
            text = { Text("Transfer Clients") },
            leadingIcon = { Icon(MifosIcons.Group, contentDescription = null) },
            onClick = {
                onDismiss()
                onTransferClients()
            }
        )

        Divider(color = Color(0xBB666666), thickness = 1.dp)

        DropdownMenuItem(
            text = { Text("Applications") },
            leadingIcon = { Icon(MifosIcons.Business, contentDescription = null) },
            trailingIcon = { Icon(MifosIcons.ChevronRight, null) },
            onClick = {
                onDismiss()
                onApplications()
            }
        )

        DropdownMenuItem(
            text = { Text("More") },
            leadingIcon = { Icon(MifosIcons.MoreVert, contentDescription = null) },
            trailingIcon = { Icon(MifosIcons.ChevronRight, null) },
            onClick = {
                onDismiss()
                onMore()
            }
        )
    }
}