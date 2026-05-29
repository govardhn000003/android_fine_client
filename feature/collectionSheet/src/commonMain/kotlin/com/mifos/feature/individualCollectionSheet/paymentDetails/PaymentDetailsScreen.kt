/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.individualCollectionSheet.paymentDetails

import androidclient.feature.collectionsheet.generated.resources.Res
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_account_number
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_add_payment_detail
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_bank_number
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_cancel
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_cheque_number
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_no_payment_added
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_payment_type
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_receipt_number
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_routing_code
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_save
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_total_charges
import androidclient.feature.collectionsheet.generated.resources.feature_collection_sheet_total_due
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mifos.core.common.utils.PaymentFieldVisibility
import com.mifos.core.designsystem.component.MifosButton
import com.mifos.core.designsystem.component.MifosOutlinedTextField
import com.mifos.core.designsystem.component.MifosScaffold
import com.mifos.core.designsystem.component.MifosTextFieldDropdown
import com.mifos.core.model.objects.account.loan.PaymentTypeOptions
import com.mifos.core.model.objects.collectionsheets.LoanAndClientName
import com.mifos.core.network.model.IndividualCollectionSheetPayload
import com.mifos.core.ui.components.MifosUserImage
import com.mifos.core.ui.util.DevicePreview
import com.mifos.room.entities.noncore.BulkRepaymentTransactions
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
internal fun PaymentDetailsScreenRoute(
    onBackPressed:() -> Unit,
    viewModel: PaymentDetailsViewModel = koinViewModel(),
) {
    val profileImage = viewModel.profileImage.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedPaymentMode by
    viewModel.selectedPaymentMode.collectAsStateWithLifecycle()

    val validatePaymentDetails = viewModel.validatePaymentDetails()

    PaymentsDetailsScreen(
        uiState = uiState,
        clientId = viewModel.clientId,
        position = viewModel.position,
        payload = viewModel.individualCollectionSheetPayload,
        loanAndClientNameItem = viewModel.loanAndClientName,
        paymentTypeOptionList = viewModel.paymentTypeOptionsName,
        paymentTypeOptions = viewModel.paymentTypeOptions,
        getClientImage = profileImage.value,
        validatePaymentDetails =
            viewModel::validatePaymentDetails, // Passing function Reference directly.
        selectedPaymentMode = selectedPaymentMode,
        onPaymentTypeSelected =
            viewModel::onPaymentTypeSelected,
        onBackPressed = onBackPressed
    )
    // DOES NOT call backend API on "Save" button clicked.
        // It only updates the  payload.bulkRepaymentTransactions[position]

    // "Submit Payment", Save Collection Sheet Api will called.

}

