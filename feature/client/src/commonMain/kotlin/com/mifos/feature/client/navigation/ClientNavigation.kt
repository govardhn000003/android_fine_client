/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.client.navigation

import FormWidgetDTO
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import com.mifos.core.common.utils.Constants
import com.mifos.core.common.utils.NavKeys
import com.mifos.feature.client.charges.chargesDestination
import com.mifos.feature.client.charges.navigateToChargesRoute
import com.mifos.feature.client.clientAddDocuments.AddDocumentRoute
import com.mifos.feature.client.clientAddDocuments.clientAddDocumentGraphRoute
import com.mifos.feature.client.clientAddDocuments.navigateToClientAddDocumentRoute
import com.mifos.feature.client.clientAddress.addAddress.clientAddAddressRoute
import com.mifos.feature.client.clientAddress.addAddress.navigateToClientAddAddressRoute
import com.mifos.feature.client.clientAddress.clientAddressNavigation
import com.mifos.feature.client.clientAddress.navigateToClientAddressRoute
import com.mifos.feature.client.clientAddress.navigateToClientAddressRouteOnStatus
import com.mifos.feature.client.clientApplyNewApplications.clientApplyNewApplicationRoute
import com.mifos.feature.client.clientApplyNewApplications.navigateToClientApplyNewApplicationScreen
import com.mifos.feature.client.clientClosure.clientClosureDestination
import com.mifos.feature.client.clientClosure.navigateToClientClosureRoute
import com.mifos.feature.client.clientCollateral.clientCollateralDestination
import com.mifos.feature.client.clientCollateral.navigateToClientCollateralRoute
import com.mifos.feature.client.clientCollateralDetails.clientCollateralDetailDestination
import com.mifos.feature.client.clientCollateralDetails.navigateToClientCollateralDetailRoute
import com.mifos.feature.client.clientDetails.ClientDetailsScreen
import com.mifos.feature.client.clientDetailsProfile.clientProfileDetailsDestination
import com.mifos.feature.client.clientDetailsProfile.navigateToClientDetailsProfileRoute
import com.mifos.feature.client.clientDetailsProfile.navigateToClientDetailsProfileRouteOnStatus
import com.mifos.feature.client.clientDocuments.ClientDocumentsRoute
import com.mifos.feature.client.clientDocuments.clientDocumentsDestination
import com.mifos.feature.client.clientDocuments.navigateToClientDocumentsRoute
import com.mifos.feature.client.clientEditDetails.clientEditDetailsDestination
import com.mifos.feature.client.clientEditDetails.navigateToClientEditDetailsRoute
import com.mifos.feature.client.clientEditProfile.clientEditProfileDestination
import com.mifos.feature.client.clientEditProfile.navigateToClientProfileEditProfileRoute
import com.mifos.feature.client.clientEkycAdd.AddEKycScreen
import com.mifos.feature.client.clientEkycAdd.AddEkycRoute
import com.mifos.feature.client.clientEkycAdd.addEkycGraphRoute
import com.mifos.feature.client.clientEkycAdd.navigateToAddEkycRoute
import com.mifos.feature.client.clientGeneral.clientProfileGeneralDestination
import com.mifos.feature.client.clientGeneral.navigateToClientProfileGeneralRoute
import com.mifos.feature.client.clientIdentifiersAddUpdate.clientIdentifiersAddUpdateDestination
import com.mifos.feature.client.clientIdentifiersAddUpdate.onNavigateToClientIdentifiersAddUpdateScreen
import com.mifos.feature.client.clientIdentifiersList.clientIdentifiersListDestination
import com.mifos.feature.client.clientIdentifiersList.navigateBackToUpdateClientIdentifiersListScreen
import com.mifos.feature.client.clientIdentifiersList.navigateToClientIdentifiersListScreen
import com.mifos.feature.client.clientLoanAccounts.clientLoanAccountsDestination
import com.mifos.feature.client.clientLoanAccounts.navigateToClientLoanAccountsRoute
import com.mifos.feature.client.clientPinpoint.PinpointClientScreen
import com.mifos.feature.client.clientProfile.clientProfileDestination
import com.mifos.feature.client.clientProfile.navigateToClientProfileRoute
import com.mifos.feature.client.clientSignature.clientSignatureDestination
import com.mifos.feature.client.clientSignature.navigateToClientSignatureScreen
import com.mifos.feature.client.clientStaff.clientStaffDestination
import com.mifos.feature.client.clientStaff.navigateToClientStaffRoute
import com.mifos.feature.client.clientSurveyList.SurveyListScreen
import com.mifos.feature.client.clientSurveyQuestion.SurveyQuestionScreen
import com.mifos.feature.client.clientTransfer.clientTransferDestination
import com.mifos.feature.client.clientTransfer.navigateToClientTransferRoute
import com.mifos.feature.client.clientUpcomingCharges.clientUpcomingChargesDestination
import com.mifos.feature.client.clientUpcomingCharges.navigateToClientUpcomingChargesRoute
import com.mifos.feature.client.clientUpdateDefaultAccount.navigateToUpdateDefaultAccountRoute
import com.mifos.feature.client.clientUpdateDefaultAccount.updateDefaultAccountDestination
import com.mifos.feature.client.clientsList.ClientListAction
import com.mifos.feature.client.clientsList.ClientListScreen
import com.mifos.feature.client.clientsList.ClientListViewModel
import com.mifos.feature.client.createNewClient.CreateNewClientScreen
import com.mifos.feature.client.createShareAccount.createShareAccountDestination
import com.mifos.feature.client.createShareAccount.navigateToCreateShareAccountRoute
import com.mifos.feature.client.documentPreviewScreen.createDocumentPreviewRoute
import com.mifos.feature.client.documentPreviewScreen.navigateToDocumentIdPreviewRoute
import com.mifos.feature.client.documentPreviewScreen.navigateToDocumentPreviewRoute
import com.mifos.feature.client.fixedDepositAccount.clientFixedDepositAccountDestination
import com.mifos.feature.client.fixedDepositAccount.navigateToFixedDepositAccountRoute
import com.mifos.feature.client.newFixedDepositAccount.createFixedDepositAccountDestination
import com.mifos.feature.client.newFixedDepositAccount.navigateToCreateFixedDepositRoute
import com.mifos.feature.client.recurringDepositAccount.clientRecurringDepositAccountDestination
import com.mifos.feature.client.recurringDepositAccount.navigateToRecurringDepositAccountRoute
import com.mifos.feature.client.savingsAccounts.navigateToClientSavingsAccountsRoute
import com.mifos.feature.client.savingsAccounts.savingsAccountsDestination
import com.mifos.feature.client.shareAccounts.navigateToShareAccountsScreen
import com.mifos.feature.client.shareAccounts.shareAccountsDestination
import com.mifos.feature.dataTable.navigation.navigateToDataTable
import com.mifos.feature.document.navigation.documentListScreen
import com.mifos.feature.document.navigation.navigateToDocumentListScreen
import com.mifos.feature.loan.loanAccount.navigateToLoanAccountScreen
import com.mifos.feature.loan.loanAccountSummary.navigateToLoanAccountSummaryScreen
import com.mifos.feature.loan.navigation.loanDestination
import com.mifos.feature.loan.newLoanAccount.navigateToNewLoanAccountRoute
import com.mifos.feature.note.navigation.noteDestination
import com.mifos.feature.note.notes.navigateToNoteScreen
import com.mifos.feature.recurringDeposit.newRecurringDepositAccount.navigateToRecurringAccountRoute
import com.mifos.feature.recurringDeposit.newRecurringDepositAccount.recurringAccountDestination
import com.mifos.feature.savings.navigation.navigateToAddSavingsAccount
import com.mifos.feature.savings.navigation.navigateToSavingsAccountApproval
import com.mifos.feature.savings.navigation.navigateToSavingsAccountSummaryScreen
import com.mifos.feature.savings.navigation.savingsDestination
import com.mifos.feature.savings.savingsAccountv2.navigateToSavingsAccountRoute
import com.mifos.room.entities.accounts.savings.SavingAccountDepositTypeEntity
import com.mifos.room.entities.noncore.DataTableEntity
import com.mifos.room.entities.survey.SurveyEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.reflect.KFunction0
import kotlin.reflect.KFunction4
import com.mifos.feature.groups.navigation.GroupEditRoute
import com.mifos.feature.groups.transferGroupClients.TransferClientRoute
import com.mifos.feature.loan.groupLoanAccount.navigateToGroupLoanScreen
import com.mifos.feature.groups.transferGroupClients.transferClientScreenRoute
import org.koin.compose.viewmodel.koinViewModel

