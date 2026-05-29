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

import androidclient.feature.client.generated.resources.Res
import androidclient.feature.client.generated.resources.error_document_size_exceeded
import androidclient.feature.client.generated.resources.unknown_error
import androidx.lifecycle.viewModelScope
import com.mifos.core.common.utils.DataState
import com.mifos.core.ui.util.BaseViewModel
import com.mifos.feature.client.DocumentSelectAndUploadRepository
import com.mifos.feature.client.EntityDocumentState
import com.mifos.feature.client.utils.openPdfWithDefaultExternalApp
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.extension
import io.github.vinceglb.filekit.readBytes
import io.github.vinceglb.filekit.size
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class DocumentPreviewScreenViewModel(
    private val documentSelectAndUploadRepository: DocumentSelectAndUploadRepository,
) : BaseViewModel<
        DocumentPreviewState,
        DocumentPreviewEvent,
        DocumentPreviewScreenAction,
        >(DocumentPreviewState()) {

    private val documentSelectAndUploadFlow =
        documentSelectAndUploadRepository.entityDocumentStateMutableStateFlow

    init {
        updateDocumentPreviewStateReactively()
    }

    override fun handleAction(action: DocumentPreviewScreenAction) {
        when (action) {

            DocumentPreviewScreenAction.DismissBottomSheet -> {
                mutableStateFlow.update {
                    it.copy(showBottomSheet = false)
                }
            }

            DocumentPreviewScreenAction.NavigateBack -> {
                //  FIX: Do NOT update step before navigating back
                // This was triggering reactive update in AddDocumentViewModel
                sendEvent(DocumentPreviewEvent.OnNavigateBack)
            }

            DocumentPreviewScreenAction.PickFromFile -> {
                pickFromFiles()
            }

            DocumentPreviewScreenAction.PickFromGallery -> {
                pickFromGallery()
            }

            DocumentPreviewScreenAction.RejectDocument -> {
                //  FIX: Navigate back FIRST, then reset
                // Resetting before navigation was clearing AddDocumentScreen state
                sendEvent(DocumentPreviewEvent.OnDocumentRejected)
                //  Reset AFTER sending navigation event
                documentSelectAndUploadRepository.resetStateAndRefresh()
            }

            DocumentPreviewScreenAction.SubmitClicked -> {
                //  FIX: Do NOT update step here — it triggers
                // updateAddDocumentStateReactively() in AddDocumentViewModel
                // which clears the screen state causing "No file selected"

                //  Just navigate back — AddDocumentViewModel keeps its state
                sendEvent(DocumentPreviewEvent.OnNavigateBack)

                //  Update step AFTER navigation event — order matters
                documentSelectAndUploadRepository.updateStep(
                    EntityDocumentState.Step.VIEW,
                )
            }

            DocumentPreviewScreenAction.UpdateNew -> {
                mutableStateFlow.update {
                    it.copy(showBottomSheet = true)
                }
            }

            DocumentPreviewScreenAction.UseMoreOptions -> {}
        }
    }

    private fun pickFromGallery() {
        viewModelScope.launch {
            documentSelectAndUploadRepository.selectImageFromGallery()
                .collect { dataState ->
                    when (dataState) {
                        is DataState.Error -> {
                            mutableStateFlow.update {
                                it.copy(showBottomSheet = false)
                            }
                            errorDialogState(dataState.message)
                        }

                        DataState.Loading -> {
                            loadingDialogState()
                        }

                        is DataState.Success -> {
                            nullDialogState()
                            dataState.data?.let { platformFile ->
                                mutableStateFlow.update {
                                    it.copy(showBottomSheet = false)
                                }

                                if (platformFile.size() > 1048576L) {
                                    errorDialogState(
                                        getString(Res.string.error_document_size_exceeded),
                                    )
                                    return@collect
                                }

                                //  Read bytes once and store
                                val bytes = platformFile.readBytes()

                                documentSelectAndUploadRepository.updateEntityDocument(
                                    platformFile, clientId = 0,
                                )

                                mutableStateFlow.update {
                                    it.copy(documentBytes = bytes)
                                }

                                // ✅ Determine next step based on current step
                                val currentStep = documentSelectAndUploadFlow.first().step
                                documentSelectAndUploadRepository.updateStep(
                                    if (currentStep == EntityDocumentState.Step.PREVIEW) {
                                        EntityDocumentState.Step.UPDATE_PREVIEW
                                    } else {
                                        EntityDocumentState.Step.PREVIEW
                                    },
                                )
                            }
                        }
                    }
                }
        }
    }

    private fun pickFromFiles() {
        viewModelScope.launch {
            documentSelectAndUploadRepository.selectDocumentFromFile()
                .collect { dataState ->
                    when (dataState) {
                        is DataState.Error -> {
                            mutableStateFlow.update {
                                it.copy(showBottomSheet = false)
                            }
                            errorDialogState(dataState.message)
                        }

                        DataState.Loading -> {
                            loadingDialogState()
                        }

                        is DataState.Success -> {
                            nullDialogState()
                            dataState.data?.let { platformFile ->
                                mutableStateFlow.update {
                                    it.copy(showBottomSheet = false)
                                }

                                if (platformFile.size() > 1048576L) {
                                    errorDialogState(
                                        getString(Res.string.error_document_size_exceeded),
                                    )
                                    return@collect
                                }

                                // ✅ Read bytes once
                                val bytes = platformFile.readBytes()

                                mutableStateFlow.update {
                                    it.copy(
                                        platformFile = platformFile,
                                        documentBytes = bytes,
                                    )
                                }

                                documentSelectAndUploadRepository.updateEntityDocument(
                                    platformFile, clientId = 0,
                                )

                                if (platformFile.extension == "pdf") {
                                    documentSelectAndUploadRepository.updateStep(
                                        EntityDocumentState.Step.VIEW,
                                    )
                                    sendAction(DocumentPreviewScreenAction.SubmitClicked)
                                } else {
                                    val currentStep = documentSelectAndUploadFlow.first().step
                                    documentSelectAndUploadRepository.updateStep(
                                        if (currentStep == EntityDocumentState.Step.PREVIEW) {
                                            EntityDocumentState.Step.UPDATE_PREVIEW
                                        } else {
                                            EntityDocumentState.Step.PREVIEW
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
        }
    }

    private fun updateDocumentPreviewStateReactively() {
        viewModelScope.launch {
            documentSelectAndUploadFlow.collect { entityState ->

                // ✅ FIX: Skip reset signals — don't react when repository is reset
                // This prevents clearing preview screen state unnecessarily
                if (entityState.entityDocument == null &&
                    entityState.step == EntityDocumentState.Step.ADD
                ) {
                    return@collect
                }

                // ✅ Read bytes only when document actually changed
                val bytes = if (entityState.entityDocument != null &&
                    entityState.entityDocument != state.platformFile
                ) {
                    entityState.entityDocument.readBytes()
                } else {
                    state.documentBytes  // ✅ Keep existing bytes if no change
                }

                mutableStateFlow.update { currentState ->
                    currentState.copy(
                        step = entityState.step,
                        // ✅ Keep existing file if new one is null
                        platformFile = entityState.entityDocument
                            ?: currentState.platformFile,
                        documentBytes = bytes,
                        documentType = entityState.entityDocument?.let {
                            getDocumentType(it.extension)
                        } ?: currentState.documentType,  // ✅ Keep existing type
                    )
                }

                // ✅ PDF preview only when step is PREVIEW
                entityState.entityDocument?.let { file ->
                    if (file.extension == "pdf" &&
                        entityState.step == EntityDocumentState.Step.PREVIEW
                    ) {
                        previewPdfInExternalApp(file)
                    }
                }
            }
        }
    }

    private fun previewPdfInExternalApp(platformFile: PlatformFile) {
        viewModelScope.launch {
            loadingDialogState()
            try {
                openPdfWithDefaultExternalApp(platformFile)
                nullDialogState()
            } catch (e: Exception) {
                errorDialogState(e.message ?: getString(Res.string.unknown_error))
            }
        }
    }

    private fun nullDialogState() {
        mutableStateFlow.update { it.copy(dialogState = null) }
    }

    private fun errorDialogState(message: String) {
        mutableStateFlow.update {
            it.copy(
                dialogState = DocumentPreviewState.DialogState.Error(message),
            )
        }
    }

    private fun loadingDialogState() {
        mutableStateFlow.update {
            it.copy(dialogState = DocumentPreviewState.DialogState.Loading)
        }
    }
}

// ✅ No changes needed below — kept as is
data class DocumentPreviewState(
    val platformFile: PlatformFile? = null,
    val showBottomSheet: Boolean = false,
    val documentType: DocumentType? = null,
    val dialogState: DialogState? = null,
    val step: EntityDocumentState.Step = EntityDocumentState.Step.PREVIEW,
    val documentBytes: ByteArray? = null,
) {
    sealed interface DialogState {
        data object Loading : DialogState
        data class Error(val message: String) : DialogState
    }
}

sealed interface DocumentPreviewScreenAction {
    object NavigateBack : DocumentPreviewScreenAction
    object RejectDocument : DocumentPreviewScreenAction
    object SubmitClicked : DocumentPreviewScreenAction
    object UpdateNew : DocumentPreviewScreenAction
    object DismissBottomSheet : DocumentPreviewScreenAction
    object PickFromGallery : DocumentPreviewScreenAction
    object PickFromFile : DocumentPreviewScreenAction
    object UseMoreOptions : DocumentPreviewScreenAction
}

sealed interface DocumentType {
    data class Image(val extension: String) : DocumentType
    data object Pdf : DocumentType
    object Binary : DocumentType
}

private fun getDocumentType(extension: String): DocumentType? {
    return when (extension) {
        "pdf" -> DocumentType.Pdf
        "png", "jpeg", "jpg" -> DocumentType.Image(extension)
        else -> DocumentType.Binary
    }
}

sealed interface DocumentPreviewEvent {
    object OnNavigateBack : DocumentPreviewEvent
    object OnDocumentRejected : DocumentPreviewEvent
}


/*
class DocumentPreviewScreenViewModel(
    private val documentSelectAndUploadRepository: DocumentSelectAndUploadRepository,
) : BaseViewModel<
    DocumentPreviewState,
    DocumentPreviewEvent,
    DocumentPreviewScreenAction,
    >(DocumentPreviewState()) {

    private val documentSelectAndUploadFlow =
        documentSelectAndUploadRepository.entityDocumentStateMutableStateFlow

    init {
        updateDocumentPreviewStateReactively()
    }

    override fun handleAction(action: DocumentPreviewScreenAction) {
        when (action) {
            DocumentPreviewScreenAction.DismissBottomSheet -> {
                mutableStateFlow.update {
                    it.copy(showBottomSheet = false)
                }
            }

            DocumentPreviewScreenAction.NavigateBack -> {
                documentSelectAndUploadRepository.updateStep(EntityDocumentState.Step.VIEW)
                sendEvent(DocumentPreviewEvent.OnNavigateBack)
            }
            DocumentPreviewScreenAction.PickFromFile -> {
                pickFromFiles()
            }
            DocumentPreviewScreenAction.PickFromGallery -> {
                pickFromGallery()
            }
            DocumentPreviewScreenAction.RejectDocument -> {
                documentSelectAndUploadRepository.resetStateAndRefresh()
                sendEvent(DocumentPreviewEvent.OnDocumentRejected)
            }
            DocumentPreviewScreenAction.SubmitClicked -> {
                    // Updating Doc't State from "Preview" to the "View" (normal Add Screen State.),
                documentSelectAndUploadRepository.updateStep(
                    EntityDocumentState.Step.VIEW,
                )
                sendEvent(DocumentPreviewEvent.OnNavigateBack)
            }
            DocumentPreviewScreenAction.UpdateNew -> {
                mutableStateFlow.update {
                    it.copy(showBottomSheet = true)
                }
            }
            DocumentPreviewScreenAction.UseMoreOptions -> {}
        }
    }

    private fun pickFromGallery() {
        viewModelScope.launch {
            documentSelectAndUploadRepository.selectImageFromGallery()
                .collect { dataState ->
                    when (dataState) {
                        is DataState.Error -> {
                            mutableStateFlow.update {
                                it.copy(showBottomSheet = false)
                            }
                            errorDialogState(dataState.message)
                        }
                        DataState.Loading -> {
                            loadingDialogState()
                        }
                        is DataState.Success -> {
                            nullDialogState()
                            dataState.data?.let { platformFile ->
                                mutableStateFlow.update {
                                    it.copy(showBottomSheet = false)
                                }
                                // 1MB File size check.
                                if (platformFile.size() > 1048576L) {
                                    mutableStateFlow.update {
                                        it.copy(
                                            dialogState = DocumentPreviewState
                                                .DialogState.Error(getString(Res.string.error_document_size_exceeded)),
                                        )
                                    }
                                } else {
                                    documentSelectAndUploadRepository.updateEntityDocument(
                                        platformFile, clientId = 0
                                    )
                                    mutableStateFlow.update {
                                        it.copy(documentBytes = platformFile.readBytes())
                                    }
                                    if (documentSelectAndUploadFlow.first().step == EntityDocumentState.Step.PREVIEW) {
                                        documentSelectAndUploadRepository.updateStep(EntityDocumentState.Step.UPDATE_PREVIEW)
                                    } else {
                                        documentSelectAndUploadRepository.updateStep(EntityDocumentState.Step.PREVIEW)
                                    }
                                }
                            }
                        }
                    }
                }
        }
    }

    private fun pickFromFiles() {
        viewModelScope.launch {
            documentSelectAndUploadRepository.selectDocumentFromFile()
                .collect { dataState ->
                    when (dataState) {
                        is DataState.Error -> {
                            mutableStateFlow.update {
                                it.copy(showBottomSheet = false)
                            }
                            errorDialogState(dataState.message)
                        }
                        DataState.Loading -> {
                            loadingDialogState()
                        }
                        is DataState.Success -> {
                            nullDialogState()
                            dataState.data?.let { platformFile ->
                                mutableStateFlow.update {
                                    it.copy(showBottomSheet = false)
                                }
                                when {
                                    platformFile.size() > 1048576L -> {
                                        mutableStateFlow.update {
                                            it.copy(
                                                dialogState = DocumentPreviewState
                                                    .DialogState.Error(getString(Res.string.error_document_size_exceeded)),
                                            )
                                        }
                                    }
                                    else -> {
                                        mutableStateFlow.update {
                                            it.copy(
                                                platformFile = platformFile,
                                                documentBytes = platformFile.readBytes(),
                                            )
                                        }
                                            // It stores the new file in
                                        documentSelectAndUploadRepository.updateEntityDocument(
                                            platformFile, clientId = 0
                                        )
                                        if (platformFile.extension == "pdf") {
                                            documentSelectAndUploadRepository.updateStep(EntityDocumentState.Step.VIEW)
                                                // Sending User Action to "handleAction" method.
                                            sendAction(DocumentPreviewScreenAction.SubmitClicked)
                                        } else {
                                            if (documentSelectAndUploadFlow.first().step == EntityDocumentState.Step.PREVIEW) {
                                                documentSelectAndUploadRepository.updateStep(EntityDocumentState.Step.UPDATE_PREVIEW)
                                            } else {
                                                documentSelectAndUploadRepository.updateStep(EntityDocumentState.Step.PREVIEW)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
        }
    }

    private fun updateDocumentPreviewStateReactively() {
        viewModelScope.launch {
            documentSelectAndUploadFlow.collect { state ->
                mutableStateFlow.update {
                    it.copy(
                        step = state.step,
                        platformFile = state.entityDocument,
                        documentBytes = state.entityDocument?.readBytes(),
                        documentType = getDocumentType(state.entityDocument?.extension ?: ""),
                    )
                }
                state.entityDocument?.let {
                    if (it.extension == "pdf" && (state.step == EntityDocumentState.Step.PREVIEW)) {
                        previewPdfInExternalApp(it)
                    }
                }
            }
        }
    }
    private fun previewPdfInExternalApp(platformFile: PlatformFile) {
        viewModelScope.launch {
            loadingDialogState()
            try {
                openPdfWithDefaultExternalApp(platformFile)
                nullDialogState()
            } catch (e: Exception) {
                errorDialogState(e.message ?: getString(Res.string.unknown_error))
            }
        }
    }

    private fun nullDialogState() {
        mutableStateFlow.update {
            it.copy(dialogState = null)
        }
    }

    private fun errorDialogState(message: String) {
        mutableStateFlow.update {
            it.copy(
                dialogState = DocumentPreviewState.DialogState.Error(message),
            )
        }
    }

    private fun loadingDialogState() {
        mutableStateFlow.update {
            it.copy(dialogState = DocumentPreviewState.DialogState.Loading)
        }
    }
}

data class DocumentPreviewState(
    val platformFile: PlatformFile? = null,
    val showBottomSheet: Boolean = false,
    val documentType: DocumentType? = null,
    val dialogState: DialogState? = null,
    val step: EntityDocumentState.Step = EntityDocumentState.Step.PREVIEW,
    val documentBytes: ByteArray? = null,
) {
    sealed interface DialogState {
        data object Loading : DialogState
        data class Error(val message: String) : DialogState
    }
}

sealed interface DocumentPreviewScreenAction {
    object NavigateBack : DocumentPreviewScreenAction
    object RejectDocument : DocumentPreviewScreenAction
    object SubmitClicked : DocumentPreviewScreenAction
    object UpdateNew : DocumentPreviewScreenAction
    object DismissBottomSheet : DocumentPreviewScreenAction
    object PickFromGallery : DocumentPreviewScreenAction
    object PickFromFile : DocumentPreviewScreenAction
    object UseMoreOptions : DocumentPreviewScreenAction
}

sealed interface DocumentType {
    data class Image(val extension: String) : DocumentType
    data object Pdf : DocumentType
    object Binary : DocumentType
}

private fun getDocumentType(extension: String): DocumentType? {
    return if (extension == "pdf") {
        DocumentType.Pdf
    } else if (
        extension == "png" ||
        extension == "jpeg" ||
        extension == "jpg"
    ) {
        DocumentType.Image(extension)
    }
    else {
        DocumentType.Binary
    }
}

sealed interface DocumentPreviewEvent {
    object OnNavigateBack : DocumentPreviewEvent
    object OnDocumentRejected : DocumentPreviewEvent
}
*/
