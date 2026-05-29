package com.mifos.room.mapper.loans

import com.mifos.room.entities.accounts.loans.LoanAccountEntity
import com.mifos.room.entities.accounts.loans.LoanStatusEntity
import com.mifos.room.entities.accounts.loans.LoanTypeEntity
import com.mifos.room.entities.accounts.loans.mapper.LoanAccountDto
import com.mifos.room.entities.accounts.loans.mapper.LoanStatusDto
import com.mifos.room.entities.accounts.loans.mapper.LoanTypeDto

object LoanAccountMapper {

    //  Main mapper
        fun LoanAccountDto.toEntity(clientId: Long): LoanAccountEntity {
        return LoanAccountEntity(
            id = this.id,
            clientId = clientId,
            accountNo = this.accountNo,
            productId = this.productId,
            productName = this.productName,
            currency = this.currency,
            status = this.status?.toEntity(),     //  nested mapper
            loanType = this.loanType?.toEntity(), //  nested mapper
            loanCycle = this.loanCycle,
            inArrears = this.inArrears,
            originalLoan = this.originalLoan,     //  correctly mapped
            loanBalance = this.loanBalance,       //  correctly mapped
            amountPaid = this.amountPaid,         //  correctly mapped
        )
    }

    // Nested mapper for status
    fun LoanStatusDto.toEntity(): LoanStatusEntity {
        return LoanStatusEntity(
            id = this.id,
            code = this.code,
            value = this.value,
            pendingApproval = this.pendingApproval,
            waitingForDisbursal = this.waitingForDisbursal,
            active = this.active,
            closedObligationsMet = this.closedObligationsMet,
            closedWrittenOff = this.closedWrittenOff,
            closedRescheduled = this.closedRescheduled,
            closed = this.closed,
            overpaid = this.overpaid,
        )
    }
    //  Nested mapper for loanType
    fun LoanTypeDto.toEntity(): LoanTypeEntity {
        return LoanTypeEntity(
            id = this.id,
            code = this.code,
            value = this.value,
        )
    }

    // ✅ Reverse mapper — LoanAccountEntity → LoanAccountDto
    fun LoanAccountEntity.toDto(): LoanAccountDto {
        return LoanAccountDto(
            id = this.id,
            accountNo = this.accountNo,
            productId = this.productId,
            productName = this.productName,
            currency = this.currency,
            status = this.status?.toDto(),      // ✅ nested reverse mapper
            loanType = this.loanType?.toDto(),  // ✅ nested reverse mapper
            loanCycle = this.loanCycle,
            inArrears = this.inArrears,
            originalLoan = this.originalLoan,
            loanBalance = this.loanBalance,
            amountPaid = this.amountPaid,
        )
    }

    // ✅ Reverse mapper — LoanStatusEntity → LoanStatusDto
    fun LoanStatusEntity.toDto(): LoanStatusDto {
        return LoanStatusDto(
            id = this.id,
            code = this.code,
            value = this.value,
            pendingApproval = this.pendingApproval,
            waitingForDisbursal = this.waitingForDisbursal,
            active = this.active,
            closedObligationsMet = this.closedObligationsMet,
            closedWrittenOff = this.closedWrittenOff,
            closedRescheduled = this.closedRescheduled,
            closed = this.closed,
            overpaid = this.overpaid,
        )
    }

    // ✅ Reverse mapper — LoanTypeEntity → LoanTypeDto
    fun LoanTypeEntity.toDto(): LoanTypeDto {
        return LoanTypeDto(
            id = this.id,
            code = this.code,
            value = this.value,
        )
    }

}