/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.client.clientLoanAccounts

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import co.touchlab.kermit.Logger
import com.mifos.core.data.repository.ClientDetailsRepository
import com.mifos.core.data.util.NetworkMonitor
import com.mifos.core.ui.util.BaseViewModel
import com.mifos.room.entities.accounts.loans.LoanAccountEntity
import com.mifos.room.entities.accounts.loans.LoanStatusEntity
import com.mifos.room.entities.accounts.loans.LoanTypeEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClientLoanAccountsViewModel(
    savedStateHandle: SavedStateHandle,
    private val networkMonitor: NetworkMonitor,
    private val repository: ClientDetailsRepository,
) : BaseViewModel<ClientLoanAccountsState, ClientLoanAccountsEvent, ClientLoanAccountsAction>(
    initialState = ClientLoanAccountsState(),
) {
    private val route = savedStateHandle.toRoute<ClientLoanAccountsRoute>()

    override fun handleAction(action: ClientLoanAccountsAction) {
        when (action) {
            ClientLoanAccountsAction.CloseDialog -> {
                mutableStateFlow.update {
                    it.copy(dialogState = null)
                }
            }

            is ClientLoanAccountsAction.MakeRepayment -> {
                sendEvent(ClientLoanAccountsEvent.MakeRepayment(state.clientId))
            }

            ClientLoanAccountsAction.OnSearchClick -> {
                checkNetworkAndGetLoanAccounts()
            }

            ClientLoanAccountsAction.Refresh -> {
                checkNetworkAndGetLoanAccounts()
            }

            ClientLoanAccountsAction.ToggleFilter -> {
                mutableStateFlow.update {
                    it.copy(isFilterDialogOpen = !it.isFilterDialogOpen)
                }
            }

            ClientLoanAccountsAction.ToggleSearch -> {
                mutableStateFlow.update {
                    it.copy(isSearchBarActive = !it.isSearchBarActive)
                }
            }

            is ClientLoanAccountsAction.UpdateSearchValue -> {
                mutableStateFlow.update {
                    it.copy(searchText = action.query)
                }
            }

            is ClientLoanAccountsAction.ViewAccount -> sendEvent(
                ClientLoanAccountsEvent.ViewAccount(
                    action.loanId,
                ),
            )

            ClientLoanAccountsAction.NavigateBack -> {
                sendEvent(ClientLoanAccountsEvent.NavigateBack)
            }
        }
    }

    init {
        checkNetworkAndGetLoanAccounts()
    }

    private fun checkNetworkAndGetLoanAccounts() {
        viewModelScope.launch {
            val isConnected = networkMonitor.isOnline.first()
            when (isConnected) {
                true -> getLoanAccounts()
                false -> {
                    mutableStateFlow.update {
                        it.copy(dialogState = ClientLoanAccountsState.DialogState.Error("No internet connection, Try Again"))
                    }
                }
            }
        }
    }

    private fun getLoanAccounts() {
        viewModelScope.launch {
            mutableStateFlow.update {
                it.copy(isLoading = true)
            }

            try {
                // Todo modify search accordingly
                // currently only supporting searching by account no
                val loanAccounts = repository.getClientAccounts(route.clientId)
                    .loanAccounts
                    .filter { it.accountNo?.contains(state.searchText.trim()) == true }

                mutableStateFlow.update {
                    it.copy(
                        loanAccounts = loanAccounts,
                        dialogState = null,
                        isLoading = false,
                    )
                }
            } catch (e: Exception) {
                mutableStateFlow.update {
                    it.copy(
                        dialogState = ClientLoanAccountsState.DialogState.Error(
                            e.message ?: "Unknown error",
                        ),
                        isLoading = false,
                    )
                }
            }
        }
    }

/*
    private fun getLoanAccounts() {
        viewModelScope.launch {
            mutableStateFlow.update {
                it.copy(isLoading = true)
            }

            try {
                // Step 1 — Get ClientAccounts (unchanged — no repo changes needed)
                val clientAccounts = repository.getClientAccounts(route.clientId)

                // Step 2 — Apply mapper directly here in ViewModel
                // ✅ No repo changes, no LoanDao, no Room — just map the list
                val loanAccounts = clientAccounts.loanAccounts
                    .map { loan ->
                        // ✅ Re-create entity with all fields explicitly set
                        LoanAccountEntity(
                            id = loan.id,
                            clientId = route.clientId.toLong(),
                            accountNo = loan.accountNo,
                            productId = loan.productId,
                            productName = loan.productName,
                            currency = loan.currency,
                            status = loan.status?.let {
                                LoanStatusEntity(
                                    id = it.id,
                                    value = it.value,
                                    active = it.active,
                                    // ... other fields
                                )
                            },
                            loanType = loan.loanType?.let {
                                LoanTypeEntity(
                                    id = it.id,
                                    value = it.value,
                                    code = it.code,
                                )
                            },
                            loanCycle = loan.loanCycle,
                            inArrears = loan.inArrears,
                            originalLoan = loan.originalLoan,   //  explicitly set
                            loanBalance = loan.loanBalance,     //  explicitly set
                            amountPaid = loan.amountPaid,       //  explicitly set
                        )
                    }
                    .filter {
                        it.accountNo?.contains(state.searchText.trim()) == true
                    }

                Logger.d("@LoanAccounts") {
                    "Total: ${loanAccounts.size}, " +
                            "originalLoan: ${loanAccounts.firstOrNull()?.originalLoan}, " +
                            "amountPaid: ${loanAccounts.firstOrNull()?.amountPaid}, " +
                            "loanBalance: ${loanAccounts.firstOrNull()?.loanBalance}"
                }

                mutableStateFlow.update {
                    it.copy(
                        loanAccounts = loanAccounts,
                        dialogState = null,
                        isLoading = false,
                    )
                }
            } catch (e: Exception) {
                Logger.e("@LoanAccounts", e) { "Failed: ${e.message}" }
                mutableStateFlow.update {
                    it.copy(
                        dialogState = ClientLoanAccountsState.DialogState.Error(
                            e.message ?: "Unknown error",
                        ),
                        isLoading = false,
                    )
                }
            }
        }
    }
*/


}

data class ClientLoanAccountsState(
    val clientId: Int = -1,
    val isSearchBarActive: Boolean = false,
    val searchText: String = "",
    val loanAccounts: List<LoanAccountEntity> = emptyList(),
    val isFilterDialogOpen: Boolean = false,
    val dialogState: DialogState? = null,
    val isLoading: Boolean = false,
) {
    sealed interface DialogState {
        data class Error(val message: String) : DialogState
    }
}

sealed interface ClientLoanAccountsEvent {
    data object NavigateBack : ClientLoanAccountsEvent
    data class MakeRepayment(val id: Int) : ClientLoanAccountsEvent
    data class ViewAccount(val id: Int) : ClientLoanAccountsEvent
}

sealed interface ClientLoanAccountsAction {
    data object ToggleSearch : ClientLoanAccountsAction

    data object NavigateBack : ClientLoanAccountsAction
    data object ToggleFilter : ClientLoanAccountsAction
    data object Refresh : ClientLoanAccountsAction
    data object MakeRepayment : ClientLoanAccountsAction
    data class ViewAccount(val loanId: Int) : ClientLoanAccountsAction
    data class UpdateSearchValue(val query: String) : ClientLoanAccountsAction
    data object OnSearchClick : ClientLoanAccountsAction
    data object CloseDialog : ClientLoanAccountsAction
}