@Composable
internal fun PaymentsDetailsScreen(
    uiState: PaymentDetailsUiState,
    clientId: Int,
    position: Int,
    payload: IndividualCollectionSheetPayload,
    loanAndClientNameItem: LoanAndClientName,
    paymentTypeOptionList: List<String>,
    paymentTypeOptions: List<PaymentTypeOptions>,
    getClientImage: ByteArray?,
    modifier: Modifier = Modifier,
    selectedPaymentMode: PaymentMode,
    validatePaymentDetails:() -> Boolean,
    onPaymentTypeSelected: (
        String,
        Int
    ) -> Unit,
    onBackPressed: () -> Unit = {},
    onSubmitPayment: () -> Unit = {},
) {
    // UI elements Visibility should Come from View-Model state.

    val loanCollectionSheetItem = loanAndClientNameItem.loan
    val snackBarHostState = remember { SnackbarHostState() }

    val bulkRepaymentTransactions by rememberSaveable {
        mutableStateOf(BulkRepaymentTransactions())
    }

    var totalDues by rememberSaveable {
        mutableStateOf(
            loanCollectionSheetItem?.calculatedTotalDue?.toString() ?: "0.0",
        )
    }
    var paymentType by rememberSaveable {
        mutableStateOf("")
    }
    val totalCharges by rememberSaveable {
        mutableStateOf(loanCollectionSheetItem?.feeDue?: 0.0)
    }
    var accountNumber by rememberSaveable {
        mutableStateOf("")
    }

    var chequeNumber by rememberSaveable {
        mutableStateOf("")
    }

    var routingCode by rememberSaveable {
        mutableStateOf("")
    }

    var receiptNumber by rememberSaveable {
        mutableStateOf("")
    }

    var bankNumber by rememberSaveable {
        mutableStateOf("")
    }
    var upiReference by rememberSaveable {
        mutableStateOf("")
    }

    var showAdditionalDetails by rememberSaveable {
        mutableStateOf(false)
    }
    var addPaymentDetailsBtnVisibility by rememberSaveable {
        mutableStateOf(true)
    }

    var noPaymentVisibility by rememberSaveable {
        mutableStateOf(true)
    }
        // Payment Mode.
/*
    var selectedPaymentMode by rememberSaveable {
        mutableStateOf(PaymentMode.CASH)
    }

*/
    val fieldVisibility =
        getPaymentFieldVisibility(selectedPaymentMode)
        //Create Filter Options
    val filteredPaymentTypeOptions =
        paymentTypeOptions.filterNot {

            it.name == "Repayment Adjustment Chargeback" ||
                    it.name == "Repayment Adjustment Refund"
        }

        // Create Filter List.
    val filteredPaymentTypeNames =
        filteredPaymentTypeOptions.map {
            it.name.orEmpty()
        }

    var showPaymentDialog by remember { mutableStateOf(false) }

    fun onSaveAdditionalItem(
        transaction: BulkRepaymentTransactions,
        position: Int,
    ) {
        payload.bulkRepaymentTransactions[position] = transaction
    }

    fun onShowSheetMandatoryItem(
        transaction: BulkRepaymentTransactions,
        position: Int,
    ) {
        payload.bulkRepaymentTransactions[position] = transaction
    }

    fun cancelAdditional() {

        val charge1 =
            totalCharges ?: 0.0

        val charge2 =
            totalDues.toDoubleOrNull() ?: 0.0

        bulkRepaymentTransactions.loanId =
            loanAndClientNameItem.loan?.loanId ?: 0

        bulkRepaymentTransactions.transactionAmount =
            charge1 + charge2

        showAdditionalDetails = false

        bulkRepaymentTransactions.paymentTypeId = null
        bulkRepaymentTransactions.accountNumber = null
        bulkRepaymentTransactions.checkNumber = null
        bulkRepaymentTransactions.routingCode = null
        bulkRepaymentTransactions.receiptNumber = null
        bulkRepaymentTransactions.bankNumber = null

        onSaveAdditionalItem(
            bulkRepaymentTransactions,
            position,
        )
    }

    fun saveAdditional() {

        var isAnyDetailNull = false

        bulkRepaymentTransactions.loanId =
            loanAndClientNameItem.loan?.loanId ?: 0

        val charge1 =
            totalCharges ?: 0.0

        val charge2 =
            totalDues.toDoubleOrNull() ?: 0.0

        bulkRepaymentTransactions.transactionAmount =
            charge1 + charge2

        if (accountNumber.isNotEmpty()) {
            bulkRepaymentTransactions.accountNumber =
                accountNumber
        } else {
            isAnyDetailNull = true
        }

        if (chequeNumber.isNotEmpty()) {
            bulkRepaymentTransactions.checkNumber =
                chequeNumber
        } else {
            isAnyDetailNull = true
        }

        if (routingCode.isNotEmpty()) {
            bulkRepaymentTransactions.routingCode =
                routingCode
        } else {
            isAnyDetailNull = true
        }

        if (receiptNumber.isNotEmpty()) {
            bulkRepaymentTransactions.receiptNumber =
                receiptNumber
        } else {
            isAnyDetailNull = true
        }

        if (bankNumber.isNotEmpty()) {
            bulkRepaymentTransactions.bankNumber =
                bankNumber
        } else {
            isAnyDetailNull = true
        }

        if (!isAnyDetailNull) {
            noPaymentVisibility = false
            addPaymentDetailsBtnVisibility = false
        }

        onSaveAdditionalItem(
            bulkRepaymentTransactions,
            position,
        )

        showAdditionalDetails = false
    }

    LaunchedEffect(Unit) {

        val defaultBulkRepaymentTransaction =
            BulkRepaymentTransactions()

        loanCollectionSheetItem?.let {

            defaultBulkRepaymentTransaction.loanId =
                it.loanId

            defaultBulkRepaymentTransaction.transactionAmount =
                it.calculatedTotalDue
        }

        onShowSheetMandatoryItem(
            defaultBulkRepaymentTransaction,
            position,
        )
    }

    MifosScaffold(
        title = "Add Payment Details",
        onBackPressed = onBackPressed,
    ) { paddingValues ->

        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 16.dp,
                bottom = 25.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                        ) {

                            // Client Name (Single line + Horizontal scroll)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = loanAndClientNameItem.clientName.orEmpty(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                )

                                Button(
                                    onClick = { showPaymentDialog = true },
                                    contentPadding = PaddingValues(
                                        horizontal = 12.dp,
                                        vertical = 4.dp,
                                    ),
                                    modifier = Modifier.height(32.dp),
                                ) {
                                    Text(
                                        text = "Pay",
                                        fontSize = 12.sp,
                                    )
                                }
                            }

                            if (showPaymentDialog) {
                                PaymentSelectionDialog(
                                    onDismiss = { showPaymentDialog = false },
                                    onConfirm = { method ->
                                        showPaymentDialog = false
                                        // handle selected method
                                    }
                                )
                            }
                            Text(
                                text = "${loanCollectionSheetItem?.productShortName} (#${loanCollectionSheetItem?.accountId})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray,
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            MifosOutlinedTextField(
                                modifier = Modifier.fillMaxWidth(),
                                value = totalDues,
                                onValueChange = { totalDues = it },
                                label = stringResource(
                                    Res.string.feature_collection_sheet_total_due
                                ),
                                error = null,
                                keyboardType = KeyboardType.Number,
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = stringResource(
                                    Res.string.feature_collection_sheet_total_charges
                                ) + " : ${loanCollectionSheetItem?.feeDue}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                        }

                        // Client Image
                        Card(
                            modifier = Modifier.size(78.dp),
                            shape = CircleShape,
                        ) {

                            MifosUserImage(
                                bitmap = getClientImage,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    /*                    Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {

                                            Column(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(end = 16.dp),
                                            ) {

                                                Text(
                                                    text = loanAndClientNameItem.clientName.orEmpty(),
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.Bold,
                                                )

                                                Spacer(modifier = Modifier.height(8.dp))

                                                Text(
                                                    text = "${loanCollectionSheetItem?.productShortName} (#${loanCollectionSheetItem?.accountId})",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = Color.Gray,
                                                )

                                                Spacer(modifier = Modifier.height(16.dp))

                                                MifosOutlinedTextField(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    value = totalDues,
                                                    onValueChange = { totalDues = it },
                                                    label = stringResource(
                                                        Res.string.feature_collection_sheet_total_due
                                                    ),
                                                    error = null,
                                                    keyboardType = KeyboardType.Number,
                                                )

                                                Spacer(modifier = Modifier.height(12.dp))

                                                Text(
                                                    text = stringResource(
                                                        Res.string.feature_collection_sheet_total_charges
                                                    ) + " : ${loanCollectionSheetItem?.chargesDue}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                )
                                            }

                                            MifosUserImage(
                                                bitmap = getClientImage,
                                                modifier = Modifier.size(90.dp),
                                            )
                                        }*/
                }
            }
            if (addPaymentDetailsBtnVisibility) {
                item {

                    MifosButton(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        onClick = {
                            showAdditionalDetails = !showAdditionalDetails
                            addPaymentDetailsBtnVisibility = !addPaymentDetailsBtnVisibility
                            noPaymentVisibility = !noPaymentVisibility
                        },
                    ) {

                        Text(
                            text = stringResource(
                                Res.string.feature_collection_sheet_add_payment_detail
                            )
                        )
                    }
                }
            }

            if (noPaymentVisibility) {

                item {

                    Text(
                        text = stringResource(
                            Res.string.feature_collection_sheet_no_payment_added
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = Color.Gray,
                    )
                }
            }

            if (showAdditionalDetails) {
                item {
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                    ) {

                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {

                            MifosTextFieldDropdown(
                                label = stringResource(
                                    Res.string.feature_collection_sheet_payment_type
                                ),
                                value = paymentType,
                                onValueChanged = {
                                    paymentType = it
                                },
                                onOptionSelected = { index, value ->
                                    paymentType = value
                                        // Uses the Call Back.
                                    onPaymentTypeSelected(
                                        value,
                                        filteredPaymentTypeOptions[index].id,
                                    )
                                /*
                                    selectedPaymentMode =
                                        when (value) {

                                            "Cash" -> PaymentMode.CASH
                                            "Scan QR" -> PaymentMode.SCAN_QR
                                            "UPI Pull" -> PaymentMode.UPI_PULL
                                            "Credit Card" -> PaymentMode.CREDIT_CARD
                                            "Debit Card" -> PaymentMode.DEBIT_CARD

                                            else -> PaymentMode.CASH
                                        }
*/

                                    bulkRepaymentTransactions.paymentTypeId =
                                        filteredPaymentTypeOptions[index].id
                                },
                                options = filteredPaymentTypeNames,
                                readOnly = true,
                            )

                            if (fieldVisibility.showAccountNumber) {
                                MifosOutlinedTextField(
                                    value = accountNumber,
                                    onValueChange = {
                                        accountNumber = it
                                    },
                                    label = stringResource(
                                        Res.string.feature_collection_sheet_account_number
                                    ),
                                    error = null,
                                )
                            }

                            if (fieldVisibility.showChequeNumber) {

                                MifosOutlinedTextField(
                                value = chequeNumber,
                                onValueChange = {
                                    chequeNumber = it
                                },
                                label = stringResource(
                                    Res.string.feature_collection_sheet_cheque_number
                                ),
                                error = null,
                            )
                            }

                            if (fieldVisibility.showRoutingCode) { // IFSC
                                MifosOutlinedTextField(
                                    value = routingCode,
                                    onValueChange = {
                                        routingCode = it
                                    },
                                    label = stringResource(
                                        Res.string.feature_collection_sheet_routing_code
                                    ),
                                    error = null,
                                )
                            }

                            if (fieldVisibility.showReceiptNumber) {

                                MifosOutlinedTextField(
                                    value = receiptNumber,
                                    onValueChange = {
                                        receiptNumber = it
                                    },
                                    label = stringResource(
                                        Res.string.feature_collection_sheet_receipt_number
                                    ),
                                    error = null,
                                )
                            }

                            if (fieldVisibility.showUpiReference) {

                                MifosOutlinedTextField(
                                    value = upiReference,
                                    onValueChange = {
                                        upiReference = it
                                    },
                                    label = "UPI Reference",
                                    error = null,
                                )
                            }

/*
                            MifosOutlinedTextField(
                                value = bankNumber,
                                onValueChange = {
                                    bankNumber = it
                                },
                                label = stringResource(
                                    Res.string.feature_collection_sheet_bank_number
                                ),
                                error = null,
                            )
*/

                            MifosButtonRow(
                                cancelAdditional = {
                                    addPaymentDetailsBtnVisibility = true
                                    noPaymentVisibility = true
                                    cancelAdditional()
                                },
                                saveAdditional = {

                                    val isValid = validatePaymentDetails()

                                    if (isValid) {

                                        saveAdditional()
                                        addPaymentDetailsBtnVisibility = true
                                        noPaymentVisibility = true

                                    } else {
                                        //snackBarHostState.showSnackbar(message = getString())
                                        // Show error message
                                        // Snackbar / Toast / Dialog
                                    }
                                },
                            )
                        }
                    }
                }
            }

            item {

                Spacer(modifier = Modifier.height(12.dp))

                MifosButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    onClick = {

                        onSubmitPayment()
                    },
                ) {

                    Text("Submit Payment")
                }
            }
        }
    }

}


