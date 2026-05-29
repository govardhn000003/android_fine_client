package com.mifos.feature.client.clientEkycAdd

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable
data class AddEkycRoute(val clientId: Int = -1)

// Navigation Entry in Nav Graph.
fun NavGraphBuilder.addEkycGraphRoute(
    navController: NavController,
    navigateBack: () -> Unit,
    navigateToDocumentPreview: (Int, Int) -> Unit,
) {
    composable<AddEkycRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<AddEkycRoute>()
        //val clientId = route.clientId

        AddEKycScreen(
            clientId = route.clientId,
            navController = navController,
            navigateBack = navigateBack,
            navigateToDocumentPreviewScreen = { clientId, documentId ->
                navigateToDocumentPreview(clientId, documentId)  // ✅ pass both
            },
        )
    }
}

// Add Navigation Helper (NavController extension)
// ✅ Works with Compose back stack

fun NavController.navigateToAddEkycRoute(clientId: Int) {
    navigate(AddEkycRoute(clientId = clientId))
}

/*
fun NavController.navigateToAddEkycRoute(clientId: Int) {
    this.navigate(
        AddEkycRoute(clientId = clientId)
    ) {
        this.popUpTo<AddEkycRoute>()
    }

}
*/
