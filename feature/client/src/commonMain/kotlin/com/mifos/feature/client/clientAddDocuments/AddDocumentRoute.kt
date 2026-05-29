/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.client.clientAddDocuments

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable
data class AddDocumentRoute(val clientId: Int)

fun NavGraphBuilder.clientAddDocumentGraphRoute(
    navController: NavController,
    navigateBack: () -> Unit,
    navigateToDocumentPreview: (Int, Int) -> Unit,
) {
    composable<AddDocumentRoute> { backStackEntry ->

        // ✅ Extract route from backStackEntry
        val route = backStackEntry.toRoute<AddDocumentRoute>()

        ClientAddDocumentsScreen(
            clientId = route.clientId,  // Passing Client ID.
            navController = navController,
            navigateBack = navigateBack,
            navigateToDocumentPreviewScreen = { clientId, documentId ->  //  receive both arguments.
        navigateToDocumentPreview(clientId, documentId)          // ✅ pass both
    },
        )
    }
}

fun NavController.navigateToClientAddDocumentRoute(clientId: Int) {
    this.navigate(AddDocumentRoute(clientId = clientId)) {
        this.popUpTo<AddDocumentRoute>()
    }
}