/*
@Composable
internal fun PaymentsDetailsScreen(
    clientId: Int,
    position: Int,
    payload: IndividualCollectionSheetPayload,
    loanAndClientNameItem: LoanAndClientName,
    paymentTypeOptionList: List<String>,
    paymentTypeOptions: List<PaymentTypeOptions>,
    modifier: Modifier = Modifier,
    getClientImage: ByteArray?,
) {
    val loanCollectionSheetItem = loanAndClientNameItem.loan
    val scrollState = rememberScrollState()

    val bulkRepaymentTransactions by rememberSaveable { mutableStateOf(BulkRepaymentTransactions()) }
    var totalDues: String by rememberSaveable {
        mutableStateOf(
            loanCollectionSheetItem?.totalDue?.toString() ?: "0.0",
        )
    }
    var paymentType by rememberSaveable { mutableStateOf("") }
    val totalCharges by rememberSaveable { mutableStateOf("") }
    var accountNumber by rememberSaveable { mutableStateOf("") }
    var chequeNumber by rememberSaveable { mutableStateOf("") }
    var routingCode by rememberSaveable { mutableStateOf("") }
    var receiptNumber by rememberSaveable { mutableStateOf("") }
    var bankNumber by rememberSaveable { mutableStateOf("") }

    var showAdditionalDetails by rememberSaveable { mutableStateOf(true) }
    var noPaymentVisibility by rememberSaveable { mutableStateOf(true) }

    fun onSaveAdditionalItem(transaction: BulkRepaymentTransactions, position: Int) {
        payload.bulkRepaymentTransactions[position] = transaction
    }

    fun onShowSheetMandatoryItem(transaction: BulkRepaymentTransactions, position: Int) {
        payload.bulkRepaymentTransactions[position] = transaction
    }

    fun cancelAdditional() { // done
        val charge1: Double =
            if (totalCharges.isNotEmpty()) totalCharges.toDoubleOrNull() ?: 0.0 else 0.0
        val charge2: Double = if (totalDues.isNotEmpty()) totalDues.toDoubleOrNull() ?: 0.0 else 0.0

        bulkRepaymentTransactions.loanId = loanAndClientNameItem.loan!!.loanId
        bulkRepaymentTransactions.transactionAmount = charge1 + charge2
        showAdditionalDetails = false
        bulkRepaymentTransactions.paymentTypeId = null
        bulkRepaymentTransactions.accountNumber = null
        bulkRepaymentTransactions.checkNumber = null
        bulkRepaymentTransactions.routingCode = null
        bulkRepaymentTransactions.receiptNumber = null
        bulkRepaymentTransactions.bankNumber = null
        onSaveAdditionalItem(bulkRepaymentTransactions, position)
    }

    fun saveAdditional() {
        var isAnyDetailNull = false

        bulkRepaymentTransactions.loanId = loanAndClientNameItem.loan!!.loanId
        val charge1: Double =
            if (totalCharges.isNotEmpty()) totalCharges.toDoubleOrNull() ?: 0.0 else 0.0
        val charge2: Double = if (totalDues.isNotEmpty()) totalDues.toDoubleOrNull() ?: 0.0 else 0.0

        bulkRepaymentTransactions.transactionAmount = (charge1 + charge2)

        if (accountNumber.isNotEmpty()) {
            bulkRepaymentTransactions.accountNumber = accountNumber
        } else {
            isAnyDetailNull = true
        }

        if (chequeNumber.isNotEmpty()) {
            bulkRepaymentTransactions.checkNumber = chequeNumber
        } else {
            isAnyDetailNull = true
        }

        if (routingCode.isNotEmpty()) {
            bulkRepaymentTransactions.routingCode = routingCode
        } else {
            isAnyDetailNull = true
        }

        if (receiptNumber.isNotEmpty()) {
            bulkRepaymentTransactions.receiptNumber = receiptNumber
        } else {
            isAnyDetailNull = true
        }

        if (bankNumber.isNotEmpty()) {
            bulkRepaymentTransactions.bankNumber = bankNumber
        } else {
            isAnyDetailNull = true
        }

        if (!isAnyDetailNull) {
            noPaymentVisibility = false
        }
        onSaveAdditionalItem(bulkRepaymentTransactions, position)
        showAdditionalDetails = false
    }

    LaunchedEffect(key1 = Unit) {
        val defaultBulkRepaymentTransaction = BulkRepaymentTransactions()
        if (loanCollectionSheetItem != null) {
            defaultBulkRepaymentTransaction.loanId = loanCollectionSheetItem.loanId
            defaultBulkRepaymentTransaction.transactionAmount =
                loanCollectionSheetItem.chargesDue + loanCollectionSheetItem.totalDue
        }

        onShowSheetMandatoryItem(defaultBulkRepaymentTransaction, position)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
    ) {
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,

            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp),
                ) {
                    Text(
                        text = loanAndClientNameItem.clientName ?: "This is Tv name",
                        style = MaterialTheme.typography.titleLarge,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "${loanCollectionSheetItem?.productShortName} (#${loanCollectionSheetItem?.accountId})",
                        color = Color.DarkGray.copy(alpha = .7f),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    MifosOutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = totalDues,
                        onValueChange = { totalDues = it },
                        label = stringResource(Res.string.feature_collection_sheet_total_due),
                        error = null,
                        keyboardType = KeyboardType.Number,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(Res.string.feature_collection_sheet_total_charges) + " : " + loanCollectionSheetItem?.chargesDue,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(.3f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    MifosUserImage(
                        bitmap = getClientImage,
                        modifier = Modifier.size(100.dp),
                    )
                }
            }
        }

        MifosButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(50.dp),
            onClick = {
                showAdditionalDetails = !showAdditionalDetails
            },
        ) {
            Text(text = stringResource(Res.string.feature_collection_sheet_add_payment_detail))
        }

        if (noPaymentVisibility) {
            Text(
                text = stringResource(Res.string.feature_collection_sheet_no_payment_added),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(vertical = 16.dp),
                color = Color.Gray,
            )
        }

        if (showAdditionalDetails) {
            OutlinedCard(
                modifier = Modifier.padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    MifosTextFieldDropdown(
                        label = stringResource(Res.string.feature_collection_sheet_payment_type),
                        value = paymentType,
                        onValueChanged = { paymentType = it },
                        onOptionSelected = { index, value ->
                            paymentType = value
                            bulkRepaymentTransactions.paymentTypeId = paymentTypeOptions[index].id
                        },
                        options = paymentTypeOptionList ?: emptyList(),
                        readOnly = true,
                    )

                    MifosOutlinedTextField(
                        value = accountNumber,
                        onValueChange = { accountNumber = it },
                        label = stringResource(Res.string.feature_collection_sheet_account_number),
                        error = null,
                    )

                    MifosOutlinedTextField(
                        value = chequeNumber,
                        onValueChange = { chequeNumber = it },
                        label = stringResource(Res.string.feature_collection_sheet_cheque_number),
                        error = null,
                    )

                    MifosOutlinedTextField(
                        value = routingCode,
                        onValueChange = { routingCode = it },
                        label = stringResource(Res.string.feature_collection_sheet_routing_code),
                        error = null,
                    )

                    MifosOutlinedTextField(
                        value = receiptNumber,
                        onValueChange = { receiptNumber = it },
                        label = stringResource(Res.string.feature_collection_sheet_receipt_number),
                        error = null,
                    )

                    MifosOutlinedTextField(
                        value = bankNumber,
                        onValueChange = { bankNumber = it },
                        label = stringResource(Res.string.feature_collection_sheet_bank_number),
                        error = null,
                    )

                    MifosButtonRow(cancelAdditional = { cancelAdditional() }) {
                        saveAdditional()
                    }
                }
            }
        }
    }
}
*/