@Serializable
data object ClientNavGraph

fun NavGraphBuilder.clientNavGraph(
    navController: NavController,
    moreClientInfo: (Int) -> Unit,
    activateClient: (Int) -> Unit,
    hasDatatables: KFunction4<List<DataTableEntity>, Any?, Int, MutableList<List<FormWidgetDTO>>, Unit>,
) {

    navigation<ClientNavGraph>(
        startDestination = ClientListScreenRoute(groupId = null)  //ClientListScreenRoute // This "Commented" code passes Companion (data class Object type) ,
    ) {
            // All Clients List will show. Registering Route in "Client-Nav Graph"
        clientListScreenRoute(
            navController = navController,
            onClientSelect = navController::navigateToClientProfileRoute,
            createNewClient = navController::navigateCreateClientScreen,
            navigateToGroupEdit = { groupId ->
                navController.navigate(GroupEditRoute(groupId)) //  SAME route
            },
            addGroupLoanAccount = navController:: navigateToGroupLoanScreen,
            addSavingsAccount = navController::navigateToAddSavingsAccount, //  FIX: Extension function is globally accessible, when "Route" is already REGISTERED. ,
        )

        clientDetailRoute(
            onBackPressed = navController::popBackStack,
            addLoanAccount = navController::navigateToLoanAccountScreen,
            addSavingsAccount = { clientId ->
                navController.navigateToAddSavingsAccount(0, clientId, false)
            },
            charges = {
                navController.navigateToChargesRoute(it, Constants.ENTITY_TYPE_CLIENTS)
            },
            documents = {
                navController.navigateToDocumentListScreen(it, Constants.ENTITY_TYPE_CLIENTS)
            },
            identifiers = navController::navigateToClientIdentifiersListScreen,
            moreClientInfo = moreClientInfo,
            notes = {
                navController.navigateToNoteScreen(it, Constants.ENTITY_TYPE_CLIENTS)
            },
            pinpointLocation = navController::navigateClientPinPointScreen,
            survey = navController::navigateClientSurveyListScreen,
            uploadSignature = navController::navigateToClientSignatureScreen,
            loanAccountSelected = navController::navigateToLoanAccountSummaryScreen,
            savingsAccountSelected = navController::navigateToSavingsAccountSummaryScreen,
            activateClient = activateClient,
            addEKyc = { clientId ->
                navController.navigateToAddEkycRoute(clientId) },
        )
        chargesDestination(
            navController = navController,
            onNavigateBack = navController::popBackStack,
        )
        clientIdentifiersAddUpdateDestination(
            onBackPressed = navController::popBackStack,
            onUpdatedListBack = navController::navigateBackToUpdateClientIdentifiersListScreen,
            navController = navController,
        )
        clientPinPointRoute(
            onBackPressed = navController::popBackStack,
            navController = navController,
        )
        clientSignatureDestination(
            onNavigateBack = navController::popBackStack,
            navController = navController,
        )
        clientSurveyListRoute(
            onBackPressed = navController::popBackStack,
            onCardClicked = { clientId, list ->
                navController.navigateToClientSurveyQuestionScreen(clientId, list)
            },
        )
        clientSurveyQuestionRoute(
            onBackPressed = navController::popBackStack,
        )
        createClientRoute(
            onBackPressed = navController::popBackStack,
            hasDatatables = hasDatatables,
        )

        clientProfileDestination(
            onNavigateBack = navController::popBackStack,
            notes = {
                navController.navigateToNoteScreen(it, Constants.ENTITY_TYPE_CLIENTS)
            },
            documents = navController::navigateToClientDocumentsRoute,
            identifiers = navController::navigateToClientIdentifiersListScreen,
            navigateToClientDetailsScreen = navController::navigateToClientDetailsProfileRoute,
            viewAddress = navController::navigateToClientAddressRoute,
            viewAssociatedAccounts = navController::navigateToClientProfileGeneralRoute,
            pinpointLocation = navController::navigateClientPinPointScreen,
            navController = navController,
            navigateToAddCharge = {
                navController.navigateToChargesRoute(it, Constants.ENTITY_TYPE_CLIENTS)
            },
            addEKyc = {clientId ->
                navController.navigateToAddEkycRoute(clientId)
            }
        )

        clientAddressNavigation(
            onNavigateBack = navController::popBackStack,
            navigateToAddAddressForm = navController::navigateToClientAddAddressRoute,
            navController = navController,
        )

        clientAddAddressRoute(
            onNavigateBack = navController::popBackStack,
            navController = navController,
            onNavigateNext = navController::navigateToClientAddressRouteOnStatus,
        )

        /*clientDocumentsDestination(
            navController = navController,
            navigateBack = navController::popBackStack,
            navigateToAddDocuments = navController::navigateToClientAddDocumentRoute,
            onViewDocument = navController::navigateToDocumentPreviewRoute, // WITHOUT PASSING ARGUMENTS.
        )
*/
        clientDocumentsDestination(
            navController = navController,
            navigateBack = navController::popBackStack,
            navigateToAddDocuments = { clientId->
                navController.navigateToClientAddDocumentRoute(clientId = clientId)

            },
            onViewDocument = { clientId, documentId ->
                navController.navigateToDocumentIdPreviewRoute(
                    clientId = clientId,
                    documentId = documentId
                )
            }
        )

        clientAddDocumentGraphRoute(
            navController = navController,
            navigateBack = {
                navController.popBackStack<AddDocumentRoute>(inclusive = true)
            },
            navigateToDocumentPreview = { clientId, documentId ->
                navController.navigateToDocumentPreviewRoute(clientId,documentId)

            },
        )

        createDocumentPreviewRoute(
            navigateBack = navController::popBackStack,
            documentRejected = {
                navController.popBackStack<ClientDocumentsRoute>(inclusive = false)
            },
        )

        // EKYC- Documents Add.
        clientAddEkycDestination(
            navController = navController,
            navigateBack = { navController.popBackStack() },
            navigateToAddEkyc = { navController::navigateToAddEkycRoute },
            navigateToDocumentPreview = { clientId, documentId ->
                navController.navigateToDocumentPreviewRoute(clientId,documentId)
            },
        )

        addEkycGraphRoute(
            navController = navController,
            navigateBack = {
                navController.popBackStack<AddEkycRoute>(inclusive = true)
            },
            navigateToDocumentPreview = {clientId,documentId->
                navController.navigateToDocumentPreviewRoute(clientId,documentId)
            }/*navController::navigateToDocumentPreviewRoute , For without Params while Navigation-Time */
        )

        clientProfileGeneralDestination(
            onNavigateBack = navController::popBackStack,
            navController = navController,
            savingAccounts = navController::navigateToClientSavingsAccountsRoute,
            loanAccounts = navController::navigateToClientLoanAccountsRoute,
            recurringDepositAccounts = navController::navigateToRecurringDepositAccountRoute,
            collateralData = navController::navigateToClientCollateralDetailRoute,
            sharesAccounts = navController::navigateToShareAccountsScreen,
            fixedDepositAccounts = navController::navigateToFixedDepositAccountRoute,
            upcomingCharges = {
                navController.navigateToClientUpcomingChargesRoute(it, Constants.ENTITY_TYPE_CLIENTS)
            },
        )

        clientCollateralDetailDestination(
            navController = navController,
        )

        clientRecurringDepositAccountDestination(
            navController = navController,
            navigateBack = navController::popBackStack,
            {},
            {},
        )
        clientFixedDepositAccountDestination(
            navController = navController,
            navigateBack = navController::popBackStack,
            onApproveAccount = {},
            onViewAccount = {},
        )

        clientProfileDetailsDestination(
            navController = navController,
            onNavigateBack = navController::popBackStack,
            navigateToUpdatePhoto = navController::navigateToClientProfileEditProfileRoute,
            navigateToAssignStaff = navController::navigateToClientStaffRoute,
            navigateToUpdateDetails = navController::navigateToClientEditDetailsRoute,
            navigateToClientTransfer = navController::navigateToClientTransferRoute,
            navigateToUpdateDefaultAccount = navController::navigateToUpdateDefaultAccountRoute,
            navigateToClientClosure = navController::navigateToClientClosureRoute,
            navigateToCollateral = navController::navigateToClientCollateralRoute,
            navigateToApplyNewApplication = navController::navigateToClientApplyNewApplicationScreen,
            navigateToUpdateSignature = navController::navigateToClientSignatureScreen,
            navigateToAddCharge = {
                navController.navigateToChargesRoute(it, Constants.ENTITY_TYPE_CLIENTS)
            },
        )
        clientEditProfileDestination(
            onNavigateBack = navController::popBackStack,
            navController = navController,
        )
        clientEditDetailsDestination(
            onNavigateBack = navController::popBackStack,
            onNavigateNext = navController::navigateToClientDetailsProfileRouteOnStatus,
            navController = navController,
        )
        clientStaffDestination(
            onNavigateBack = navController::popBackStack,
            onNavigateNext = navController::navigateToClientDetailsProfileRouteOnStatus,
            navController = navController,
        )
        clientTransferDestination(
            onNavigateBack = navController::popBackStack,
            onNavigateNext = navController::navigateToClientDetailsProfileRouteOnStatus,
            navController = navController,
        )
        updateDefaultAccountDestination(
            onNavigateBack = navController::popBackStack,
            onNavigateNext = navController::navigateToClientDetailsProfileRouteOnStatus,
            navController = navController,
        )
        clientClosureDestination(
            onNavigateBack = navController::popBackStack,
            onNavigateNext = navController::navigateToClientDetailsProfileRouteOnStatus,
            navController = navController,
        )
            // SavingsAccounts  (list)
        savingsAccountsDestination(
            navigateBack = navController::popBackStack,
            navigateToViewAccount = navController::navigateToSavingsAccountSummaryScreen,
            navController = navController,
            navigateToApproveAccount = navController::navigateToSavingsAccountApproval,

        )
        clientCollateralDestination(
            onNavigateBack = navController::popBackStack,
            onNavigateNext = navController::navigateToClientDetailsProfileRouteOnStatus,
            navController = navController,
        )

            // This will Links the Client Module to Loan Module, LoanAccountSummaryScreen.
        clientLoanAccountsDestination(
            navigateBack = navController::popBackStack,
            navigateToViewAccount = navController::navigateToLoanAccountSummaryScreen,
            navigateToMakeRepayment = {},
            navController = navController,
        )
        clientIdentifiersListDestination(
            addNewClientIdentity = navController::onNavigateToClientIdentifiersAddUpdateScreen,
            onBackPress = navController::popBackStack,
            navController = navController,
        )
            // "Apply New Application" Option Click.
        clientApplyNewApplicationRoute(
            onNavigateBack = navController::popBackStack,
            onNavigateApplyShareAccount = navController::navigateToCreateShareAccountRoute,
            onNavigateApplyLoanAccount = navController::navigateToNewLoanAccountRoute,
            onNavigateApplySavingsAccount = navController::navigateToSavingsAccountRoute,
            onNavigateApplyRecurringAccount = navController::navigateToRecurringAccountRoute,
            onNavigateApplyFixedAccount = navController::navigateToCreateFixedDepositRoute,
            navController = navController,
        )
        clientUpcomingChargesDestination(
            navController = navController,
            payOutstandingAmount = {},
        )
        shareAccountsDestination(
            navController = navController,
            navigateToViewAccount = {},
        )
        noteDestination(
            navController = navController,
            onBackPressed = navController::popBackStack,
        )
            // Here, Client is Linked to "Loan Screen" Loan-Navigation.
        loanDestination(
            navController = navController,
            onMoreInfoClicked = navController::navigateToDataTable,
            onDocumentsClicked = navController::navigateToDocumentListScreen,
        )

        savingsDestination(
            navController = navController,
            onBackPressed = navController::popBackStack,
            loadMoreSavingsAccountInfo = navController::navigateToDataTable,
            loadDocuments = { entityId, entityType ->
                navController.navigateToDocumentListScreen(entityId, entityType)  // ✅ called from clientNavGraph's navController
            },
            //loadDocuments = navController::navigateToDocumentListScreen,
            onFinish = navController::popBackStack,
        )

        // ✅ ADD THIS LINE — registers the DocumentListRoute in the graph.
        //The import of navigateToDocumentListScreen just made the extension function callable — it never registered the destination itself. Only calling documentListScreen(...) inside the NavGraphBuilder
        documentListScreen(
            onBackPressed = navController::popBackStack,
        )

        createShareAccountDestination(
            navController = navController,
        )
        recurringAccountDestination(navController)
        createFixedDepositAccountDestination(navController = navController)

            // Registering the Destination Screen "Transfer Group Client" Route, in Nav-Graph.
            // Some times, Because extension functions are NOT auto-visible across modules.

        transferClientScreenRoute(
            onBackPressed = navController::popBackStack,

            onTransferSuccess = {
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set("CLIENTS_UPDATED", true)

            navController.popBackStack()
            },
        )
    }
}

