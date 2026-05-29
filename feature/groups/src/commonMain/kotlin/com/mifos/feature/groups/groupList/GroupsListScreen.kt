/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.groups.groupList

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.room.entities.group.GroupEntity
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal expect fun GroupsListRoute(
    paddingValues: PaddingValues = PaddingValues(0.dp),
    onAddGroupClick: () -> Unit,
    onGroupClick: (groupId: Int) -> Unit,
    viewModel: GroupsListViewModel = koinViewModel(),
    navController: NavController,   //  ADD THIS
    onRefresh: () -> Unit = {},   //Pass Simple Lambda - No Android Specific Code, called when screen resumes
)

/*
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroupItem(
    group: GroupEntity,
    doesSelected: Boolean,
    inSelectionMode: Boolean,
    onGroupClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSelectItem: () -> Unit,
) {
    val borderStroke = if (doesSelected) {
        BorderStroke(1.dp, Color.Blue)
    } else {
        CardDefaults.outlinedCardBorder()
    }
    val containerColor = if (doesSelected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        Color.Unspecified
    }
    // TODO: replace primary with Green after we define Theme colours of mockups
    val indicatorColor = if (group.active == true) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }

    group.name?.let {
        OutlinedCard(
            modifier = modifier
                .testTag(it)
                .padding(8.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .combinedClickable(
                    onClick = {
                        if (inSelectionMode) {
                            onSelectItem()
                        } else {
                            onGroupClick()
                        }
                    },
                    onLongClick = onSelectItem,
                ),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = containerColor,
            ),
            border = borderStroke,
        ) {
            ListItem(
                leadingContent = {
                    Canvas(
                        modifier = Modifier.size(16.dp),
                        onDraw = {
                            drawCircle(
                                color = indicatorColor,
                            )
                        },
                    )
                },
                headlineContent = {
                    Text(text = it)
                },
                supportingContent =
                {
                    Text(text = group.accountNo ?: "Default:0001")
                },
                overlineContent =
                {
                    Text(text = group.officeName ?: "Default")
                },
                trailingContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (group.sync) {
                            Icon(imageVector = MifosIcons.DoneAll, contentDescription = "Sync")
                        }

                        Icon(
                            imageVector = MifosIcons.ArrowForward,
                            contentDescription = "Arrow Forward Icon",
                        )
                    }
                },
            )
        }
    }
}
*/

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GroupItem(
    group: GroupEntity,
    doesSelected: Boolean,
    inSelectionMode: Boolean,
    onGroupClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSelectItem: () -> Unit,
) {
    val borderStroke = if (doesSelected) {
        BorderStroke(1.dp, Color.Blue)
    } else {
        CardDefaults.outlinedCardBorder()
    }
    val containerColor = if (doesSelected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        Color.Unspecified
    }
    val indicatorColor = when (group.status?.value?.lowercase()) {
        "active" -> Color(0xFF4CAF50)
        "pending" -> Color(0xFFFFC107)
        "closed" -> Color(0xFFF44336)
        else -> Color.Gray
    }

/*    val indicatorColor = if (group.active == true) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }*/

    group.name?.let { groupName ->
        OutlinedCard(
            modifier = modifier
                .testTag(groupName)
                .padding(8.dp)
                .fillMaxWidth()
                //.clip(RoundedCornerShape(10.dp))
                .combinedClickable(
                    onClick = {
                        if (inSelectionMode) {
                            onSelectItem()
                        } else {
                            onGroupClick()
                        }
                    },
                    onLongClick = onSelectItem,
                ),
            shape = RoundedCornerShape(10.dp),
            colors = CardDefaults.outlinedCardColors(
                containerColor = containerColor,
            ),
            border = borderStroke,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically, //  key fix
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Leading — colored circle indicator
/*                Canvas(
                    modifier = Modifier.size(12.dp),
                ) {
                    drawCircle(
                        color = indicatorColor,
                        radius = size.minDimension / 2,
                        center = center,
                    )
                }*/

                Canvas(
                    modifier = Modifier.size(16.dp),
                    onDraw = {
                        drawCircle(
                            color = if (group.active == true) Color.Green else Color.Red,
                        )
                    },
                )

                Spacer(modifier = Modifier.width(16.dp))

                // Middle — group info
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Office name (overline)
                    Text(
                        text = group.officeName ?: "Default",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    // Group name (headline)
                    Text(
                        text = groupName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                    )

                    // Account number (supporting) — only show if available
                    group.accountNo?.let { accountNo ->
                        Text(
                            text = accountNo,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Trailing — sync + arrow, always centered
                Row(
                    verticalAlignment = Alignment.CenterVertically, //  always centered
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (group.sync) {
                        Icon(
                            imageVector = MifosIcons.DoneAll,
                            contentDescription = "Sync",
                        )
                    }
                    Icon(
                        imageVector = MifosIcons.ArrowForward,
                        contentDescription = "Arrow Forward Icon",
                    )
                }
            }
        }
    }

}
