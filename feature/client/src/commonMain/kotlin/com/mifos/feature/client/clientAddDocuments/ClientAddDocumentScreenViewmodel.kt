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

import androidclient.feature.client.generated.resources.Res
import androidclient.feature.client.generated.resources.error_document_size_exceeded
import androidclient.feature.client.generated.resources.no_internet_message
import androidclient.feature.client.generated.resources.unknown_error
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewModelScope
import coil3.util.DebugLogger
import coil3.util.Logger
import com.mifos.core.common.enums.DocumentType
import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.Utils.generateDocumentId
import com.mifos.core.data.util.NetworkMonitor
import com.mifos.core.ui.util.BaseViewModel
import com.mifos.core.ui.util.buildMultiFileMultipart
import com.mifos.core.ui.util.buildSingleFileMultipart
import com.mifos.core.ui.util.createMultiFileMultipart
import com.mifos.core.ui.util.mapPlatformFiles
import com.mifos.core.ui.util.multipartRequestBody
import com.mifos.feature.client.DocumentSelectAndUploadRepository
import com.mifos.feature.client.EntityDocumentState
import com.mifos.feature.client.documentPreviewScreen.DocumentPreviewState
import com.mifos.feature.client.utils.openPdfWithDefaultExternalApp
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.extension
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import io.github.vinceglb.filekit.size
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import kotlin.plus

/*
* ViewModel responsibility
Receives Upload(files, name, description)

Calls uploadMultipleDocuments(...)

Converts files → MultiPartFormDataContent
* */

