package com.mifos.core.common.utils

    /* UI State Mapping. Based on Payment Type selected. */

data class PaymentFieldVisibility(
    val showAccountNumber: Boolean = false,
    val showChequeNumber: Boolean = false,
    val showRoutingCode: Boolean = false,
    val showReceiptNumber: Boolean = false,
    val showTransferredAmount: Boolean = false,
    val showUpiReference: Boolean = false,
)