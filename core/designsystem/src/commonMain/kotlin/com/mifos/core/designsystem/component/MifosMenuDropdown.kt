/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.designsystem.theme.MifosTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun MifosMenuDropDownItem(
    option: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DropdownMenuItem(
        text = {
            Text(
                modifier = Modifier.padding(6.dp),
                text = option,
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        onClick = { onClick() },
        modifier = modifier,
    )
}

@Composable
fun MifosMenuDropDownItem2(
    option: String,
    onClick: () -> Unit,
    leadingIcon: ImageVector? = null,   // 👈 LEFT ICON
    showArrow: Boolean = false          // 👈 RIGHT ARROW
) {
    DropdownMenuItem(
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // 🔹 Left Icon
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                // 🔹 Text
                Text(
                    text = option,
                    modifier = Modifier.weight(1f)
                )

                // 🔹 Right Arrow
                if (showArrow) {
                    Icon(
                        imageVector = MifosIcons.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        },
        onClick = onClick
    )
}

@Preview
@Composable
private fun MifosMenuDropDownItemPreview() {
    MifosTheme {
        DropdownMenu(
            expanded = true,
            onDismissRequest = {},
        ) {
            MifosMenuDropDownItem(
                option = "Profile",
                onClick = {},
            )
            MifosMenuDropDownItem(
                option = "Settings",
                onClick = {},
            )
            MifosMenuDropDownItem(
                option = "Logout",
                onClick = {},
            )
        }
    }
}
