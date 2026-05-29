package com.mifos.feature.groups.transferGroupClients

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable
data class TransferClientRoute(val groupId: Int)  // Adding the Navigation Route.

// Add Navigation Extension. NavGraph registration
fun NavGraphBuilder.transferClientScreenRoute(
    onBackPressed: () -> Unit,
    onTransferSuccess: () -> Unit,
    //navController: NavController,
) {
    composable<TransferClientRoute> { backStackEntry ->

        val route =
            backStackEntry.toRoute<TransferClientRoute>()

        TransferGroupClientsScreen(
            groupId = route.groupId,
            onBackPressed = onBackPressed,
            onTransferSuccess = onTransferSuccess,
        )
    }
}