/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
@file:OptIn(ExperimentalFoundationApi::class)

package com.mifos.feature.individualCollectionSheet.individualCollectionSheetDetails

import androidclient.feature.collectionsheet.generated.resources.Res
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_failed_to_save_collection_sheet
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_ic_dp_placeholder
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_individual_collection_details
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_save_collection_sheet_success
import androidclient.feature.collectionsheet.generated.resources.refer_earn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Gray
import androidx.compose.ui.graphics.Color.Companion.LightGray
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mifos.core.designsystem.component.MifosMenuDropDownItem2
import com.mifos.core.designsystem.component.MifosScaffold
import com.mifos.core.designsystem.component.MifosSweetError
import com.mifos.core.designsystem.icon.MifosIcons
import com.mifos.core.model.objects.account.loan.PaymentTypeOptions
import com.mifos.core.model.objects.collectionsheets.LoanAndClientName
import com.mifos.core.model.objects.collectionsheets.LoanCollectionSheet
import com.mifos.core.network.model.IndividualCollectionSheetPayload
import com.mifos.core.ui.components.MifosProgressIndicator
import com.mifos.core.ui.util.DevicePreview
import com.mifos.room.entities.collectionsheet.ClientCollectionSheet
import com.mifos.room.entities.collectionsheet.IndividualCollectionSheet
import com.mifos.room.entities.noncore.BulkRepaymentTransactions
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun IndividualCollectionSheetDetailsScreen(
    onBackPressed: () -> Unit,
    submit: (Int, IndividualCollectionSheetPayload, List<String>, LoanAndClientName, List<PaymentTypeOptions>, Int) -> Unit,
    viewModel: IndividualCollectionSheetDetailsViewModel = koinViewModel(),
) {
    val state by viewModel.individualCollectionSheetDetailsUiState.collectAsStateWithLifecycle()
    val loansAndClientNames =
        viewModel.filterLoanAndClientNames(viewModel.sheet.clients ?: emptyList())

    IndividualCollectionSheetDetailsScreen(
        sheet = viewModel.sheet,
        loansAndClientNames = loansAndClientNames,
        state = state,
        onBackPressed = onBackPressed,
        onRetry = {},
        submit = submit,
        onSave = {
            viewModel.submitIndividualCollectionSheet(it)
        },
    )
}


/*
@Composable
internal fun IndividualCollectionSheetDetailsScreen(
    sheet: IndividualCollectionSheet,
    loansAndClientNames: List<LoanAndClientName>,
    state: IndividualCollectionSheetDetailsUiState,
    onBackPressed: () -> Unit,
    onRetry: () -> Unit,
    submit: (
        Int,
        IndividualCollectionSheetPayload,
        List<String>,
        LoanAndClientName,
        List<PaymentTypeOptions>,
        Int,
    ) -> Unit,
    modifier: Modifier = Modifier,
    onSave: (IndividualCollectionSheetPayload) -> Unit,
) {

    val scope = rememberCoroutineScope()

    val snackbarHostState by remember {
        mutableStateOf(SnackbarHostState())
    }

    var payload by rememberSaveable {
        mutableStateOf(IndividualCollectionSheetPayload())
    }

    var showLoading by rememberSaveable {
        mutableStateOf(false)
    }

    var showError by rememberSaveable {
        mutableStateOf(false)
    }

    LaunchedEffect(key1 = loansAndClientNames) {

        payload = IndividualCollectionSheetPayload()

        for (loanAndClientName in loansAndClientNames) {

            val loanCollectionSheet = loanAndClientName.loan

            if (loanCollectionSheet != null) {

                payload.bulkRepaymentTransactions.add(
                    BulkRepaymentTransactions(
                        loanCollectionSheet.loanId,
                        loanCollectionSheet.totalDue +
                                loanCollectionSheet.chargesDue,
                    )
                )
            }
        }
    }

    when (state) {

        is IndividualCollectionSheetDetailsUiState.Error -> {
            showLoading = false
            showError = true
        }

        is IndividualCollectionSheetDetailsUiState.Loading -> {
            showLoading = true
        }

        is IndividualCollectionSheetDetailsUiState.SavedSuccessfully -> {

            showLoading = false

            val message = stringResource(
                Res.string.feature_collection_sheet_save_collection_sheet_success
            )

            scope.launch {
                snackbarHostState.showSnackbar(message)
            }
        }

        IndividualCollectionSheetDetailsUiState.Empty -> Unit
    }

    MifosScaffold(
        modifier = modifier,
        onBackPressed = onBackPressed,
        title = stringResource(
            Res.string.feature_collection_sheet_individual_collection_details,
        ),
        actions = {

            IconButton(
                onClick = {
                    onSave(payload)
                },
            ) {

                Icon(
                    imageVector = MifosIcons.Save,
                    contentDescription = null,
                )
            }
        },
        snackbarHostState = snackbarHostState,
    ) { paddingValues ->

        Column(
            modifier = Modifier.padding(paddingValues),
        ) {
            when {
                showLoading -> {
                    MifosProgressIndicator()
                }

                showError -> {

                    MifosSweetError(
                        message = stringResource(
                            Res.string.feature_collection_sheet_failed_to_save_collection_sheet,
                        ),
                    ) {
                        onRetry()
                    }
                }

                else -> {

                    LazyColumn {
                        sheet.clients?.toList()?.let { clients ->
                            itemsIndexed(clients) { index, client ->

                                var selectedLoan by remember(client.clientId) { mutableStateOf( client.loans?.firstOrNull() ) }

                                IndividualCollectionSheetItem(
                                    client = client,
                                    index = index,
                                    selectedLoan = selectedLoan,
                                    onLoanSelected = { loan -> selectedLoan = loan },

                                    onClick = {

                                        val loan = client.loans
                                            ?.takeIf { it.isNotEmpty() }
                                            ?.first()

                                        val loanAndClientName =
                                            LoanAndClientName(
                                                loan = selectedLoan,//loan,
                                                clientName = client.clientName,
                                                id = client.clientId,
                                            )

                                        sheet.paymentTypeOptions?.let { paymentTypeOptions ->

                                            submit(
                                                selectedLoan?.loanId ?: 0,
                                                payload,
                                                paymentTypeOptions.map {
                                                    it.name.toString()
                                                },
                                                loanAndClientName,
                                                paymentTypeOptions.toList(),
                                                client.clientId,
                                            )                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
*/


