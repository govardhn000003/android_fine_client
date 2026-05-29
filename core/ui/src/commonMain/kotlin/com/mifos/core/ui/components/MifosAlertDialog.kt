/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil3.compose.AsyncImage
import com.mifos.core.designsystem.theme.DesignToken
import com.mifos.core.designsystem.theme.MifosTheme
import com.mifos.core.ui.util.DevicePreview


@Composable
fun MifosAlertDialog(
    dialogTitle: String? = null,
    dialogText: String,
    dismissText: String? = "Cancel",
    confirmationText: String = "Ok",
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    AlertDialog(
        icon = {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null)
            }
        },
        title = { if (dialogTitle != null) Text(text = dialogTitle,modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,fontSize = 14.sp) },
        text = { Text(text = dialogText,modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center, fontSize = 18.sp) },
        modifier = modifier,
        onDismissRequest = onDismissRequest,
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(onClick = onConfirmation) {
                    Text(text = confirmationText,fontSize = 16.sp) // style = MaterialTheme.typography.titleSmall // smaller than default
                }
            }
        },
        dismissButton = {
            if (dismissText != null) {
                TextButton(onClick = onDismissRequest,modifier = modifier) {
                    Text(text = dismissText, modifier = Modifier.wrapContentHeight(), color = MaterialTheme.colorScheme.error)
                }
            }
        },
    )
}

/*
@Composable
fun MifosAlertDialog(
    dialogTitle: String? = null,
    dialogText: String,
    dismissText: String? = "Cancel",
    confirmationText: String = "Ok",
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {

    Dialog(onDismissRequest = onDismissRequest) {

        Surface(
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                //  TITLE
                dialogTitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(12.dp))
                }

                // ✅ CONTENT AREA (SCROLLABLE + FIXED HEIGHT)
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)   // ⭐ IMPORTANT
                        .verticalScroll(rememberScrollState())
                ) {

                    icon?.let {
                        Icon(
                            imageVector = it,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)   // fixed height
                        )

                        Spacer(Modifier.height(12.dp))
                    }

                    Text(
                        text = dialogText,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Spacer(Modifier.height(16.dp))

                //  BUTTONS (ALWAYS VISIBLE)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {

                    dismissText?.let {
                        TextButton(onClick = onDismissRequest) {
                            Text(it)
                        }
                    }

                    TextButton(onClick = onConfirmation) {
                        Text(confirmationText)
                    }
                }
            }
        }
    }
}
*/

/*
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MifosAlertDialog(
    dialogTitle: String? = null,
    dialogText: String,
    dismissText: String? = "Cancel",
    confirmationText: String = "Ok",
    onDismissRequest: () -> Unit,
    onConfirmation: () -> Unit,
    imageUrl: String? = null,   // ✅ NEW PARAM
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {

    BasicAlertDialog(
        onDismissRequest = onDismissRequest
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                // ✅ Title
                dialogTitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(12.dp))
                }

                // ✅ Content (NO AlertDialog restrictions)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)   // important
                        .verticalScroll(rememberScrollState())
                ) {

                    AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentScale = ContentScale.Fit
                    )
                    Text(dialogText)
                }

                Spacer(Modifier.height(16.dp))

                // ✅ Buttons (always visible)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {

                    dismissText?.let {
                        TextButton(onClick = onDismissRequest) {
                            Text(it)
                        }
                    }

                    TextButton(onClick = onConfirmation) {
                        Text(confirmationText)
                    }
                }
            }
        }
    }
}
*/

@DevicePreview
@Composable
private fun MifosAlertDialogPreview(
    modifier: Modifier = Modifier,
) {
    MifosTheme {
        MifosAlertDialog(
            dialogTitle = "Dialog Title",
            dialogText = "Dialog Text",
            dismissText = "Dismiss",
            confirmationText = "Confirm",
            onDismissRequest = {},
            onConfirmation = {},
            modifier = modifier,
        )
    }
}