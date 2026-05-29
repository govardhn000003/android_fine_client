/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.data.repositoryImp

import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.asDataStateFlow
import com.mifos.core.data.repository.LoanAccountApprovalRepository
import com.mifos.core.model.objects.account.loan.LoanApproval
import com.mifos.core.network.DataManager
import com.mifos.core.network.GenericResponse
import com.mifos.room.entities.accounts.loans.LoanWithAssociationsEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Created by Aditya Gupta on 10/08/23.
 */
class LoanAccountApprovalRepositoryImp(
    private val dataManager: DataManager,
) : LoanAccountApprovalRepository {

    /*override fun approveLoan(
        loanId: Int,
        loanApproval: LoanApproval?,
    ): Flow<DataState<GenericResponse>> {
        return dataManager.approveLoan(loanId, loanApproval)
            .asDataStateFlow()
    }*/

    override fun approveLoan(
        loanId: Int,
        loanApproval: LoanApproval?,
    ): Flow<DataState<GenericResponse>> = flow {
        emit(DataState.Loading)
        try {
            val response = dataManager.approveLoan(loanId, loanApproval)
            emit(DataState.Success(response))
        } catch (e: Exception) {
            emit(DataState.Error(e))
        }
    }

    override fun getLoanById(loanId: Int): Flow<DataState<LoanWithAssociationsEntity?>> {
        return dataManager.getLoanById(loanId)
            .asDataStateFlow()
    }
}