@Composable
internal fun IndividualCollectionSheetDetailsScreen(
    sheet: IndividualCollectionSheet,
    loansAndClientNames: List<LoanAndClientName>,
    state: IndividualCollectionSheetDetailsUiState,
    onBackPressed: () -> Unit,
    onRetry: () -> Unit,
    submit: (
        Int,
        IndividualCollectionSheetPayload,
        List<String>,
        LoanAndClientName,
        List<PaymentTypeOptions>,
        Int,
    ) -> Unit,
    modifier: Modifier = Modifier,
    onSave: (IndividualCollectionSheetPayload) -> Unit,
) {

    val scope = rememberCoroutineScope()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var payload by rememberSaveable {
        mutableStateOf(
            IndividualCollectionSheetPayload()
        )
    }

    var showLoading by rememberSaveable {
        mutableStateOf(false)
    }

    var showError by rememberSaveable {
        mutableStateOf(false)
    }

    // Initial Payload Creation
    LaunchedEffect(loansAndClientNames) {

        payload = IndividualCollectionSheetPayload()

        loansAndClientNames.forEach { loanAndClientName ->

            val loan = loanAndClientName.loan

            if (loan != null) {

                payload.bulkRepaymentTransactions.add(
                    BulkRepaymentTransactions(
                        loan.loanId,
                        loan.calculatedTotalDue//+ loan.calculatedTotalDue,
                    )
                )
            }
        }
    }

    when (state) {

        is IndividualCollectionSheetDetailsUiState.Error -> {
            showLoading = false
            showError = true
        }

        is IndividualCollectionSheetDetailsUiState.Loading -> {
            showLoading = true
        }

        is IndividualCollectionSheetDetailsUiState.SavedSuccessfully -> {

            showLoading = false

            val message = stringResource(
                Res.string.feature_collection_sheet_save_collection_sheet_success
            )

            scope.launch {
                snackbarHostState.showSnackbar(message)
            }
        }

        IndividualCollectionSheetDetailsUiState.Empty -> Unit
    }

    MifosScaffold(
        modifier = modifier,
        onBackPressed = onBackPressed,
        title = stringResource(
            Res.string.feature_collection_sheet_individual_collection_details,
        ),
        actions = {

            IconButton(
                onClick = {
                    onSave(payload)
                },
            ) {

                Icon(
                    imageVector = MifosIcons.Save,
                    contentDescription = null,
                )
            }
        },
        snackbarHostState = snackbarHostState,
    ) { paddingValues ->

        Column(
            modifier = Modifier.padding(paddingValues),
        ) {
            when {

                showLoading -> {
                    MifosProgressIndicator()
                }

                showError -> {

                    MifosSweetError(
                        message = stringResource(
                            Res.string.feature_collection_sheet_failed_to_save_collection_sheet,
                        ),
                    ) {
                        onRetry()
                    }
                }

                else -> {

                    LazyColumn {

                        sheet.clients?.let { clients ->

                            itemsIndexed(
                                items = clients,
                                key = { _, client ->
                                    client.clientId
                                },
                            ) { index, client ->

                                // Selected Loan State per Client
                                var selectedLoan by remember(client.clientId) {
                                    mutableStateOf(
                                        client.loans?.firstOrNull()
                                    )
                                }

                                IndividualCollectionSheetItem(
                                    client = client,
                                    index = index,
                                    selectedLoan = selectedLoan,

                                    onLoanSelected = { loan ->
                                        selectedLoan = loan
                                    },

                                    onClick = {

                                        val loanAndClientName =
                                            LoanAndClientName(
                                                loan = selectedLoan,
                                                clientName = client.clientName,
                                                id = client.clientId,
                                            )

                                        sheet.paymentTypeOptions?.let { paymentTypeOptions ->

                                            submit(
                                                index, // KEEP INDEX ONLY
                                                payload,
                                                paymentTypeOptions.map {
                                                    it.name.toString()
                                                },
                                                loanAndClientName,
                                                paymentTypeOptions.toList(),
                                                client.clientId,
                                            )
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}



// For Single client with multiple Loans.


@Composable
private fun IndividualCollectionSheetItem(
    client: ClientCollectionSheet,
    index: Int,
    selectedLoan: LoanCollectionSheet?,
    onLoanSelected: (LoanCollectionSheet) -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    var expanded by remember {
        mutableStateOf(false)
    }
    var applicationsItemSize by remember { mutableStateOf(IntSize.Zero) }
        // Anchor coordinates
    var dropdownOffset by remember {
        mutableStateOf(IntOffset.Zero)
    }

    var dropdownSize by remember {
        mutableStateOf(IntSize.Zero)
    }

    val density = LocalDensity.current

    //var selectedLoanId by remember(client) { mutableStateOf( client.loans?.firstOrNull()?.loanId ) }
    //val selectedLoan = client.loans?.find { it.loanId == selectedLoanId }

    OutlinedCard(
        modifier = modifier
            .padding(
                horizontal = 8.dp,
                vertical = 4.dp,
            )
            .fillMaxWidth()
            .combinedClickable(
                onClick = {
                    onClick()
                },
                onLongClick = {},
            ),
        elevation = CardDefaults.outlinedCardElevation(
            defaultElevation = 1.dp
        ),
        border = BorderStroke(
            width = 1.dp,
            color = LightGray,
        ),
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            // Client Image
            Image(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.dp,
                        color = LightGray,
                        shape = CircleShape,
                    ),
                painter = painterResource(
                    Res.drawable.refer_earn
                ),
                contentDescription = null,
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Divider
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(120.dp)
                    .background(LightGray),
            )

            Spacer(modifier = Modifier.width(13.dp))
                // Right End Part Column.
            Column(
                modifier = Modifier.weight(1f),
            ) {

                // Client Name
                Text(
                    text = client.clientName.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Loan Selector Row
/*                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            expanded = true
                        },
                    shape = RoundedCornerShape(10.dp),
                    tonalElevation = 2.dp,
                    border = BorderStroke(
                        width = 0.8.dp,
                        color = LightGray,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 8.dp,
                                vertical = 7.dp,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = selectedLoan?.productShortName
                                    ?: "-",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                            )

                            //Spacer(modifier = Modifier.height(2.dp))
                        }

                        Icon(
                            imageVector = MifosIcons.ArrowDropDown,
                            contentDescription = null,
                        )
                    }
                }*/

                Box {
                    // CLICKABLE DROPDOWN FIELD
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = 0.8.dp,
                                color = LightGray,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable {
                                expanded = true
                            }
                            .padding(
                                horizontal = 12.dp,
                                vertical = 8.dp,
                            )
                            .onGloballyPositioned { coordinates ->
                                dropdownOffset =
                                    coordinates.positionInWindow().run {
                                        IntOffset(
                                            x.toInt(),
                                            y.toInt(),
                                        )
                                    }
                                dropdownSize = coordinates.size
                            },

                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = selectedLoan?.let {
                                "${it.productShortName} (#${it.loanId})"
                            } ?: "-",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                        )
                        Icon(
                            imageVector = MifosIcons.ArrowDropDown,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = Gray
                        )
                    }
                    // DROPDOWN MENU
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {
                            expanded = false
                        },
                        offset = with(density) {
                                // Make dropdown width, dynamic based on actual selector width
                            val anchorWidth = dropdownSize.width.toDp()
                            // shift popup to right align

                            DpOffset(
                                x = (anchorWidth * 0.52f), //0.dp + 15.toDp(),
                                y = (dropdownSize.height).toDp()- 42.toDp()
                            )
                        },
                    ) {

                        client.loans?.forEach { loan ->

                            MifosMenuDropDownItem2(
                                option = "${loan.productShortName} (#${loan.loanId})",
                                onClick = {
                                    onLoanSelected(loan)
                                    expanded = false
                                },
                                leadingIcon = MifosIcons.AccountBalance,
                                showArrow = false,
                            )
                        }
                    }
                }

                /*
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = {
                                        expanded = false
                                    },
                                ) {

                                    client.loans?.forEach { loan ->

                                        MifosMenuDropDownItem(
                                            option = "${loan.productShortName} (#${loan.loanId})",
                                            onClick = {
                                                onLoanSelected(loan)
                                                //selectedLoanId = loan.loanId

                                                expanded = false
                                            },
                                        )
                                    }
                                }
                */

                Spacer(modifier = Modifier.height(13.dp))

                // Total Due
                Text(
                    text = "Total Due : ${
                        selectedLoan?.calculatedTotalDue ?: 0
                    }",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Charges
                Text(
                    text = "Interest Due : ${
                        selectedLoan?.interestDue ?: 0
                    }",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Account Number
                Text(
                    text = "Account : ${
                        selectedLoan?.accountId ?: "-"
                    }",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Icon(
                imageVector = MifosIcons.ArrowForward,
                contentDescription = null,
            )
        }
    }
}



/*
@Composable
private fun IndividualCollectionSheetItem(
    client: ClientCollectionSheet,
    index: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    OutlinedCard(
        modifier = modifier
            .padding(6.dp)
            .combinedClickable(
                onClick = {
                    onClick()
                },
                onLongClick = {},
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 10.dp,
                    vertical = 8.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                modifier = Modifier
                    .size(45.dp)
                    .clip(CircleShape)
                    .border(width = 0.7.dp, LightGray, shape = CircleShape),
                painter = painterResource(Res.drawable.refer_earn),
                contentDescription = "collection sheet placeholder",
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
            ) {
                client.clientName?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyLarge,

                    )
                }

                val loan = client.loans?.firstOrNull()

                Row {
                    Text(
                        text = stringResource(Res.string.feature_collection_sheet_total_due),
                        style = MaterialTheme.typography.bodyMedium,

                    )
                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = loan?.totalDue?.toString() ?: "0",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Row {
                    Text(
                        text = stringResource(Res.string.feature_collection_sheet_total_charges),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = loan?.chargesDue?.toString() ?: "0",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(
                    text = "${loan?.productShortName?.toString() ?: "0"} (#${
                        loan?.loanId?.toString() ?: "0"
                    })",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Icon(
                imageVector = MifosIcons.ArrowForward,
                contentDescription = null,
            )
        }
    }
}
*/


@DevicePreview
@Composable
private fun IndividualCollectionSheetDetailsScreenEmptyPreview() {
    IndividualCollectionSheetDetailsScreen(
        sheet = IndividualCollectionSheet(),
        loansAndClientNames = emptyList(),
        state = IndividualCollectionSheetDetailsUiState.Empty,
        onBackPressed = {},
        onRetry = {},
        submit = { _, _, _, _, _, _ -> },
        onSave = {},
    )
}

@DevicePreview
@Composable
private fun IndividualCollectionSheetDetailsScreenErrorPreview() {
    IndividualCollectionSheetDetailsScreen(
        sheet = IndividualCollectionSheet(),
        loansAndClientNames = emptyList(),
        state = IndividualCollectionSheetDetailsUiState.Error(stringResource(Res.string.feature_collection_sheet_failed_to_save_collection_sheet)),
        onBackPressed = {},
        onRetry = {},
        submit = { _, _, _, _, _, _ -> },
        onSave = {},
    )
}

@DevicePreview
@Composable
private fun IndividualCollectionSheetDetailsScreenLoadingPreview() {
    IndividualCollectionSheetDetailsScreen(
        sheet = IndividualCollectionSheet(),
        loansAndClientNames = emptyList(),
        state = IndividualCollectionSheetDetailsUiState.Loading,
        onBackPressed = {},
        onRetry = {},
        submit = { _, _, _, _, _, _ -> },
        onSave = {},
    )
}

@DevicePreview
@Composable
private fun IndividualCollectionSheetDetailsScreenSuccessPreview() {
    IndividualCollectionSheetDetailsScreen(
        sheet = IndividualCollectionSheet(),
        loansAndClientNames = emptyList(),
        state = IndividualCollectionSheetDetailsUiState.SavedSuccessfully,
        onBackPressed = {},
        onRetry = {},
        submit = { _, _, _, _, _, _ -> },
        onSave = {},
    )
}
