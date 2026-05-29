/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.loan.navigation

import com.mifos.room.entities.accounts.loans.LoanApprovalData
import com.mifos.room.entities.accounts.loans.LoanWithAssociationsEntity
import kotlinx.serialization.json.Json
import io.ktor.http.encodeURLPath
import io.ktor.http.decodeURLPart

// TODO : Migrate it to type safe while implementing this screen
sealed class LoanScreens(val route: String) {

    /*
        data object LoanApprovalScreen : LoanScreens("loan_approval_screen/{arg}") {
            // Here Route String pushed on to the Back-Stack.
            // Do NOT encode JSON in LoanScreens at all.
            fun argument(
                loanAccountNumber: Int,
                loanWithAssociations: LoanWithAssociationsEntity,
            ): String {
                val arg = LoanApprovalData(loanAccountNumber, loanWithAssociations)
                val loanApprovalDataInJson = Json.encodeToString(arg)
                        // Encoding data here, Must Decode on the destination screen.
                val json = Json.encodeToString(loanApprovalDataInJson)

                // ✅ KMP-safe replacement for Uri.encode()
                val encoded = json.encodeURLPath()
                //  return "loan_approval_screen/$loanApprovalDataInJson"
                return "loan_approval_screen/$encoded"

            }
        }
    */
        // No Complex Arguments.
    data object LoanApprovalScreen :
        LoanScreens("loan_approval_screen/{loanId}") {

        fun route(loanId: Int): String =
            "loan_approval_screen/$loanId"
    }
}
