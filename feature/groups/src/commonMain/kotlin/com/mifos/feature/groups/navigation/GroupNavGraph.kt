/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.groups.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import androidx.navigation.toRoute
import com.mifos.core.common.utils.Constants
import com.mifos.core.common.utils.NavKeys
import com.mifos.core.model.objects.responses.SaveResponse
import com.mifos.feature.groups.createNewGroup.CreateNewGroupScreen
import com.mifos.feature.groups.editGroup.groupEditRoute
import com.mifos.feature.groups.groupDetails.GroupDetailsScreen
import com.mifos.feature.groups.groupList.GroupsListRoute
import com.mifos.feature.groups.groupList.GroupsListViewModel
import com.mifos.room.entities.accounts.savings.SavingAccountDepositTypeEntity
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import com.mifos.feature.loan.groupLoanAccount.GroupLoanScreenRoute
import com.mifos.feature.loan.groupLoanAccount.groupLoanScreen

@Serializable
data object GroupNavGraph

fun NavGraphBuilder.groupNavGraph(
    navController: NavController,
    addGroupLoanAccount: (Int) -> Unit,
    addSavingsAccount: (Int, Int, Boolean) -> Unit,
    loadDocumentList: (Int, String) -> Unit,
    loadGroupClientList: (Int) -> Unit,
    loadGroupDataTables: (String, Int) -> Unit,
    loadNotes: (Int, String) -> Unit,
    loadLoanAccountSummary: (Int) -> Unit,
    loadSavingsAccountSummary: (Int, SavingAccountDepositTypeEntity) -> Unit,
    activateGroup: (Int, String) -> Unit,
) {
    navigation<GroupNavGraph>(
        startDestination = GroupListRoute,
    ) {
        groupListScreenRoute(
            onAddGroupClick = navController::navigateToCreateNewGroupScreen,
            onGroupClick = navController::navigateToGroupDetailsScreen,
            navController = navController
        )

        groupDetailsRoute(
            onBackPressed = navController::popBackStack,
            navController = navController,
            addGroupLoanAccount = addGroupLoanAccount,
            addSavingsAccount = addSavingsAccount,
            loadDocumentList = loadDocumentList,
            loadGroupClientList = loadGroupClientList,
            loadGroupDataTables = loadGroupDataTables,
            loadNotes = loadNotes,
            loadLoanAccountSummary = loadLoanAccountSummary,
            loadSavingsAccountSummary = loadSavingsAccountSummary,
            activateGroup = activateGroup,
        )

        addNewGroupRoute(
            onGroupCreated = { groups, userStatus ->
                navController.popBackStack()
                if (userStatus == Constants.USER_ONLINE) {
                    groups?.groupId?.let { navController.navigateToGroupDetailsScreen(it) }
                }
            },
            onBackPressed = navController::popBackStack,
        )

            // Register the LoanScreenRoute Here, must add here.
        groupLoanScreen(
            onBackPressed = navController::popBackStack
        )

        // Plugin "Route" to the Existing Graph.
        groupEditRoute(navController)

    }
}

@Serializable
data object GroupListRoute

fun NavGraphBuilder.groupListScreenRoute(
    navController: NavController,   //  ADD THIS
    onAddGroupClick: () -> Unit,
    onGroupClick: (groupId: Int) -> Unit,

) {
    composable<GroupListRoute> { backStackEntry ->
        //  koinViewModel() works here — inside composable lambda
        // It automatically scopes ViewModel to this NavBackStackEntry
        val viewModel: GroupsListViewModel = koinViewModel()

        LaunchedEffect(backStackEntry) {
            backStackEntry.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.refresh()
            }
        }

        GroupsListRoute(
            onAddGroupClick = onAddGroupClick,
            onGroupClick = onGroupClick,
            viewModel = viewModel,
            onRefresh = {},
            navController = navController
        )
    }
}

fun NavController.navigateToGroupListScreen() {
    navigate(GroupListRoute)
}

@Serializable
data class GroupDetailsRoute(
    val groupId: Int,
)

fun NavGraphBuilder.groupDetailsRoute(
    onBackPressed: () -> Unit,
    navController: NavController,
    addGroupLoanAccount: (Int) -> Unit,
    addSavingsAccount: (Int, Int, Boolean) -> Unit,
    loadDocumentList: (Int, String) -> Unit,
    loadGroupClientList: (Int) -> Unit,
    loadGroupDataTables: (String, Int) -> Unit,
    loadNotes: (Int, String) -> Unit,
    loadLoanAccountSummary: (Int) -> Unit,
    loadSavingsAccountSummary: (Int, SavingAccountDepositTypeEntity) -> Unit,
    activateGroup: (Int, String) -> Unit,
) {
    composable<GroupDetailsRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<GroupLoanScreenRoute>()

        val savedStateHandle = backStackEntry.savedStateHandle
        val groupUpdatedFlow =
            savedStateHandle.getStateFlow(NavKeys.GROUP_UPDATED, false)

        //  HANDLE + RESET HERE (NavGraph layer) , This is OPTIONAL, But Recommended.
        LaunchedEffect(Unit) {
            groupUpdatedFlow.collect { updated ->
                if (updated) {

                    //  Reset immediately after consumption
                    savedStateHandle[NavKeys.GROUP_UPDATED] = false
                }
            }
        }

        GroupDetailsScreen(
            onBackPressed = onBackPressed,
            groupId = route.groupId,   //  PASS THIS
            addLoanAccount = addGroupLoanAccount,
            addSavingsAccount = addSavingsAccount,
            documents = loadDocumentList,
            groupClients = loadGroupClientList,
            moreGroupInfo = loadGroupDataTables,
            notes = loadNotes,
            loanAccountSelected = loadLoanAccountSummary,
            savingsAccountSelected = loadSavingsAccountSummary,
            activateGroup = activateGroup,
            //  pass callback with "Data".
            /*onGroupUpdated = {
                //navController.popBackStack()
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set(NavKeys.GROUP_UPDATED, true)
            },*/

            //  pass observable flow
            groupUpdatedFlow = savedStateHandle
                .getStateFlow(NavKeys.GROUP_UPDATED, false)
        )
    }
}

fun NavController.navigateToGroupDetailsScreen(groupId: Int) {
    navigate(GroupDetailsRoute(groupId))
}

@Serializable
data object AddNewGroupRoute

fun NavGraphBuilder.addNewGroupRoute(
    onBackPressed: () -> Unit,
    onGroupCreated: (group: SaveResponse?, userStatus: Boolean) -> Unit,
) {
    composable<AddNewGroupRoute> {
        CreateNewGroupScreen(
            onGroupCreated = onGroupCreated,
            onBackPressed = onBackPressed,
        )
    }
}

fun NavController.navigateToCreateNewGroupScreen() {
    navigate(AddNewGroupRoute)
}

@Serializable
data class GroupEditRoute(
    val groupId: Int
)

/*
    // Navigation Extension
fun NavController.navigateToGroupEditScreen(groupId: Int) {
    navigate(GroupEditRoute(groupId))
}*/
