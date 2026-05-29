/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
@file:OptIn(ExperimentalMaterial3Api::class)

package com.mifos.feature.loan.groupLoanAccount

import androidclient.feature.loan.generated.resources.Res
import androidclient.feature.loan.generated.resources.feature_loan_account_created_successfully
import androidclient.feature.loan.generated.resources.feature_loan_amortization
import androidclient.feature.loan.generated.resources.feature_loan_application
import androidclient.feature.loan.generated.resources.feature_loan_calculate_interest_for_exact_days_in
import androidclient.feature.loan.generated.resources.feature_loan_cancel
import androidclient.feature.loan.generated.resources.feature_loan_disbursed_date
import androidclient.feature.loan.generated.resources.feature_loan_external_id
import androidclient.feature.loan.generated.resources.feature_loan_failed_to_create_loan_account
import androidclient.feature.loan.generated.resources.feature_loan_fund
import androidclient.feature.loan.generated.resources.feature_loan_interest_calculation_period
import androidclient.feature.loan.generated.resources.feature_loan_interest_type_method
import androidclient.feature.loan.generated.resources.feature_loan_loan_terms
import androidclient.feature.loan.generated.resources.feature_loan_nominal
import androidclient.feature.loan.generated.resources.feature_loan_number_of_repayments
import androidclient.feature.loan.generated.resources.feature_loan_officer
import androidclient.feature.loan.generated.resources.feature_loan_per_month
import androidclient.feature.loan.generated.resources.feature_loan_principal
import androidclient.feature.loan.generated.resources.feature_loan_product
import androidclient.feature.loan.generated.resources.feature_loan_purpose
import androidclient.feature.loan.generated.resources.feature_loan_repaid_every
import androidclient.feature.loan.generated.resources.feature_loan_repayment_strategy
import androidclient.feature.loan.generated.resources.feature_loan_select
import androidclient.feature.loan.generated.resources.feature_loan_submission_date
import androidclient.feature.loan.generated.resources.feature_loan_submit
import androidclient.feature.loan.generated.resources.feature_loan_term
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mifos.core.common.utils.DateHelper
import com.mifos.core.designsystem.component.MifosDatePickerTextField
import com.mifos.core.designsystem.component.MifosOutlinedTextField
import com.mifos.core.designsystem.component.MifosScaffold
import com.mifos.core.designsystem.component.MifosSweetError
import com.mifos.core.designsystem.component.MifosTextFieldDropdown
import com.mifos.core.model.objects.payloads.GroupLoanPayload
import com.mifos.core.model.objects.template.loan.GroupLoanTemplate
import com.mifos.core.model.objects.template.loan.TransactionProcessingStrategyOptions
import com.mifos.core.ui.components.MifosProgressIndicator
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.ui.tooling.preview.PreviewParameter
import org.jetbrains.compose.ui.tooling.preview.PreviewParameterProvider
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@Composable
internal fun GroupLoanAccountScreen(
    onBackPressed: () -> Unit,
    viewModel: GroupLoanAccountViewModel = koinViewModel(),
) {
    val state by viewModel.groupLoanAccountUiState.collectAsStateWithLifecycle()
    val loanProducts by viewModel.loanProducts.collectAsStateWithLifecycle()
    val isTemplateLoading by viewModel.isTemplateLoading.collectAsStateWithLifecycle()

    /*
        LaunchedEffect(loanProducts) {

            if (loanProducts.isNotEmpty()) {  // This Code Triggers Multiple Times Un-necessarily.
                loanProducts[0].id?.let { viewModel.loadGroupLoansAccountTemplate(it) }
            }

        }
    */
    /*val hasLoadedTemplate = rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(loanProducts) {
        if (loanProducts.isNotEmpty() && !hasLoadedTemplate.value) {
            hasLoadedTemplate.value = true
            loanProducts[0].id?.let { viewModel.loadGroupLoansAccountTemplate(it) }
        }
    }*/

    LaunchedEffect(Unit) {
        viewModel.loadAllLoans()
    }

    GroupLoanAccountScreen(
        groupId = viewModel.groupId,
        state = state,
        isTemplateLoading = isTemplateLoading,
        onBackPressed = onBackPressed,
        loanProducts = loanProducts,
        onRetry = {
            viewModel.loadAllLoans()
        },
        onLoanProductSelected = { productId ->
            viewModel.loadGroupLoansAccountTemplate(productId)
        },
        createLoanAccount = { loansPayload ->
            viewModel.createGroupLoanAccount(loansPayload)
        },
    )
}