private fun NavGraphBuilder.clientAddEkycDestination(
    navController: NavController,
    navigateBack: () -> Unit,
    navigateToAddEkyc: () -> Unit,
    navigateToDocumentPreview: (Int,Int) -> Unit
) {
    composable<AddEkycRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<AddEkycRoute>()
        val clientId = route.clientId
        /*
        * val route = backStackEntry.arguments!!
            .let { AddEkycRoute.fromSavedStateHandle(it) } */

        AddEKycScreen(
            clientId = clientId,
            navController = navController,
            navigateBack = navigateBack,
            navigateToDocumentPreviewScreen = navigateToDocumentPreview,
        )
    }
}


/*
fun NavGraphBuilder.clientListScreenRoute(
    navController: NavController,
    onClientSelect: (Int) -> Unit,
    createNewClient: () -> Unit,
) {
    composable<ClientListScreenRoute> {
        ClientListScreen(
            createNewClient = createNewClient,
            onClientClick = onClientSelect,
            */
/*addEKyc = {
                navController.navigateToAddEkycRoute()
            }*//*

        )
    }
}
*/

fun NavGraphBuilder.clientListScreenRoute(
    navController: NavController,
    onClientSelect: (Int) -> Unit,
    navigateToGroupEdit: (Int)-> Unit,
    createNewClient: () -> Unit,
    addGroupLoanAccount: (Int) -> Unit,
    addSavingsAccount: (Int, Int, Boolean) -> Unit,

    ) {
    composable<ClientListScreenRoute> { backStackEntry ->

        val route = backStackEntry.toRoute<ClientListScreenRoute>()

        //  IMPORTANT
        //  Create ONLY ONE ViewModel instance here

        //  Observe refresh flag
        val clientsUpdatedFlow =
            backStackEntry.savedStateHandle.getStateFlow(
                "CLIENTS_UPDATED",
                false,
            )

            //  Refresh clients after transfer success

        ClientListScreen(
            groupId = route.groupId, //  IMPORTANT
            navController = navController,
            createNewClient = createNewClient,
            onNavigateToGroupEdit = navigateToGroupEdit,
            onClientClick = onClientSelect,
            onBackPressed = { navController.popBackStack() },
            addLoanAccount = addGroupLoanAccount,
            addSavingsAccount = { groupId, clientId, isGroup ->
                addSavingsAccount(groupId, clientId, isGroup) // all Int here
            },
            onTransferClients = { groupId ->

                navController.navigateToTransferClientScreen(
                    groupId = groupId,
                )
            }
            //  simple pop
            //  ADD THIS instead of passing navController
        )
    }
}

    // Helper Method To navigate to the "Transfer Group Client Screen."
    // This TRIGGERs navigation.

