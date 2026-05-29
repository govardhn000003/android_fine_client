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

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.mifos.core.common.utils.Constants
import com.mifos.feature.loan.loanAccountSummary.loanAccountSummary
import com.mifos.feature.loan.loanApproval.LoanAccountApprovalScreen
import com.mifos.feature.loan.loanCharge.loanChargeScreen
import com.mifos.feature.loan.loanCharge.navigateToLoanChargesScreen
import com.mifos.feature.loan.loanDisbursement.loanDisbursementScreen
import com.mifos.feature.loan.loanDisbursement.navigateToLoanDisbursementScreen
import com.mifos.feature.loan.loanRepayment.loanRepaymentScreen
import com.mifos.feature.loan.loanRepayment.navigateToLoanRepaymentScreen
import com.mifos.feature.loan.loanRepaymentSchedule.loanRepaymentSchedule
import com.mifos.feature.loan.loanRepaymentSchedule.navigateToLoanRepaymentScheduleScreen
import com.mifos.feature.loan.loanTransaction.loanTransactionScreen
import com.mifos.feature.loan.loanTransaction.navigateToLoanTransactionScreen
import com.mifos.feature.loan.newLoanAccount.newLoanAccountDestination
import com.mifos.room.entities.accounts.loans.LoanApprovalData
import com.mifos.room.entities.accounts.loans.LoanWithAssociationsEntity
import io.ktor.http.decodeURLPart
import kotlinx.serialization.json.Json

fun NavGraphBuilder.loanDestination(
    navController: NavController,
    onDocumentsClicked: (Int, String) -> Unit,
    onMoreInfoClicked: (String, Int) -> Unit
) {
     // Registers the LoanAccountSummary in the Nav-Graph.
        // Connects the UI-Events to the Navigation Actions.
    // Here, we are passing Navigation Lamda's Instead of Navigation Directly.(L.A.summary don't know about Navigation.)

    loanAccountSummary(
        onBackPressed = navController::popBackStack,
        onMoreInfoClicked = onMoreInfoClicked,
        onTransactionsClicked = navController::navigateToLoanTransactionScreen,
        onRepaymentScheduleClicked = navController::navigateToLoanRepaymentScheduleScreen,
        onDocumentsClicked = { onDocumentsClicked(it, Constants.ENTITY_TYPE_LOANS) },
        onChargesClicked = navController::navigateToLoanChargesScreen,
        approveLoan = navController::navigateToLoanApprovalScreen,
        disburseLoan = navController::navigateToLoanDisbursementScreen,
        onRepaymentClick = navController::navigateToLoanRepaymentScreen,
        navController = navController,
    )

    loanDisbursementScreen {
        navController.popBackStack()
    }
    loanApprovalScreen {
        navController.popBackStack()
    }
    loanRepaymentSchedule {
        navController.popBackStack()
    }
    loanTransactionScreen {
        navController.popBackStack()
    }
    loanChargeScreen {
        navController.popBackStack()
    }
    loanRepaymentScreen {
        navController.popBackStack()
    }
    newLoanAccountDestination(
        onNavigateBack = navController::popBackStack,
        onFinish = navController::popBackStack,
        navController = navController,
    )
}
    //JET PACK  Navigation now tries to match the "route-string" AGAINST ALL REGISTERED composable routes.
fun NavGraphBuilder.loanApprovalScreen(
    onBackPressed: () -> Unit,
) {
    /*composable(
        route = LoanScreens.LoanApprovalScreen.route, // Reading the argument.
        arguments = listOf(
            navArgument(name = "arg", builder = { type = NavType.StringType }),
        ),
    ) {
        // Navigation doesn't Serialise for you, We must manually Decode.
        LoanAccountApprovalScreen(
            navigateBack = onBackPressed,
        )
    }*/
            // This Code USEFUL for "JSON data Encoded" form.
        /*composable(
            route = LoanScreens.LoanApprovalScreen.route,
            arguments = listOf(
                navArgument("arg") { type = NavType.StringType }
            )
        ) { backStackEntry ->

            val encodedArg = backStackEntry.arguments?.getString("arg")
                ?: error("LoanApproval arg missing")

            // ✅ Decode back to JSON
            val json = encodedArg.decodeURLPart()

            val approvalData =
                Json.decodeFromString<LoanApprovalData>(json)

            LoanAccountApprovalScreen(
                navigateBack = onBackPressed,
                approvalData = approvalData
            )
        }*/

        composable(
            route = LoanScreens.LoanApprovalScreen.route,
            arguments = listOf(
                navArgument("loanId") { type = NavType.IntType }
            )
        ) {
            LoanAccountApprovalScreen(
                navigateBack = onBackPressed
            )
        }
}


fun NavController.navigateToLoanApprovalScreen(loanId: Int) {
    navigate(LoanScreens.LoanApprovalScreen.route(loanId))
}

/*
fun NavController.navigateToLoanApprovalScreen(
    loanId: Int,
    loanWithAssociations: LoanWithAssociationsEntity,
) {
    // Navigation Call starts
    // Pushes New Destination on to the "Navigation Back-Stack."
    navigate(LoanScreens.LoanApprovalScreen.argument(loanId, loanWithAssociations))

}
*/