@Composable
internal fun GroupLoanAccountScreen(
    groupId: Int,
    state: GroupLoanAccountUiState,
    isTemplateLoading: Boolean,  // new param
    loanProducts: List<com.mifos.core.model.objects.organisations.LoanProducts>,
    onBackPressed: () -> Unit,
    onRetry: () -> Unit,
    onLoanProductSelected: (Int) -> Unit,
    createLoanAccount: (GroupLoanPayload) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    MifosScaffold(
        title = stringResource(Res.string.feature_loan_application),
        onBackPressed = onBackPressed,
        snackbarHostState = snackbarHostState,
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues),
        ) {
            when (state) {
                is GroupLoanAccountUiState.GroupLoanAccountTemplate -> {
                    GroupLoanAccountContent(
                        groupId = groupId,
                        productLoans = loanProducts,
                        isTemplateLoading = isTemplateLoading,  // pass it down
                        loanTemplate = state.groupLoanTemplate,
                        onLoanProductSelected = onLoanProductSelected,
                        createLoanAccount = createLoanAccount,
                    )
                }

                is GroupLoanAccountUiState.Error -> MifosSweetError(message = stringResource(state.message)) {
                    onRetry()
                }

                is GroupLoanAccountUiState.Loading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        MifosProgressIndicator()
                    }
                }

                is GroupLoanAccountUiState.GroupLoanAccountCreatedSuccessfully -> {
                    val message =
                        stringResource(Res.string.feature_loan_account_created_successfully)
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            message = message,
                        )
                    }
                    onBackPressed()
                }
            }
        }
    }
}