class ClientAddDocumentScreenViewmodel(
    private val clientId: Int,
    private val networkMonitor: NetworkMonitor,
    private val documentSelectAndUploadRepository: DocumentSelectAndUploadRepository,
) : BaseViewModel<
        ClientAddDocumentScreenState,
        ClientAddDocumentScreenEvents,
        ClientAddDocumentScreenAction,
        >(
    initialState = ClientAddDocumentScreenState(clientId = clientId, isEkycSuccess = false),
) {

    private val entityDocumentStateFlow =
        documentSelectAndUploadRepository.entityDocumentStateMutableStateFlow

    init {
        co.touchlab.kermit.Logger.d(
            "DDDDD",
            Throwable("ReccEved_client::$clientId"),
        )
        updateAddDocumentStateReactively()
    }

    override fun handleAction(action: ClientAddDocumentScreenAction) {
        when (action) {
            ClientAddDocumentScreenAction.AddNewDocument -> {
                mutableStateFlow.update {
                    it.copy(showBottomSheet = true)
                }
            }

            ClientAddDocumentScreenAction.DismissBottomSheet -> {
                mutableStateFlow.update {
                    it.copy(showBottomSheet = false)
                }
            }

            ClientAddDocumentScreenAction.NavigateBack -> {
                sendEvent(ClientAddDocumentScreenEvents.OnNavigateBack)
            }

            ClientAddDocumentScreenAction.PickFromFiles -> {
                pickFromFiles(clientId)
                co.touchlab.kermit.Logger.d(
                    "ReccEved",
                    Throwable("ReccEved_client = $clientId"),
                )
            }

            ClientAddDocumentScreenAction.PickFromGallery -> {
                pickFromGallery(clientId)
            }

            ClientAddDocumentScreenAction.ViewDocument -> {
                if (state.platformFile?.extension == "pdf") {
                    state.platformFile?.let {
                        previewPdfInExternalApp(it)
                    }
                }
                documentSelectAndUploadRepository.updateStep(EntityDocumentState.Step.UPDATE_PREVIEW)
                sendEvent(
                    ClientAddDocumentScreenEvents.OnNavigateToPreviewScreen(
                        clientId = clientId,        // ✅ pass clientId from VM
                        documentId = 0,              // ✅ pass documentId (0 for new/preview)
                    ),
                )
            }

            is ClientAddDocumentScreenAction.UpdateDescription -> {
                mutableStateFlow.update {
                    it.copy(enteredDocumentDescription = action.text)
                }
            }

            ClientAddDocumentScreenAction.UpdateDocument -> {
                updateDocument()
            }

            is ClientAddDocumentScreenAction.UpdateFileName -> {
                mutableStateFlow.update {
                    it.copy(enteredFileName = action.text)
                }
            }

            ClientAddDocumentScreenAction.UploadDocument -> {
                uploadDocument(false)
            }

            ClientAddDocumentScreenAction.UseMoreOptions -> {}

            is ClientAddDocumentScreenAction.UploadFiles -> {
                //uploadDocument(true)
                // Below Code for Multi-Files, Req't mismatch Came.
                uploadMultipleDocuments(
                    files = action.files,
                    name = action.name,
                    description = "Personal Documents",//action.description
                )

            }

            is ClientAddDocumentScreenAction.RemovePickedFile -> {
                mutableStateFlow.update {
                    it.copy(
                        selectedFiles = it.selectedFiles - action.type,
                        // Keep file
                        selectedFileNames = it.selectedFileNames - action.type, // UI name only
                    )

                }
            }

            is ClientAddDocumentScreenAction.AddPickedFile -> {
                mutableStateFlow.update {
                    it.copy(
                        selectedFiles = it.selectedFiles + (action.type to action.file),
                        // Keep file
                        selectedFileNames = it.selectedFileNames + (action.type to action.file.name), // UI name only
                    )
                }
            }

            is ClientAddDocumentScreenAction.DocType -> {
                mutableStateFlow.update {
                    it.copy(currentDocType = action.type)
                }
            }

            ClientAddDocumentScreenAction.PickFromFilesForPreview -> {
                pickFromFiles1(clientId)
            }

            ClientAddDocumentScreenAction.PickFromGalleryForPreview -> {
                pickFromGallery1(clientId)
            }
        }
    }

    // private
    private fun pickFromGallery(clientId: Int) {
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

                        /*is DataState.Success -> {
                            nullDialogState()
                            dataState.data?.let { platformFile ->
                                mutableStateFlow.update {
                                    it.copy(showBottomSheet = false)
                                }
                                if (platformFile.size() > 1048576L) {
                                    mutableStateFlow.update {
                                        it.copy(
                                            dialogState = ClientAddDocumentScreenState
                                                .DialogState.Error(
                                                    getString(Res.string.error_document_size_exceeded),
                                                ),
                                        )
                                    }
                                } else {
                                    mutableStateFlow.update {
                                        it.copy(dialogState = null)
                                    }
                                    documentSelectAndUploadRepository.updateStep(EntityDocumentState.Step.PREVIEW)
                                    documentSelectAndUploadRepository.updateEntityDocument(
                                        platformFile,
                                    )

                                    val type = state.currentDocType   // we'll add this next
                                    if (type != null) {
                                        onFilePicked(type, platformFile)
                                    }
                                    // After File Selection Success, Showing the "Preview Screen"
                                    sendEvent(ClientAddDocumentScreenEvents.OnNavigateToPreviewScreen)
                                }
                            }
                        }*/

                        is DataState.Success -> {
                            nullDialogState()
                            dataState.data?.let { platformFile ->

                                mutableStateFlow.update {
                                    it.copy(showBottomSheet = false)
                                }

                                if (platformFile.size() > 5242880L) {
                                    errorDialogState(getString(Res.string.error_document_size_exceeded))
                                    return@collect
                                }

                                // ✅ THIS IS THE KEY LINE
                                val type = state.currentDocType   // we'll add this next
                                if (type != null) {
                                    print("selecteeed_DocType: $type")
                                    onFilePicked(type, platformFile)
                                }

                                //  DO NOT navigate to preview for EKYC
                                //  DO NOT call updateEntityDocument()
                            }
                        }
                    }
                }
        }
    }

    // private
    private fun pickFromFiles(clientId: Int) {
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
                                if (platformFile.size() > 5242880L) {
                                    mutableStateFlow.update {
                                        it.copy(
                                            dialogState = ClientAddDocumentScreenState
                                                .DialogState.Error(
                                                    getString(Res.string.error_document_size_exceeded),
                                                ),
                                        )
                                    }
                                } else {
                                    mutableStateFlow.update {
                                        it.copy(dialogState = null)
                                    }
                                    documentSelectAndUploadRepository.updateEntityDocument(
                                        platformFile, clientId,
                                    )
                                    if (platformFile.extension == "pdf") {
                                        documentSelectAndUploadRepository.updateStep(
                                            EntityDocumentState.Step.VIEW,
                                        )
                                    } else {

                                        documentSelectAndUploadRepository.updateStep(
                                            EntityDocumentState.Step.ADD,
                                        )

                                        val type = state.currentDocType   // we'll add this next
                                        if (type != null) {
                                            onFilePicked(type, platformFile)
                                        }
                                        //sendEvent(ClientAddDocumentScreenEvents.OnNavigateToPreviewScreen)
                                    }
                                }
                            }
                        }
                    }
                }
        }
    }

    // Newly Added by Govardhan.
    private fun pickFromFiles1(clientId: Int) {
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
                                if (platformFile.size() > 5242880L) {
                                    mutableStateFlow.update {
                                        it.copy(
                                            dialogState = ClientAddDocumentScreenState
                                                .DialogState.Error(
                                                    getString(Res.string.error_document_size_exceeded),
                                                ),
                                        )
                                    }
                                } else {
                                    mutableStateFlow.update {
                                        it.copy(dialogState = null)
                                    }
                                    documentSelectAndUploadRepository.updateEntityDocument(
                                        platformFile, clientId,
                                    )
                                    if (platformFile.extension == "pdf") {
                                        documentSelectAndUploadRepository.updateStep(
                                            EntityDocumentState.Step.VIEW,
                                        )
                                    } else {

                                        documentSelectAndUploadRepository.updateStep(
                                            EntityDocumentState.Step.PREVIEW,
                                        )

                                        val type = state.currentDocType   // we'll add this next
                                        if (type != null) {
                                            onFilePicked(type, platformFile)
                                        }
                                        sendEvent(
                                            ClientAddDocumentScreenEvents.OnNavigateToPreviewScreen(
                                                clientId = clientId,        //  pass clientId from VM
                                                documentId = 0,              //  pass documentId (0 for new/preview)
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
        }
    }


    // Single FIle Upload
    private fun uploadDocument(isMultiFilesUploading: Boolean) {
        viewModelScope.launch {
            val isConnected = observerNetwork()
            when (isConnected) {
                true -> {
                    //Interacting with Interface Methods.
                    documentSelectAndUploadRepository.uploadDocument(
                        state.enteredFileName,
                        state.enteredDocumentDescription,
                    ).collect { dataState ->
                        when (dataState) {
                            is DataState.Error -> {
                                errorDialogState(dataState.message)
                            }

                            DataState.Loading -> {
                                loadingDialogState()
                            }

                            is DataState.Success -> {
                                //  ADD LOG to confirm this block is reached
                                co.touchlab.kermit.Logger.d(
                                    "ToastDebug",
                                    Throwable("UploadSuccess—sending toast event")
                                )
                                sendEvent(
                                    ClientAddDocumentScreenEvents.OnShowToast(
                                        "Document added successfully, we will verify it"
                                    )
                                )

                                nullDialogState()
                                documentSelectAndUploadRepository.resetStateAndRefresh()
                                sendEvent(ClientAddDocumentScreenEvents.OnNavigateBack)
                            }
                        }
                    }
                }

                false -> {
                    errorDialogState(getString(Res.string.no_internet_message))
                }
            }
        }
    }

    private fun uploadMultipleDocuments(
        files: List<PlatformFile>,
        name: String,
        description: String,
    ) {
        if (files.isEmpty()) {
            errorDialogState("Please select at least one document")
            return
        }

        viewModelScope.launch {

            // 1️⃣ Network check
            if (!observerNetwork()) {
                errorDialogState(getString(Res.string.no_internet_message))
                return@launch
            }

            loadingDialogState()

            try {
                // 2️⃣ Generate documentId → DID@2222222
                //val documentId = generateDocumentId()

                // 3️⃣ Convert PlatformFile → (fileName, ByteArray)
                val multipartFiles: List<Pair<String, ByteArray>> =
                    files.map { file ->
                        name to file.readBytes()
                    }
                co.touchlab.kermit.Logger.d(
                    "FFCount",
                    Throwable("Selected files count = ${files.size}"),
                )
                files.forEachIndexed { index, file ->
                    co.touchlab.kermit.Logger.d(
                        "MultiUpload",
                        Throwable("File[$index] name=${file.name}, size=${file.size()}, ext=${file.extension}"),
                    )
                }

                // 5️⃣ Call repository MULTI upload
                documentSelectAndUploadRepository
                    .uploadMultipleDocuments(
                        files = files,//multiPart = multiPart,
                        description = description,
                        clientId = this@ClientAddDocumentScreenViewmodel.clientId
                    )
                    .collect { dataState ->
                        when (dataState) {
                            DataState.Loading -> loadingDialogState()

                            is DataState.Error -> {
/*                                val userMessage = if (
                                    dataState.message.contains("400") ||
                                    dataState.message.contains("NoTransformationFound") ||
                                    dataState.message.contains("SourceByteReadChannel")
                                ) {
                                    "Please upload a valid Document with less than 5MB"
                                } else {
                                    dataState.message
                                }
                                nullDialogState()
                                sendEvent(ClientAddDocumentScreenEvents.OnShowToast(userMessage))
                                */

                                nullDialogState() //  This clears the error dialog state — keeps submit button enabled
                                sendEvent(
                                    ClientAddDocumentScreenEvents.OnShowToast(
                                        dataState.message
                                        //dataState.exception.message ?: "Upload failed"
                                    )
                                )
                                //errorDialogState(dataState.message)
                            }

                            is DataState.Success -> {
                                nullDialogState()
                                //  ADD this line — sends toast event before navigating back:
                                sendEvent(
                                    ClientAddDocumentScreenEvents.OnShowToast(
                                        "Documents uploaded successfully"
                                    )
                                )
                                state.isEkycSuccess = true
                                //  Wait for snackbar to show, then navigate back:
                                kotlinx.coroutines.delay(200L)
                                documentSelectAndUploadRepository.resetStateAndRefresh()
                                sendEvent(ClientAddDocumentScreenEvents.OnNavigateBack)
                            }
                        }
                    }

            } catch (e: Exception) {
                errorDialogState(e.message ?: "Multiple document upload failed")
            }
        }
    }

    private fun onFilePicked(type: DocumentType, file: PlatformFile) {
        mutableStateFlow.update {
            it.copy(
                selectedFiles = it.selectedFiles + (type to file),
                selectedFileNames = it.selectedFileNames + (type to file.name),  // ← NEW
            )
        }
    }


    // private
    private fun updateDocument() {

        viewModelScope.launch {
            val isConnected = observerNetwork()
            when (isConnected) {
                true -> {
                    documentSelectAndUploadRepository.updateDocument(
                        state.enteredFileName,
                        state.enteredDocumentDescription,
                    ).collect { dataState ->
                        when (dataState) {
                            is DataState.Error -> {
                                errorDialogState(dataState.message)
                            }

                            DataState.Loading -> {
                                loadingDialogState()
                            }

                            is DataState.Success -> {
                                nullDialogState()
                                documentSelectAndUploadRepository.resetStateAndRefresh()
                                sendEvent(ClientAddDocumentScreenEvents.OnNavigateBack)
                            }
                        }
                    }
                }

                false -> {
                    errorDialogState(getString(Res.string.no_internet_message))
                }
            }
        }
    }

    private suspend fun observerNetwork() = networkMonitor.isOnline.first()

    private fun updateAddDocumentStateReactively() {
        viewModelScope.launch {
            entityDocumentStateFlow.collect { entityState ->

                // ✅ If entityDocument is null = repository was reset
                // Do NOT update screen state in this case
                if (entityState.entityDocument == null &&
                    entityState.step == EntityDocumentState.Step.ADD
                ) {
                    return@collect   // ✅ Skip reset signals
                }

                mutableStateFlow.update { currentState ->
                    currentState.copy(
                        // ✅ Only update platformFile if new file exists
                        platformFile = entityState.entityDocument
                            ?: currentState.platformFile,

                        // ✅ Only update name if new name exists
                        pickedDocumentName = entityState.entityDocument?.name
                            ?: currentState.pickedDocumentName,

                        // ✅ Only update step if moving forward, not backward
                        step = when {
                            entityState.step == EntityDocumentState.Step.ADD
                                    && currentState.step != EntityDocumentState.Step.ADD ->
                                currentState.step   // ✅ keep current step, ignore reset

                            else -> entityState.step
                        },

                        submitMode = entityState.submitMode,
                    )
                }

                /*
                                mutableStateFlow.update {
                                    it.copy(
                                        platformFile = state.entityDocument,
                                        pickedDocumentName = state.entityDocument?.name ?: "",
                                        step = if (state.step == EntityDocumentState.Step.ADD)
                                            EntityDocumentState.Step.ADD
                                        else
                                            it.step,
                                        */
                /*step = state.step*//*

                        submitMode = state.submitMode,
                    )
                }
*/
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
                dialogState = ClientAddDocumentScreenState.DialogState.Error(message),
            )
        }
    }

    private fun loadingDialogState() {
        mutableStateFlow.update {
            it.copy(dialogState = ClientAddDocumentScreenState.DialogState.Loading)
        }
    }
    // User-Defined method

    // When Preview Screen Opens
    private fun pickFromGallery1(clientId: Int) {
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
                                if (platformFile.size() > 5242880L) {
                                    mutableStateFlow.update {
                                        it.copy(
                                            dialogState = ClientAddDocumentScreenState
                                                .DialogState.Error(
                                                    getString(Res.string.error_document_size_exceeded),
                                                ),
                                        )
                                    }
                                } else {
                                    mutableStateFlow.update {
                                        it.copy(dialogState = null)
                                    }
                                    documentSelectAndUploadRepository.updateStep(EntityDocumentState.Step.PREVIEW)
                                    documentSelectAndUploadRepository.updateEntityDocument(
                                        platformFile, clientId,
                                    )

                                    val type = state.currentDocType   // we'll add this next
                                    if (type != null) {
                                        onFilePicked(type, platformFile)
                                    }
                                    // After File Selection Success, Showing the "Preview Screen"
                                    sendEvent(
                                        ClientAddDocumentScreenEvents.OnNavigateToPreviewScreen(
                                            clientId = clientId,        //  pass clientId from VM
                                            documentId = 0,              //  pass documentId (0 for new/preview)
                                        ),
                                    )
                                }
                            }
                        }

                    }
                }
        }
    }

    /* 4️⃣ Build MULTI-file multipart /*documentId = documentId,*/
                val multiPart = createMultiFileMultipart(
                    files = files.map { it.name to it.readBytes() },
                    description = description,
                )
