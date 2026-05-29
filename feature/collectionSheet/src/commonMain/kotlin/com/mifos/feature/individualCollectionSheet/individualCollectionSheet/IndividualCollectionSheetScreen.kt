/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
@file:OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)

package com.mifos.feature.individualCollectionSheet.individualCollectionSheet

import androidclient.feature.collectionsheet.generated.resources.Res
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_individual_collection_sheet
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mifos.core.designsystem.component.MifosScaffold
import com.mifos.core.designsystem.component.MifosTabRow
import com.mifos.core.designsystem.utility.TabContent
import com.mifos.core.ui.util.DevicePreview
import com.mifos.feature.individualCollectionSheet.newIndividualCollectionSheet.NewIndividualCollectionSheetScreen
import com.mifos.feature.individualCollectionSheet.savedIndividualCollectionSheet.SavedIndividualCollectionSheetCompose
import com.mifos.room.entities.collectionsheet.IndividualCollectionSheet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun IndividualCollectionSheetScreen(
    onBackPressed: () -> Unit,
    onDetail: (String, IndividualCollectionSheet) -> Unit, // Navigate to Individual C.S.Details Screen.
) {
        // This is the First Screen, Navigates to IndividualCollectionSheetScreen, When we tap on Side-Menu Item.
        // From this as the default tab = NEW ,  So it directly shows: NewIndividualCollectionSheetScreen
        // Content is taking FULL space and visually hiding the TabRow.

        /* IndividualCollectionSheetScreen
            ↓
        NEW tab (default)
            ↓
        NewIndividualCollectionSheetScreen  */

    /*val snackbarHostState = remember { SnackbarHostState() }

    val pagerState = rememberPagerState(
        pageCount = { IndividualCollectionSheetScreenContents.entries.size },
    )

    val tabContents = listOf(
        TabContent(IndividualCollectionSheetScreenContents.NEW.name) {
            NewIndividualCollectionSheetScreen(onDetail = onDetail)
        },
        TabContent(IndividualCollectionSheetScreenContents.SAVED.name) {
            SavedIndividualCollectionSheetCompose()
        },
    )

    MifosScaffold(
        title = stringResource(Res.string.feature_collection_sheet_individual_collection_sheet),
        onBackPressed = onBackPressed,
        snackbarHostState = snackbarHostState,
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(horizontal = 14.dp),
        ) {
            MifosTabRow(tabContents = tabContents, pagerState = pagerState)
        }
    }*/

    val snackbarHostState = remember { SnackbarHostState() }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { IndividualCollectionSheetScreenContents.entries.size },
    )

    val scope = rememberCoroutineScope()
    val tabs = IndividualCollectionSheetScreenContents.entries

    MifosScaffold(
        title = stringResource(Res.string.feature_collection_sheet_individual_collection_sheet),
        onBackPressed = onBackPressed,
        snackbarHostState = snackbarHostState,
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp)
        ) {

            //  Tabs ALWAYS visible
            TabRow(
                selectedTabIndex = pagerState.currentPage
            ) {
                tabs.forEachIndexed { index, tab ->
                    Tab(
                        selected = pagerState.currentPage == index,
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        text = { Text(tab.name) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            //  FIX: Give remaining space only
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)   //  IMPORTANT FIX
            ) { page ->

                when (tabs[page]) {

                    IndividualCollectionSheetScreenContents.NEW -> {
                        NewIndividualCollectionSheetScreen(
                            onDetail = onDetail
                        )
                    }

                    IndividualCollectionSheetScreenContents.SAVED -> {
                        SavedIndividualCollectionSheetCompose()
                    }
                }
            }
        }
    }

}

enum class IndividualCollectionSheetScreenContents {
    NEW,
    SAVED,
}

@DevicePreview
@Composable
private fun IndividualCollectionSheetScreenPreview() {
    IndividualCollectionSheetScreen(onBackPressed = {}, onDetail = { _, _ -> })
}
