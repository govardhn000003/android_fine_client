/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package cmp.navigation.authenticated

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navOptions
import com.mifos.feature.auth.navigation.navigateToLogin
import kotlinx.serialization.Serializable

@Serializable
data object AuthenticatedNavbar

internal fun NavController.navigateToAuthenticatedNavBar(navOptions: NavOptions? = null) {
    navigate(route = AuthenticatedNavbar, navOptions = navOptions)
}

internal fun NavGraphBuilder.authenticatedNavbarGraph(
    navController: NavController, // ROOT controller //onDrawerItemClick: (String) -> Unit,
    navigateToDocumentScreen: (Int, String) -> Unit,
) {
    composable<AuthenticatedNavbar> {
        AuthenticatedNavbarNavigationScreen(
            onDrawerItemClick = { route ->
                navController.navigate(route) {
                    launchSingleTop = true
                } },
            navigateToDocumentScreen = navigateToDocumentScreen,
            onLogout = {
                //  THIS is the real Login navigation
                navController.navigateToLogin(
                    navOptions {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                )
            },
        )
    }
}
