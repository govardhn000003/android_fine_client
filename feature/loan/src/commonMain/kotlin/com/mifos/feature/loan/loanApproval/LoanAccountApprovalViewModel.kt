/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.loan.loanApproval

import androidclient.feature.loan.generated.resources.Res
import androidclient.feature.loan.generated.resources.feature_loan_unknown_error_occured
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mifos.core.common.utils.DataState
import com.mifos.core.data.repository.LoanAccountApprovalRepository
import com.mifos.core.model.objects.account.loan.LoanApproval
import com.mifos.room.entities.accounts.loans.LoanApprovalData
import com.mifos.room.entities.accounts.loans.LoanWithAssociationsEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.getString
import co.touchlab.kermit.Logger

class LoanAccountApprovalViewModel(
    private val repository: LoanAccountApprovalRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val loanId: Int = savedStateHandle["loanId"] ?: error("loanId missing")

    private val _loanAccountApprovalUiState =
        MutableStateFlow<LoanAccountApprovalUiState>(LoanAccountApprovalUiState.Initial)
    val loanAccountApprovalUiState: StateFlow<LoanAccountApprovalUiState>
        get() = _loanAccountApprovalUiState

    private val _loanWithAssociations = MutableStateFlow<LoanWithAssociationsEntity?>(null)
    val loanWithAssociations: StateFlow<LoanWithAssociationsEntity?> = _loanWithAssociations

    init {
        loadLoanDetails()
    }

    private fun loadLoanDetails() {
        viewModelScope.launch {
            repository.getLoanById(loanId).collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        //  Only show progress if approve is not already running
                        if (_loanAccountApprovalUiState.value !is LoanAccountApprovalUiState.ShowProgressbar) {
                            _loanAccountApprovalUiState.value =
                                LoanAccountApprovalUiState.ShowProgressbar
                        }
                    }

                    is DataState.Success -> {
                        _loanWithAssociations.value = dataState.data
                        _loanAccountApprovalUiState.value = LoanAccountApprovalUiState.Initial
                    }

                    is DataState.Error -> {
                        //  FIX — log the actual error, not generic string

                        _loanAccountApprovalUiState.value =
                            LoanAccountApprovalUiState.ShowLoanApproveFailed(
                                dataState.exception?.message
                                    ?: getString(Res.string.feature_loan_unknown_error_occured)
                            )
                    }
                }
            }
        }
    }

    fun approveLoan(loanApproval: LoanApproval?) {
        viewModelScope.launch {
            repository.approveLoan(loanId, loanApproval).collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        _loanAccountApprovalUiState.value =
                            LoanAccountApprovalUiState.ShowProgressbar
                    }

                    is DataState.Success -> {
                        Logger.d("@ApproveLoan") {
                            "Approve success: ${dataState.data}"
                        }
                        _loanAccountApprovalUiState.value =
                            LoanAccountApprovalUiState.ShowLoanApproveSuccessfully(dataState.data)
                    }

                    is DataState.Error -> {
                        //  FIX — capture and log the REAL error message from Fineract
                        val errorMessage = dataState.exception?.message
                            ?: getString(Res.string.feature_loan_unknown_error_occured)

                        Logger.e(
                            "@ApproveLoan",
                            dataState.exception
                        ){ "Approve failed: $errorMessage" }
                        _loanAccountApprovalUiState.value =
                            LoanAccountApprovalUiState.ShowLoanApproveFailed(errorMessage)
                    }
                }
            }
        }
    }
}

/*
class LoanAccountApprovalViewModel(
    private val repository: LoanAccountApprovalRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    //private val arg = savedStateHandle.getStateFlow(key = "arg", initialValue = "")
    //  THIS LINE BELONGS HERE.
    val loanId: Int =
        savedStateHandle["loanId"]
            ?: error("loanId missing")
    //private val loanAccountData: LoanApprovalData = Json.decodeFromString<LoanApprovalData>(arg.value)

    private val _loanAccountApprovalUiState =
        MutableStateFlow<LoanAccountApprovalUiState>(
            LoanAccountApprovalUiState.Initial
        )
    val loanAccountApprovalUiState: StateFlow<LoanAccountApprovalUiState>
        get() = _loanAccountApprovalUiState

    // Loan data loaded using loanId
    */
/*var loanWithAssociations: LoanWithAssociationsEntity? = null
        private set*//*

    private val _loanWithAssociations =
        MutableStateFlow<LoanWithAssociationsEntity?>(null)

    val loanWithAssociations: StateFlow<LoanWithAssociationsEntity?> =
        _loanWithAssociations

    init {
        loadLoanDetails()
    }

    private fun loadLoanDetails() {
        viewModelScope.launch {
            repository.getLoanById(loanId).collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        _loanAccountApprovalUiState.value =
                            LoanAccountApprovalUiState.ShowProgressbar
                    }

                    is DataState.Success -> {
                        _loanWithAssociations.value = dataState.data
                        _loanAccountApprovalUiState.value =
                            LoanAccountApprovalUiState.Initial
                    }

                    is DataState.Error -> {
                        _loanAccountApprovalUiState.value =
                            LoanAccountApprovalUiState.ShowLoanApproveFailed(
                                getString(Res.string.feature_loan_unknown_error_occured)
                            )
                    }
                }
            }
        }
    }
    fun approveLoan(loanApproval: com.mifos.core.model.objects.account.loan.LoanApproval?) {
        viewModelScope.launch {
            repository.approveLoan(loanId, loanApproval).collect { dataState ->
                when (dataState) {
                    is DataState.Loading -> {
                        _loanAccountApprovalUiState.value =
                            LoanAccountApprovalUiState.ShowProgressbar
                    }

                    is DataState.Success -> {
                        val response = dataState.data
                        _loanAccountApprovalUiState.value =
                            LoanAccountApprovalUiState.ShowLoanApproveSuccessfully(response)
                    }

                    is DataState.Error -> {
                        _loanAccountApprovalUiState.value =
                            LoanAccountApprovalUiState.ShowLoanApproveFailed(
                                getString(Res.string.feature_loan_unknown_error_occured),
                            )
                    }
                }
            }
        }
    }
}
*/