@OptIn(ExperimentalTime::class)
@Composable
private fun GroupLoanAccountContent(
    groupId: Int,
    productLoans: List<com.mifos.core.model.objects.organisations.LoanProducts>,
    loanTemplate: GroupLoanTemplate,
    isTemplateLoading: Boolean,
    onLoanProductSelected: (Int) -> Unit,
    createLoanAccount: (GroupLoanPayload) -> Unit,
) {
    var selectedLoanProduct by rememberSaveable { mutableStateOf("") }
    var selectedLoanProductId by rememberSaveable { mutableIntStateOf(0) }

    //  Place it exactly here — after the two rememberSaveable above
    var formState by remember {
        mutableStateOf(
            GroupLoanFormState(
                principal =
                    loanTemplate.principal?.toString() ?: "",

                numberOfRepayments =
                    loanTemplate.numberOfRepayments?.toString() ?: "",

                interestRatePerPeriod =
                    loanTemplate.interestRatePerPeriod?.toString() ?: "",

                repaymentEvery =
                    loanTemplate.repaymentEvery?.toString() ?: "",

                loanTermFrequency =
                    loanTemplate.termFrequency?.toString() ?: "",
            ),
        )
    }

    LaunchedEffect(productLoans) {
        if (productLoans.isNotEmpty() && selectedLoanProduct.isEmpty()) {
            selectedLoanProduct = productLoans[0].name.toString()
            selectedLoanProductId = productLoans[0].id ?: 0
        }
    }

    // Reset dependent fields when template changes
    var selectedLoanPurpose by rememberSaveable { mutableStateOf("") }
    var selectedLoanPurposeId by rememberSaveable { mutableIntStateOf(0) }
    var selectedLoanOfficer by rememberSaveable { mutableStateOf("") }
    var selectedLoanOfficerId by rememberSaveable { mutableIntStateOf(0) }
    var selectedFund by rememberSaveable { mutableStateOf("") }
    var selectedFundId by rememberSaveable { mutableIntStateOf(0) }

    var showSubmissionDatePicker by rememberSaveable { mutableStateOf(false) }
    var submissionDate by rememberSaveable {
        mutableLongStateOf(
            Clock.System.now().toEpochMilliseconds(),
        )
    }
    val submissionDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = submissionDate,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= Clock.System.now().toEpochMilliseconds()
            }
        },
    )

    var showDisbursementDatePicker by rememberSaveable { mutableStateOf(false) }
    var disbursementDate by rememberSaveable {
        mutableLongStateOf(
            Clock.System.now().toEpochMilliseconds(),
        )
    }

    val disbursementDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = disbursementDate,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis >= Clock.System.now().toEpochMilliseconds()
            }
        },
    )

    var externalId by rememberSaveable { mutableStateOf("") }
    var transactionProcessingStrategyCode1 by rememberSaveable { mutableStateOf("") }

    //var principalAmount by rememberSaveable { mutableStateOf("10000.0") }
    //var numberOfRepayment: String by rememberSaveable { mutableStateOf("10") }
    //var nominal by rememberSaveable { mutableStateOf("5.0") }

    //var repaidEvery by rememberSaveable { mutableStateOf("2") }
    //var repaidEveryType by rememberSaveable { mutableStateOf("") }
    //var repaidEveryTypeFrequency by rememberSaveable { mutableIntStateOf(0) }

    // ── Repaid Every frequency type — pre-select from template

    var repaidEveryType by rememberSaveable {
        mutableStateOf(loanTemplate.repaymentFrequencyType?.value?.toString() ?: "")
    }
    var repaidEveryTypeFrequency by rememberSaveable {
        mutableIntStateOf(loanTemplate.repaymentFrequencyType?.id ?: 0)
    }

    //var loanTerms by rememberSaveable { mutableStateOf("20") }
    //var loanTermsType by rememberSaveable { mutableStateOf("") }
    //var loanTermsTypeFrequency by rememberSaveable { mutableIntStateOf(0) }

    // ── Loan Terms frequency type — pre-select from template
    /* var loanTerms by rememberSaveable  {
         mutableStateOf(loanTemplate.termFrequency?.toString() ?: "20")
     }*/
    var loanTermsType by rememberSaveable {
        mutableStateOf(loanTemplate.termPeriodFrequencyType?.value?.toString() ?: "")
    }
    var loanTermsTypeFrequency by rememberSaveable {
        mutableIntStateOf(loanTemplate.termPeriodFrequencyType?.id ?: 0)
    }

    //var selectedAmortization by rememberSaveable { mutableStateOf("") }
    //var selectedAmortizationId by rememberSaveable { mutableIntStateOf(0) }
    // ── Amortization — pre-select from template
    var selectedAmortization by rememberSaveable {
        mutableStateOf(loanTemplate.amortizationType?.value?.toString() ?: "")
    }
    var selectedAmortizationId by rememberSaveable {
        mutableIntStateOf(loanTemplate.amortizationType?.id ?: 0)
    }
    //var selectedInterestCalculationPeriod by rememberSaveable { mutableStateOf("") }
    //var selectedInterestCalculationPeriodId by rememberSaveable { mutableIntStateOf(0) }
    // ── Interest Calculation Period — pre-select from template
    var selectedInterestCalculationPeriod by rememberSaveable {
        mutableStateOf(loanTemplate.interestCalculationPeriodType?.value?.toString() ?: "")
    }
    var selectedInterestCalculationPeriodId by rememberSaveable {
        mutableIntStateOf(loanTemplate.interestCalculationPeriodType?.id ?: 0)
    }

    //var selectedRepaymentStrategy by rememberSaveable { mutableStateOf("") }
    //var selectedRepaymentStrategyId by rememberSaveable { mutableIntStateOf(1) }  // 0
    // ── Repayment Strategy — pre-select from template
    var selectedRepaymentStrategy by rememberSaveable {
        mutableStateOf(
            loanTemplate.transactionProcessingStrategyOptions?.get(0)?.name?.toString() ?: "",
        )
    }
    var selectedRepaymentStrategyId by rememberSaveable {
        mutableIntStateOf(loanTemplate.transactionProcessingStrategyId ?: 1)
    }

    // ── Interest Type Method — pre-select from template
    var selectedInterestTypeMethod by rememberSaveable {
        mutableStateOf(loanTemplate.interestType?.value?.toString() ?: "")
    }
    var selectedInterestTypeMethodId by rememberSaveable {
        mutableIntStateOf(loanTemplate.interestType?.id ?: 0)
    }

    //var selectedCalculateExactDaysIn by rememberSaveable { mutableStateOf(false) }
    // ── Checkbox — sync from template
    var selectedCalculateExactDaysIn by rememberSaveable {
        mutableStateOf(loanTemplate.isInterestRecalculationEnabled ?: false)
    }

    // At this point loanTemplate is guaranteed to be the fresh data
    // ── THIS is the correct place to sync template values ──
    // loanTemplate is the key: fires ONLY after the new template has arrived
    LaunchedEffect(loanTemplate) {

        formState = formState.copy(

            principal =
                loanTemplate.principal?.toString() ?: "",

            numberOfRepayments =
                loanTemplate.numberOfRepayments?.toString() ?: "",

            interestRatePerPeriod =
                loanTemplate.interestRatePerPeriod?.toString() ?: "",

            repaymentEvery =
                loanTemplate.repaymentEvery?.toString() ?: "",

            loanTermFrequency =
                loanTemplate.termFrequency?.toString() ?: "",
        )
    }

    if (showSubmissionDatePicker) {
        DatePickerDialog(
            onDismissRequest = {
                showSubmissionDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSubmissionDatePicker = false
                        submissionDatePickerState.selectedDateMillis?.let {
                            submissionDate = it
                        }
                    },
                ) { Text(stringResource(Res.string.feature_loan_select)) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSubmissionDatePicker = false
                    },
                ) { Text(stringResource(Res.string.feature_loan_cancel)) }
            },
        ) {
            DatePicker(state = submissionDatePickerState)
        }
    }

    if (showDisbursementDatePicker) {
        DatePickerDialog(
            onDismissRequest = {
                showDisbursementDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDisbursementDatePicker = false
                        disbursementDatePickerState.selectedDateMillis?.let {
                            disbursementDate = it
                        }
                    },
                ) { Text(stringResource(Res.string.feature_loan_select)) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showSubmissionDatePicker = false
                    },
                ) { Text(stringResource(Res.string.feature_loan_cancel)) }
            },
        ) {
            DatePicker(state = disbursementDatePickerState)
        }
    }

    //Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState())
            .padding(start = 12.dp, end = 12.dp),
    ) {

        MifosTextFieldDropdown(
            value = selectedLoanProduct,
            onValueChanged = { selectedLoanProduct = it },
            onOptionSelected = { index, value ->
                selectedLoanProduct = value
                productLoans[index].id?.let {
                    selectedLoanProductId = it
                    onLoanProductSelected(it)
                }
            },
            label = stringResource(Res.string.feature_loan_product),
            options = productLoans.map { it.name.toString() },
            readOnly = true,
        )
        // Loading Setup
        AnimatedVisibility(
            visible = isTemplateLoading,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
                /*modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp,top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,*/
            ) {

                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )

                /*
                                    Text(
                                        text = "Updating template...",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                */
            }
        }

        loanTemplate.loanPurposeOptions?.let { loanPurposeOptions ->
            MifosTextFieldDropdown(
                value = selectedLoanPurpose,
                onValueChanged = { selectedLoanPurpose = it },
                onOptionSelected = { index, value ->
                    selectedLoanPurpose = value
                    loanPurposeOptions[index].id?.let {
                        selectedLoanPurposeId = it
                    }
                },
                label = stringResource(Res.string.feature_loan_purpose),
                options = loanPurposeOptions.map { it.name.toString() },
                readOnly = true,
            )
        }

        loanTemplate.loanOfficerOptions?.let { loanOfficerOptions ->
            MifosTextFieldDropdown(
                value = selectedLoanOfficer,
                onValueChanged = { selectedLoanOfficer = it },
                onOptionSelected = { index, value ->
                    selectedLoanOfficer = value
                    loanOfficerOptions[index].id?.let {
                        selectedLoanOfficerId = it
                    }
                },
                label = stringResource(Res.string.feature_loan_officer),
                options = loanOfficerOptions.map { it.displayName.toString() },
                readOnly = true,
            )
        }

        loanTemplate.fundOptions?.let { fundOptions ->
            MifosTextFieldDropdown(
                value = selectedFund,
                onValueChanged = { selectedFund = it },
                onOptionSelected = { index, value ->
                    selectedFund = value
                    fundOptions[index].id?.let {
                        selectedFundId = it
                    }
                },
                label = stringResource(Res.string.feature_loan_fund),
                options = fundOptions.map { it.name.toString() },
                readOnly = true,
            )
        }

        MifosDatePickerTextField(
            value = DateHelper.getDateAsStringFromLong(
                submissionDate,
            ),
            label = stringResource(Res.string.feature_loan_submission_date),
            openDatePicker = {
                showSubmissionDatePicker = true
            },
        )

        MifosDatePickerTextField(
            value = DateHelper.getDateAsStringFromLong(
                disbursementDate,
            ),
            label = stringResource(Res.string.feature_loan_disbursed_date),
            openDatePicker = {
                showDisbursementDatePicker = true
            },
        )

        MifosOutlinedTextField(
            value = externalId,
            label = stringResource(Res.string.feature_loan_external_id),
            onValueChange = {
                externalId = it
            },
            error = null,
            keyboardType = KeyboardType.Text,
        )

        MifosOutlinedTextField(
            value = formState.principal,
            label = stringResource(Res.string.feature_loan_principal),
            onValueChange = {
                formState = formState.copy(
                    principal = it,
                )
                //principalAmount = it
            },
            error = null,
            keyboardType = KeyboardType.Number,
        )

        MifosOutlinedTextField(
            value = formState.numberOfRepayments,
            label = stringResource(Res.string.feature_loan_number_of_repayments),
            onValueChange = {
                formState = formState.copy(
                    numberOfRepayments = it,
                )
                //numberOfRepayment = it
            },
            error = null,
            keyboardType = KeyboardType.Number,
        )
        // Interest rate per period
        Row(verticalAlignment = Alignment.CenterVertically) {
            MifosOutlinedTextField(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp),
                value = formState.interestRatePerPeriod,
                label = stringResource(Res.string.feature_loan_nominal),
                onValueChange = {
                    formState = formState.copy(
                        interestRatePerPeriod = it,
                    )
                    //nominal = it
                },
                error = null,
                keyboardType = KeyboardType.Number,
            )
            Text(
                modifier = Modifier.padding(16.dp),
                text = stringResource(Res.string.feature_loan_per_month),
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            MifosOutlinedTextField(
                modifier = Modifier
                    .weight(2f)
                    .padding(start = 16.dp),
                value = formState.repaymentEvery,
                label = stringResource(Res.string.feature_loan_repaid_every),
                onValueChange = {
                    formState = formState.copy(
                        repaymentEvery = it,
                    )
                    //repaidEvery = it
                },
                error = null,
                keyboardType = KeyboardType.Number,
            )

            loanTemplate.repaymentFrequencyDaysOfWeekTypeOptions?.let { repaymentFrequencyDaysOfWeekTypeOptions ->
                MifosTextFieldDropdown(
                    modifier = Modifier
                        .width(164.dp)
                        .padding(start = 8.dp, end = 16.dp),
                    value = repaidEveryType,
                    onValueChanged = { repaidEveryType = it },
                    onOptionSelected = { index, value ->
                        repaidEveryType = value
                        repaymentFrequencyDaysOfWeekTypeOptions[index].id?.let {
                            repaidEveryTypeFrequency = it
                        }
                    },
                    label = stringResource(Res.string.feature_loan_term),
                    options = repaymentFrequencyDaysOfWeekTypeOptions.map { it.value.toString() },
                    readOnly = true,
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            MifosOutlinedTextField(
                modifier = Modifier
                    .weight(2f)
                    .padding(start = 16.dp),
                value = formState.loanTermFrequency,
                label = stringResource(Res.string.feature_loan_loan_terms),
                onValueChange = {
                    formState = formState.copy(
                        loanTermFrequency = it,
                    )
                    //loanTerms = it
                },
                error = null,
                keyboardType = KeyboardType.Number,
            )

            loanTemplate.termFrequencyTypeOptions?.let { termFrequencyTypeOptions ->
                MifosTextFieldDropdown(
                    modifier = Modifier
                        .width(164.dp)
                        .padding(start = 8.dp, end = 16.dp),
                    value = loanTermsType,
                    onValueChanged = { loanTermsType = it },
                    onOptionSelected = { index, value ->
                        loanTermsType = value
                        termFrequencyTypeOptions[index].id?.let {
                            loanTermsTypeFrequency = it
                        }
                    },
                    label = stringResource(Res.string.feature_loan_term),
                    options = termFrequencyTypeOptions.map { it.value.toString() },
                    readOnly = true,
                )
            }
        }

        loanTemplate.amortizationTypeOptions?.let { amortizationTypeOptions ->
            MifosTextFieldDropdown(
                value = selectedAmortization,
                onValueChanged = { selectedAmortization = it },
                onOptionSelected = { index, value ->
                    selectedAmortization = value
                    amortizationTypeOptions[index].id?.let {
                        selectedAmortizationId = it
                    }
                },
                label = stringResource(Res.string.feature_loan_amortization),
                options = amortizationTypeOptions.map { it.value.toString() },
                readOnly = true,
            )
        }

        loanTemplate.interestCalculationPeriodTypeOptions?.let { interestCalculationPeriodTypeOptions ->
            MifosTextFieldDropdown(
                value = selectedInterestCalculationPeriod,
                onValueChanged = { selectedInterestCalculationPeriod = it },
                onOptionSelected = { index, value ->
                    selectedInterestCalculationPeriod = value
                    interestCalculationPeriodTypeOptions[index].id?.let {
                        selectedInterestCalculationPeriodId = it
                    }
                },
                label = stringResource(Res.string.feature_loan_interest_calculation_period),
                options = interestCalculationPeriodTypeOptions.map { it.value.toString() },
                readOnly = true,
            )
        }

        loanTemplate.transactionProcessingStrategyOptions?.let { transactionProcessingStrategyOptions ->
            MifosTextFieldDropdown(
                value = selectedRepaymentStrategy,
                onValueChanged = { selectedRepaymentStrategy = it },
                onOptionSelected = { index, value ->
                    selectedRepaymentStrategy = value
                    transactionProcessingStrategyOptions[index].id?.let {
                        selectedRepaymentStrategyId = it
                    }
                },
                label = stringResource(Res.string.feature_loan_repayment_strategy),
                options = transactionProcessingStrategyOptions.map { it.name.toString() },
                readOnly = true,
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = selectedCalculateExactDaysIn,
                onCheckedChange = {
                    selectedCalculateExactDaysIn = selectedCalculateExactDaysIn.not()
                },
            )
            Text(text = stringResource(Res.string.feature_loan_calculate_interest_for_exact_days_in))
        }

        loanTemplate.interestTypeOptions?.let { interestTypeOptions ->
            MifosTextFieldDropdown(
                value = selectedInterestTypeMethod,
                onValueChanged = { selectedInterestTypeMethod = it },
                onOptionSelected = { index, value ->
                    selectedInterestTypeMethod = value
                    interestTypeOptions[index].id?.let {
                        selectedInterestTypeMethodId = it
                    }
                },
                label = stringResource(Res.string.feature_loan_interest_type_method),
                options = interestTypeOptions.map { it.value.toString() },
                readOnly = true,
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                val loadPayload = GroupLoanPayload().apply {
                    //isAllowPartialPeriodInterestCalcualtion = selectedCalculateExactDaysIn
                    amortizationType = selectedAmortizationId
                    this.groupId = groupId
                    dateFormat = "dd MMMM yyyy"
                    expectedDisbursementDate =
                        DateHelper.getDateFormatWithSpaceFromLong(
                            disbursementDate,
                        )
                    interestCalculationPeriodType = selectedInterestCalculationPeriodId
                    loanType = "group" //individual
                    locale = "en"
                    numberOfRepayments = formState.numberOfRepayments.toIntOrNull() ?: 0
                    principal = formState.principal.toDoubleOrNull() ?: 0.0
                    productId = selectedLoanProductId
                    repaymentEvery = formState.repaymentEvery.toIntOrNull() ?: 0
                    submittedOnDate =
                        DateHelper.getDateFormatWithSpaceFromLong(submissionDate)
                    loanPurposeId = selectedLoanPurposeId
                    loanTermFrequency =
                        formState.loanTermFrequency.toIntOrNull() ?: 0//loanTerms.toInt()
                    loanTermFrequencyType = loanTermsTypeFrequency
                    //repaymentFrequencyType = loanTermsTypeFrequency
                    repaymentFrequencyDayOfWeekType = repaidEveryTypeFrequency
                    //repaymentFrequencyNthDayType = repaidEveryTypeFrequency
                    //transactionProcessingStrategyId = selectedRepaymentStrategyId
                    interestType = selectedInterestTypeMethodId
                    interestRatePerPeriod =
                        formState.interestRatePerPeriod.toDoubleOrNull() ?: 0.0 //nominal.toDouble()
                    //  FIX: use repaidEveryTypeFrequency NOT loanTermsTypeFrequency
                    repaymentFrequencyType = repaidEveryTypeFrequency
                    //  FIX: read strategy code from template, not hardcoded
                    transactionProcessingStrategyCode =
                        loanTemplate.transactionProcessingStrategyCode.toString()
                }

                createLoanAccount(loadPayload)
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(44.dp)
                .padding(start = 16.dp, end = 16.dp),
            contentPadding = PaddingValues(),
        ) {
            Text(text = stringResource(Res.string.feature_loan_submit), fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

    }

    // Overlay loader — shown on top of form during template reload
    // Does NOT destroy the composable, so selectedLoanProduct stays intact
    /*
            if (isTemplateLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center,
                ) {
                    MifosProgressIndicator()
                }
            }
    }*/
}

private class GroupLoanAccountUiStateProvider : PreviewParameterProvider<GroupLoanAccountUiState> {

    override val values: Sequence<GroupLoanAccountUiState>
        get() = sequenceOf(
            GroupLoanAccountUiState.Error(Res.string.feature_loan_failed_to_create_loan_account),
            GroupLoanAccountUiState.Loading,
            GroupLoanAccountUiState.GroupLoanAccountCreatedSuccessfully,
        )
}

@Preview
@Composable
private fun GroupLoanAccountScreenPreview(
    @PreviewParameter(GroupLoanAccountUiStateProvider::class) state: GroupLoanAccountUiState,
) {
    GroupLoanAccountScreen(
        groupId = 0,
        state = state,
        isTemplateLoading = false,  // new param
        loanProducts = emptyList(),
        onBackPressed = {},
        onRetry = {},
        onLoanProductSelected = {},
        createLoanAccount = {},
    )
}