fun NavController.navigateToTransferClientScreen(
    groupId: Int,
) {

    navigate(
        TransferClientRoute(
            groupId = groupId,
        )
    )
}

fun NavGraphBuilder.clientDetailRoute(
    onBackPressed: () -> Unit,
    addLoanAccount: (Int) -> Unit,
    addSavingsAccount: (Int) -> Unit,
    charges: (Int) -> Unit,
    documents: (Int) -> Unit,
    identifiers: (Int) -> Unit,
    moreClientInfo: (Int) -> Unit,
    notes: (Int) -> Unit,
    pinpointLocation: (Int) -> Unit,
    survey: (Int) -> Unit,
    uploadSignature: (Int, String, String) -> Unit,
    loanAccountSelected: (Int) -> Unit,
    savingsAccountSelected: (Int, SavingAccountDepositTypeEntity) -> Unit,
    activateClient: (Int) -> Unit,
    addEKyc: (Int)-> Unit
) {
    composable(
        route = ClientScreens.ClientDetailScreen.route,
        arguments = listOf(navArgument(Constants.CLIENT_ID, builder = { type = NavType.IntType })),
    ) {
        ClientDetailsScreen(
            onBackPressed = onBackPressed,
            addLoanAccount = addLoanAccount,
            addSavingsAccount = addSavingsAccount,
            charges = charges,
            documents = documents,
            identifiers = identifiers,
            moreClientInfo = moreClientInfo,
            notes = notes,
            pinpointLocation = pinpointLocation,
            survey = survey,
            uploadSignature = uploadSignature,
            loanAccountSelected = loanAccountSelected,
            savingsAccountSelected = savingsAccountSelected,
            activateClient = activateClient,
            addEKyc = addEKyc as () -> Unit
        )
    }
}

