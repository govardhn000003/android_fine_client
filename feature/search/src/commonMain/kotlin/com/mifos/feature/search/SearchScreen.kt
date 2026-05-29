/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.search

import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mifos.core.designsystem.component.MifosScaffold
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.model.objects.SearchedEntity
import com.mifos.core.ui.components.FabButton
import com.mifos.core.ui.components.FabButtonState
import com.mifos.core.ui.components.FabType
import com.mifos.core.ui.components.MultiFloatingActionButton
import com.mifos.core.ui.util.DevicePreview
import com.mifos.feature.search.components.SearchBox
import com.mifos.feature.search.components.SearchScreenResult
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.mifos.core.ui.components.CommonSearchBar

@Composable
fun SearchScreen(
    onFabClick: (FabType) -> Unit,
    onSearchOptionClick: (SearchedEntity) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = koinViewModel(),
) {
    val state by viewModel.state
    val searchResultState by viewModel.searchResult.collectAsStateWithLifecycle()

    SearchScreenContent(
        modifier = modifier,
        state = state,
        searchResultState = searchResultState,
        onEvent = viewModel::onEvent,
        onFabClick = onFabClick,
        onResultItemClick = onSearchOptionClick,
    )
}


@Composable
internal fun SearchScreenContent(
    state: SearchScreenState,
    searchResultState: SearchResultState,
    onEvent: (SearchScreenEvent) -> Unit,
    onFabClick: (FabType) -> Unit,
    onResultItemClick: (SearchedEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    var fabButtonState by remember {
        mutableStateOf<FabButtonState>(FabButtonState.Collapsed)
    }

    MifosScaffold(
        modifier = modifier,
        floatingActionButton = {
            MultiFloatingActionButton(
                fabButtons = listOf(
                    FabButton.VectorFab(FabType.CLIENT, MifosIcons.Person),
                    FabButton.VectorFab(FabType.CENTER, MifosIcons.buildingIcon),
                    FabButton.VectorFab(FabType.GROUP, MifosIcons.People),
                ),
                fabButtonState = fabButtonState,
                onFabButtonStateChange = { fabButtonState = it },
                onFabClick = onFabClick,
            )
        },
        snackbarHostState = snackbarHostState,
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            //  NEW SEARCH BAR
            CommonSearchBar(
                modifier = Modifier.padding(horizontal = 10.5.dp, vertical = 4.dp),

                filterTypes = listOf("All") + FilterOption.values.map { it.label },

                searchText = state.searchText,

                onSearchTextChanged = {
                    onEvent(SearchScreenEvent.UpdateSearchText(it))
                },

                onSearch = {
                    onEvent(SearchScreenEvent.PerformSearch)
                },

                onFilterSelected = { selected ->
                    val filter = if (selected == "All") {
                        null
                    } else {
                        FilterOption.values.find { it.label == selected }
                    }

                    onEvent(SearchScreenEvent.UpdateSelectedFilter(filter))
                }
            )

            //  EXISTING RESULT UI (UNCHANGED)
            SearchScreenResult(
                modifier = Modifier.weight(1f),
                searchResultState = searchResultState,
                onResultItemClick = onResultItemClick,
            )
        }
    }
}

/*
@VisibleForTesting
@Composable
internal fun SearchScreenContent(
    state: SearchScreenState,
    searchResultState: SearchResultState,
    onEvent: (SearchScreenEvent) -> Unit,
    onFabClick: (FabType) -> Unit,
    onResultItemClick: (SearchedEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var fabButtonState by remember {
        mutableStateOf<FabButtonState>(FabButtonState.Collapsed)
    }

    MifosScaffold(
        modifier = modifier,
        floatingActionButton = {
            MultiFloatingActionButton(
                fabButtons = listOf(
                    FabButton.VectorFab(
                        type = FabType.CLIENT,
                        iconRes = MifosIcons.Person,
                    ),
                    FabButton.VectorFab(
                        type = FabType.CENTER,
                        iconRes = MifosIcons.buildingIcon,
                    ),
                    FabButton.VectorFab(
                        type = FabType.GROUP,
                        iconRes = MifosIcons.People,
                    ),
                ),
                fabButtonState = fabButtonState,
                onFabButtonStateChange = {
                    fabButtonState = it
                },
                onFabClick = onFabClick,
            )
        },
        snackbarHostState = snackbarHostState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start,
        ) {

            SearchBox(
                modifier = Modifier
                    .padding(horizontal = 16.dp),
                state = state,
                onEvent = onEvent,
            )

            SearchScreenResult(
                modifier = Modifier.weight(2f),
                searchResultState = searchResultState,
                onResultItemClick = onResultItemClick,
            )
        }
    }
}
*/

@DevicePreview
@Composable
private fun SearchScreenContentEmptyStateAndLoadingPreview() {
    SearchScreenContent(
        modifier = Modifier,
        state = SearchScreenState(),
        searchResultState = SearchResultState.Loading,
        onEvent = {},
        onFabClick = {},
        onResultItemClick = {},
    )
}

@DevicePreview
@Composable
private fun SearchScreenContentInitialEmptyStatePreview() {
    SearchScreenContent(
        modifier = Modifier,
        state = SearchScreenState(),
        searchResultState = SearchResultState.Empty(),
        onEvent = {},
        onFabClick = {},
        onResultItemClick = {},
    )
}

@DevicePreview
@Composable
private fun SearchScreenContentEmptyResultPreview() {
    SearchScreenContent(
        modifier = Modifier,
        state = SearchScreenState(
            searchText = "yyy",
            selectedFilter = FilterOption.Groups,
        ),
        searchResultState = SearchResultState.Empty(false),
        onEvent = {},
        onFabClick = {},
        onResultItemClick = {},
    )
}

@DevicePreview
@Composable
private fun SearchScreenContentErrorPreview() {
    SearchScreenContent(
        modifier = Modifier,
        state = SearchScreenState(),
        searchResultState = SearchResultState.Error("Something went wrong!"),
        onEvent = {},
        onFabClick = {},
        onResultItemClick = {},
    )
}
