package com.mifos.room.entities.accounts.loans.mapper
import com.mifos.core.model.objects.account.loan.Currency
import com.mifos.core.model.utils.Parcelable
import com.mifos.core.model.utils.Parcelize
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class LoanAccountDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("clientId") val clientId: Long = 0,
    @SerialName("groupId") val groupId: Long = 0,
    @SerialName("centerId") val centerId: Long = 0,
    @SerialName("accountNo") val accountNo: String? = null,
    @SerialName("externalId") val externalId: String? = null,
    @SerialName("productId") val productId: Int? = null,
    @SerialName("productName") val productName: String? = null,
    @SerialName("currency") val currency: Currency? = null,
    @SerialName("status") val status: LoanStatusDto? = null,
    @SerialName("loanType") val loanType: LoanTypeDto? = null,
    @SerialName("loanCycle") val loanCycle: Int? = null,
    @SerialName("inArrears") val inArrears: Boolean? = null,
    @SerialName("originalLoan") val originalLoan: Double? = null,  //  No Room conflict
    @SerialName("loanBalance") val loanBalance: Double? = null,    //  No Room conflict
    @SerialName("amountPaid") val amountPaid: Double? = null,      //  No Room conflict
): Parcelable

//  LoanStatusDto.kt — in model module
@Parcelize
@Serializable
data class LoanStatusDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("code") val code: String? = null,
    @SerialName("value") val value: String? = null,
    @SerialName("pendingApproval") val pendingApproval: Boolean? = null,
    @SerialName("waitingForDisbursal") val waitingForDisbursal: Boolean? = null,
    @SerialName("active") val active: Boolean? = null,
    @SerialName("closedObligationsMet") val closedObligationsMet: Boolean? = null,
    @SerialName("closedWrittenOff") val closedWrittenOff: Boolean? = null,
    @SerialName("closedRescheduled") val closedRescheduled: Boolean? = null,
    @SerialName("closed") val closed: Boolean? = null,
    @SerialName("overpaid") val overpaid: Boolean? = null,
): Parcelable

//  LoanTypeDto.kt — in model module
@Parcelize
@Serializable
data class LoanTypeDto(
    @SerialName("id") val id: Int? = null,
    @SerialName("code") val code: String? = null,
    @SerialName("value") val value: String? = null,
): Parcelable