*/

}

data class ClientAddDocumentScreenState(
    /*val selectedFiles: List<PlatformFile> = emptyList()*/
    val selectedFiles: Map<DocumentType, PlatformFile> = emptyMap(),
    val selectedFileNames: Map<DocumentType, String> = emptyMap(),  // ← NEW
    var clientId: Int = 0,
    val currentDocType: DocumentType? = null,
    val platformFile: PlatformFile? = null,
    val documentAccepted: Boolean = false,
    val pickedDocumentName: String = "",
    val isNetworkAvailable: Boolean = false,
    val enteredDocumentDescription: String = "",
    val enteredFileName: String = "",
    val dialogState: DialogState? = null,
    val showBottomSheet: Boolean = false,
    val step: EntityDocumentState.Step = EntityDocumentState.Step.ADD,
    val submitMode: EntityDocumentState.SubmitMode = EntityDocumentState.SubmitMode.UPLOAD,
    val documentBytes: ByteArray? = null,
    var isEkycSuccess: Boolean
) {
    sealed interface DialogState {
        data object Loading : DialogState
        data class Error(val message: String) : DialogState
    }
}

sealed interface ClientAddDocumentScreenAction {

    data object NavigateBack : ClientAddDocumentScreenAction
    data object AddNewDocument : ClientAddDocumentScreenAction
    data class DocType(val type: DocumentType) : ClientAddDocumentScreenAction
    data object DismissBottomSheet : ClientAddDocumentScreenAction
    data object UploadDocument : ClientAddDocumentScreenAction
    data object UpdateDocument : ClientAddDocumentScreenAction
    data class AddPickedFile(
        val type: DocumentType,
        val file: PlatformFile,
    ) : ClientAddDocumentScreenAction