@Composable
private fun MifosButtonRow(
    cancelAdditional: () -> Unit,
    modifier: Modifier = Modifier,
    saveAdditional: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        MifosButton(
            modifier = Modifier.height(50.dp),
            onClick = { cancelAdditional() },
        ) {
            Text(text = stringResource(Res.string.feature_collection_sheet_cancel))
        }
        MifosButton(
            modifier = Modifier.height(50.dp),
            onClick = { saveAdditional() },
        ) {
            Text(text = stringResource(Res.string.feature_collection_sheet_save))
        }
    }
}

enum class PaymentMode {
    BANK_ACCOUNT,
    CHEQUE,
    CASH,
    SCAN_QR,
    UPI_PULL,
    CREDIT_CARD,
    DEBIT_CARD
}

fun getPaymentFieldVisibility(
    paymentMode: PaymentMode,
): PaymentFieldVisibility {

    return when (paymentMode) {

        PaymentMode.CASH -> {
            PaymentFieldVisibility(
                showReceiptNumber = true,
            )
        }
        PaymentMode.SCAN_QR -> {
            PaymentFieldVisibility(
                showReceiptNumber = true,
                //showAmountField = true,
            )
        }
        PaymentMode.UPI_PULL -> {
            PaymentFieldVisibility(
                showReceiptNumber = true,
                showUpiReference = true,
            )
        }

        PaymentMode.DEBIT_CARD -> {
            PaymentFieldVisibility(
                showReceiptNumber = true,
                showAccountNumber = true,
            )
        }

        PaymentMode.BANK_ACCOUNT -> {
            PaymentFieldVisibility(
                showRoutingCode = true,
                showAccountNumber = true,
            )

        }
        PaymentMode.CHEQUE -> {
            PaymentFieldVisibility(
                showReceiptNumber = true,
                showAccountNumber = true,
            )
        }

        PaymentMode.CREDIT_CARD -> {
            PaymentFieldVisibility(
                showReceiptNumber = true,
                showAccountNumber = true,
            )
        }

    }

}

@Composable
@DevicePreview
private fun PreviewPaymentDetails(modifier: Modifier = Modifier) {
    PaymentsDetailsScreen(
        //modifier = modifier,
        clientId = 0,
        position = 0,
        payload = IndividualCollectionSheetPayload(),
        loanAndClientNameItem = LoanAndClientName(id = 2, loan = null, clientName = ""),
        paymentTypeOptionList = emptyList(),
        paymentTypeOptions = emptyList(),
        validatePaymentDetails = {true},
        onPaymentTypeSelected = { _, _ -> },// fake lamda
        getClientImage = null,
        uiState = PaymentDetailsUiState(),
        modifier = Modifier,
        selectedPaymentMode = PaymentMode.CASH,
        onBackPressed = {},
        onSubmitPayment = {},
    )
}