// fun NavGraphBuilder.clientChargesRoute(
//    onBackPressed: () -> Unit,
// ) {
//    composable(
//        route = ClientScreens.ClientChargesScreen.route,
//        arguments = listOf(navArgument(Constants.CLIENT_ID, builder = { type = NavType.IntType })),
//    ) {
//        ClientChargesScreen(
//            onBackPressed = onBackPressed,
//        )
//    }
// }

fun NavGraphBuilder.clientPinPointRoute(
    onBackPressed: () -> Unit,
    navController: NavController,
) {
    composable(
        route = ClientScreens.ClientPinPointScreen.route,
        arguments = listOf(navArgument(Constants.CLIENT_ID, builder = { type = NavType.IntType })),
    ) {
        PinpointClientScreen(
            onBackPressed = onBackPressed,
            navController = navController,
        )
    }
}

fun NavGraphBuilder.clientSurveyListRoute(
    onBackPressed: () -> Unit,
    onCardClicked: (Int, SurveyEntity) -> Unit,
) {
    composable(
        route = ClientScreens.ClientSurveyListScreen.route,
        arguments = listOf(navArgument(Constants.CLIENT_ID, builder = { type = NavType.IntType })),
    ) {
        SurveyListScreen(
            navigateBack = onBackPressed,
            onCardClicked = onCardClicked,
        )
    }
}

