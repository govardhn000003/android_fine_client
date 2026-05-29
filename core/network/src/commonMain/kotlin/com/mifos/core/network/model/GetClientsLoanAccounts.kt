/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.network.model

import com.mifos.core.model.objects.account.loan.Currency
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

/**
 *
 *
 * @param accountNo
 * @param externalId
 * @param id
 * @param loanCycle
 * @param loanType
 * @param productId
 * @param productName
 * @param status
 */

/*@Serializable
data class GetClientsLoanAccounts(
    val accountNo: String? = null,

    val externalId: String? = null,

    val id: Long? = null,

    val loanCycle: Int? = null,

    val loanType: GetClientsLoanAccountsType? = null,

    val productId: Long? = null,

    val productName: String? = null,

    val status: GetClientsLoanAccountsStatus? = null,
)*/

//  FIXED
@Serializable
data class GetClientsLoanAccounts(
    @SerialName("accountNo") val accountNo: String? = null,
    @SerialName("externalId") val externalId: String? = null,
    @SerialName("id") val id: Long? = null,
    @SerialName("loanCycle") val loanCycle: Int? = null,
    @SerialName("loanType") val loanType: GetClientsLoanAccountsType? = null,
    @SerialName("productId") val productId: Long? = null,
    @SerialName("productName") val productName: String? = null,
    @SerialName("status") val status: GetClientsLoanAccountsStatus? = null,
    @SerialName("originalLoan") val originalLoan: Double? = null,   //  Add
    @SerialName("loanBalance") val loanBalance: Double? = null,     //  Add
    @SerialName("amountPaid") val amountPaid: Double? = null,       //  Add
    @SerialName("inArrears") val inArrears: Boolean? = null,        //  Add
    @SerialName("currency") val currency: Currency? = null,         //  Add
)