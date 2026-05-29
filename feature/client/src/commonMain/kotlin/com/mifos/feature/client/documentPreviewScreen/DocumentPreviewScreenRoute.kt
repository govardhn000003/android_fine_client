/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.client.documentPreviewScreen

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data class DocumentPreviewScreenRoute(val clientId: Int,
                                      val documentId: Int)

fun NavGraphBuilder.createDocumentPreviewRoute(
    navigateBack: () -> Unit,
    documentRejected: () -> Unit,
) {
    composable<DocumentPreviewScreenRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<DocumentPreviewScreenRoute>()

        val viewModel: DocumentPreviewScreenViewModel =
            koinViewModel(parameters = {
                parametersOf(route.clientId, route.documentId)
            })

        DocumentPreviewScreen(
            navigateBack = navigateBack,
            documentRejected = documentRejected,
            viewmodel = viewModel
        )
    }
    /*composable<DocumentPreviewScreenRoute> {
        DocumentPreviewScreen(
            navigateBack = navigateBack,
            documentRejected = documentRejected,
        )
    }*/
}

fun NavController.navigateToDocumentPreviewRoute(clientId: Int,
                                                 documentId: Int) {
    this.navigate(DocumentPreviewScreenRoute(clientId = clientId,
        documentId = documentId))
}

// Click From Documents List, Id is Required.
fun NavController.navigateToDocumentIdPreviewRoute(
    clientId: Int,
    documentId: Int
) {
    navigate(DocumentPreviewScreenRoute(clientId, documentId))
}