    data class RemovePickedFile(val type: DocumentType) : ClientAddDocumentScreenAction
    data object PickFromGallery : ClientAddDocumentScreenAction
    data object PickFromFiles : ClientAddDocumentScreenAction
    data object PickFromGalleryForPreview : ClientAddDocumentScreenAction
    data object PickFromFilesForPreview : ClientAddDocumentScreenAction
    data object UseMoreOptions : ClientAddDocumentScreenAction
    data object ViewDocument : ClientAddDocumentScreenAction
    data class UpdateFileName(val text: String) : ClientAddDocumentScreenAction
    data class UpdateDescription(val text: String) : ClientAddDocumentScreenAction

    /*data class SetCurrentDocType(
        val type: DocumentType
    ) : ClientAddDocumentScreenAction
*/
    data class UploadFiles(
        val files: List<PlatformFile>,
        val name: String,
        val description: String,
    ) : ClientAddDocumentScreenAction
    /*data class ConfirmPickedFile(
        val type: DocumentType,
        val file: PlatformFile
    ) : ClientAddDocumentScreenAction*/
}

sealed interface ClientAddDocumentScreenEvents {
    object OnNavigateBack : ClientAddDocumentScreenEvents
    data class OnNavigateToPreviewScreen(
        val clientId: Int,       //  carry clientId
        val documentId: Int,      //  carry documentId
    ) : ClientAddDocumentScreenEvents
    // ✅ ADD THIS
    data class OnShowToast(
        val message: String
    ) : ClientAddDocumentScreenEvents
}