fun NavGraphBuilder.clientSurveyQuestionRoute(
    onBackPressed: () -> Unit,
) {
    composable(
        route = ClientScreens.ClientSurveyQuestionScreen.route,
        arguments = listOf(navArgument(Constants.CLIENT_ID, builder = { type = NavType.IntType })),
    ) {
        SurveyQuestionScreen(
            navigateBack = onBackPressed,
        )
    }
}

fun NavGraphBuilder.createClientRoute(
    onBackPressed: () -> Unit,
    hasDatatables: KFunction4<List<DataTableEntity>, Any?, Int, MutableList<List<FormWidgetDTO>>, Unit>,
) {
    composable(
        route = ClientScreens.CreateClientScreen.route,
    ) {
        CreateNewClientScreen(
            navigateBack = onBackPressed,
            hasDatatables = { datatables, clientPayload ->
                hasDatatables(datatables, clientPayload, Constants.CREATE_CLIENT, mutableListOf())
            },
        )
    }
}

fun NavController.navigateClientDetailsScreen(clientId: Int) {
    navigate(ClientScreens.ClientDetailScreen.argument(clientId))
}

fun NavController.navigateClientChargesScreen(clientId: Int) {
    navigate(ClientScreens.ClientChargesScreen.argument(clientId))
}

