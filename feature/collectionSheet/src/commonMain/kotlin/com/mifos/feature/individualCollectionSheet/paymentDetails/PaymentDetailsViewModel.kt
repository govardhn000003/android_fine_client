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

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.mifos.core.common.utils.Constants
import com.mifos.core.common.utils.DataState
import com.mifos.core.data.repository.ClientDetailsRepository
import com.mifos.core.ui.util.imageToByteArray
import com.mifos.feature.individualCollectionSheet.navigation.PaymentDetailsArgs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class PaymentDetailsViewModel(
    private val clientDetailsRepo: ClientDetailsRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val argsJson = savedStateHandle.get<String>(Constants.PAYMENT_DETAILS_ARGS).orEmpty()
    private val args = Json.decodeFromString<PaymentDetailsArgs>(argsJson)

    private var _profileImage = MutableStateFlow<ByteArray?>(null)
    val profileImage = _profileImage.asStateFlow()

    // Logger.d("@@@", Throwable("login: ${result.data}"))
    var clientId = args.clientId
    val position = args.position
    val individualCollectionSheetPayload = args.individualCollectionSheetPayload
    val paymentTypeOptionsName = args.paymentTypeOptionsName
    val loanAndClientName = args.loanAndClientName
    val paymentTypeOptions = args.paymentTypeOptions

    private val _uiState =
        MutableStateFlow(PaymentDetailsUiState())

    val uiState =
        _uiState.asStateFlow()  // This will be Useful instead of 15 "remember-saveable" statements.

    private val _selectedPaymentMode =
        MutableStateFlow(PaymentMode.CASH)

    val selectedPaymentMode =
        _selectedPaymentMode.asStateFlow()


    init {
        viewModelScope.launch {
            getUserProfile()
            Logger.d("@@@", Throwable("Clid: ${args.clientId}"))

            Logger.d("@@@", Throwable("PaymentType: $paymentTypeOptions"))
        }
    }


    suspend fun getUserProfile() {
        clientDetailsRepo.getImage(clientId).collect { result ->
            when (result) {
                is DataState.Error -> {}
                DataState.Loading -> {}
                is DataState.Success -> {
                    _profileImage.value = imageToByteArray(result.data)
                }
            }
        }
    }

    fun onPaymentTypeSelected(
        value: String,
        paymentTypeId: Int,
    ) {
        val mode =
            when (value) {

                "Cash" -> PaymentMode.CASH

                "Scan QR" -> PaymentMode.SCAN_QR

                "UPI Pull" -> PaymentMode.UPI_PULL

                "Credit Card" -> PaymentMode.CREDIT_CARD

                "Debit Card" -> PaymentMode.DEBIT_CARD

                "Bank Account" -> PaymentMode.BANK_ACCOUNT

                else -> PaymentMode.CASH
            }

        _selectedPaymentMode.value = mode

        _uiState.update {
            it.copy(
                paymentType = value,
            )
        }
    }

    fun validatePaymentDetails(): Boolean {

        val state = _uiState.value

        return when (_selectedPaymentMode.value) {

            PaymentMode.CASH -> {
                state.receiptNumber.isNotBlank()
            }

            PaymentMode.SCAN_QR -> {
                state.receiptNumber.isNotBlank() &&
                        state.transferredAmount.isNotBlank()
            }

            PaymentMode.UPI_PULL -> {
                state.receiptNumber.isNotBlank() &&
                        state.upiReference.isNotBlank()
            }

            PaymentMode.CREDIT_CARD -> {

                state.accountNumber.isNotBlank() && state.receiptNumber.isNotBlank()
            }

            PaymentMode.DEBIT_CARD -> {

                state.accountNumber.isNotBlank() &&
                        state.receiptNumber.isNotBlank()
            }

            PaymentMode.BANK_ACCOUNT -> state.accountNumber.isNotBlank() && state.routingCode.isNotBlank()
            PaymentMode.CHEQUE -> state.receiptNumber.isNotBlank()
        }
    }


    fun updateAccountNumber(value: String) {

        _uiState.update {
            it.copy(
                accountNumber = value,
            )
        }
    }

    fun updateReceiptNumber(value: String) {

        _uiState.update {
            it.copy(
                receiptNumber = value,
            )
        }
    }

    fun updateUPI(value: String) {

        _uiState.update {
            it.copy(
                upiReference = value,
            )
        }
    }


}

data class PaymentDetailsUiState(

    val paymentType: String = "",

    val accountNumber: String = "",

    val chequeNumber: String = "",

    val routingCode: String = "",

    val receiptNumber: String = "",

    val bankNumber: String = "",

    val transferredAmount: String = "",

    val upiReference: String = "",

    val showAdditionalDetails: Boolean = false,

    val isPaymentSaved: Boolean = false,

    val isLoading: Boolean = false,

    val error: String? = null,
)

