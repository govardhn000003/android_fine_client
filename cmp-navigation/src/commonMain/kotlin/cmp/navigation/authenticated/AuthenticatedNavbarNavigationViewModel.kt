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

import androidx.lifecycle.viewModelScope
import cmp.navigation.authenticated.AuthenticatedNavBarEvent.AuthenticatedNavbarUiState
import com.mifos.core.data.util.NetworkMonitor
import com.mifos.core.ui.util.BaseViewModel
import com.mifos.feature.auth.domain.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class AuthenticatedNavbarNavigationViewModel(
    networkMonitor: NetworkMonitor,
    private val logoutUseCase: LogoutUseCase,
) : BaseViewModel<Unit, AuthenticatedNavBarEvent, AuthenticatedNavBarAction>(
    initialState = Unit,
) {
   // You are NOT passing LogoutUseCase manually anywhere.
   //It is injected automatically by Koin when "This View-Model " is created.
    // 🔹 Backing state (mutable, internal)
    private val _uiState = MutableStateFlow(
        AuthenticatedNavbarUiState()
    )

    // 🔹 Public immutable state (observed by UI)
    val uiState: StateFlow<AuthenticatedNavbarUiState> =
        _uiState.asStateFlow()

    val isOffline = networkMonitor.isOnline
        .map(Boolean::not)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    override fun handleAction(action: AuthenticatedNavBarAction) {
        when (action) {
            AuthenticatedNavBarAction.SearchTabClick -> handleSearchTabClicked()

            AuthenticatedNavBarAction.ClientTabClick -> handleClientTabClicked()

            AuthenticatedNavBarAction.CenterTabClick -> handleCenterTabClicked()

            AuthenticatedNavBarAction.GroupTabClick -> handleGroupsTabClicked()
            AuthenticatedNavBarAction.LogoutClick -> {
                _uiState.update {
                    it.copy(showLogoutDialog = true)
                }
            }
        }
    }

    private fun handleSearchTabClicked() {
        sendEvent(AuthenticatedNavBarEvent.NavigateToSearchScreen)
    }

    private fun handleClientTabClicked() {
        sendEvent(AuthenticatedNavBarEvent.NavigateToClientScreen)
    }

    private fun handleCenterTabClicked() {
        sendEvent(AuthenticatedNavBarEvent.NavigateToCenterScreen)
    }

    private fun handleGroupsTabClicked() {
        sendEvent(AuthenticatedNavBarEvent.NavigateToGroupScreen)
    }

    // Logout Related Helper Functions.
    // 🔹 Called when dialog is dismissed
    fun onLogoutDialogDismiss() {
        _uiState.update {
            it.copy(showLogoutDialog = false)
        }
    }

    // 🔹 Called when user confirms logout
    fun onLogoutConfirmed() {
        _uiState.update {
            it.copy(showLogoutDialog = false)
        }

        // TODO:
        //sendEvent(AuthenticatedNavBarEvent.LogoutSuccess)
        viewModelScope.launch {
            logoutUseCase()
            sendEvent(AuthenticatedNavBarEvent.LogoutSuccess)
        }
        // 1. Clear user session / token
        // 2. Emit logout navigation event (RootNavState.Auth)

    }

}

internal sealed class AuthenticatedNavBarAction {

    data object SearchTabClick : AuthenticatedNavBarAction()

    data object ClientTabClick : AuthenticatedNavBarAction()

    data object CenterTabClick : AuthenticatedNavBarAction()

    data object GroupTabClick : AuthenticatedNavBarAction()

    data object LogoutClick : AuthenticatedNavBarAction()

}

internal sealed class AuthenticatedNavBarEvent {

    abstract val tab: AuthenticatedNavBarTabItem

    data object NavigateToSearchScreen : AuthenticatedNavBarEvent() {
        override val tab: AuthenticatedNavBarTabItem = AuthenticatedNavBarTabItem.SearchTab
    }

    data object NavigateToClientScreen : AuthenticatedNavBarEvent() {
        override val tab: AuthenticatedNavBarTabItem = AuthenticatedNavBarTabItem.ClientTab
    }

    data object NavigateToCenterScreen : AuthenticatedNavBarEvent() {
        override val tab: AuthenticatedNavBarTabItem = AuthenticatedNavBarTabItem.CentersTab
    }

    data object NavigateToGroupScreen : AuthenticatedNavBarEvent() {
        override val tab: AuthenticatedNavBarTabItem = AuthenticatedNavBarTabItem.GroupsTab
    }
        // Logout
    data class AuthenticatedNavbarUiState(
        val showLogoutDialog: Boolean = false,
            // ADD THIS, Flag variable.
        val isGroupUpdated: Boolean = false
    )

    data object LogoutSuccess : AuthenticatedNavBarEvent() {
        override val tab: AuthenticatedNavBarTabItem
            get() = TODO("Not yet implemented")
    }

    //GROUP_UPDATED Event
    //  ADD THIS
    object GroupUpdated : AuthenticatedNavBarEvent() {
        override val tab: AuthenticatedNavBarTabItem
            get() = TODO("Not yet implemented")
    }

}
