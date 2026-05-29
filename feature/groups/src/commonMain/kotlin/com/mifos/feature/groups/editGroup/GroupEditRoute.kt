package com.mifos.feature.groups.editGroup

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.mifos.feature.groups.navigation.GroupEditRoute
import kotlinx.serialization.Serializable


fun NavGraphBuilder.groupEditRoute(
    navController: NavController
) {
    composable<GroupEditRoute> { backStackEntry ->

        val route = backStackEntry.toRoute<GroupEditRoute>()

        ManageGroupMembersScreen(
            groupId = route.groupId,
            navController = navController
        )
    }
}