fun NavController.navigateClientPinPointScreen(clientId: Int) {
    navigate(ClientScreens.ClientPinPointScreen.argument(clientId))
}

fun NavController.navigateClientSurveyListScreen(clientId: Int) {
    navigate(ClientScreens.ClientSurveyListScreen.argument(clientId))
}

fun NavController.navigateToClientSurveyQuestionScreen(clientId: Int, survey: SurveyEntity) {
    val arg = Json.encodeToString(survey)
    navigate(ClientScreens.ClientSurveyQuestionScreen.argument(clientId, arg))
}

fun NavController.navigateCreateClientScreen() {
    navigate(ClientScreens.CreateClientScreen.route)
}

@Serializable
data class ClientListScreenRoute(val groupId: Int? = null)


    // For All Clients loading, when we tap on "clients tab" in Home screen.
fun NavController.navigateToClientListScreen() {
    navigate(ClientListScreenRoute(groupId = null))
}
    // Specific Group Clients will load.
fun NavController.navigateToGroupClientListScreen(groupId: Int) {
        // We are passing class reference instead of instance.
    navigate(ClientListScreenRoute(groupId))
}

/*
@Serializable
data class GroupEditRoute(
    val groupId: Int
)

    // This Navigation Extension. Passed to Here (route Signature).
fun NavController.navigateToGroupEditScreen(groupId: Int) {
    navigate(GroupEditRoute(groupId))
}
*/

