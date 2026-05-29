/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.feature.client

import androidclient.feature.client.generated.resources.Res
import androidclient.feature.client.generated.resources.default_preview_pdf_name
import androidclient.feature.client.generated.resources.error_document_not_found
import androidclient.feature.client.generated.resources.error_failed_to_get_document_type
import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.EKycUploadResponse
import com.mifos.core.common.utils.FileKitUtil
import com.mifos.core.data.repository.DocumentCreateUpdateRepository
import com.mifos.core.data.repository.DocumentListRepository
import com.mifos.core.network.GenericResponse
import com.mifos.feature.client.utils.createDocumentRequestBody
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.statement.readRawBytes
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.compose.resources.getString

class DocumentSelectAndUploadRepositoryImpl(
    private val documentsRepository: DocumentListRepository,
    private val documentDialogRepository: DocumentCreateUpdateRepository,
) : DocumentSelectAndUploadRepository {
    override val entityDocumentStateMutableStateFlow = MutableStateFlow(EntityDocumentState())

    override fun selectImageFromGallery(
        dialogTitle: String,
    ) = FileKitUtil.pickImage(dialogTitle)

    override fun selectDocumentFromFile(dialogTitle: String) = FileKitUtil.pickFile(dialogTitle)

    override fun downloadDocumentAndCache() = flow {
        emit(DataState.Loading)
        val state = entityDocumentStateMutableStateFlow.first()
        val response = documentsRepository.downloadDocument(
            entityType = when (state.entityType) {
                EntityDocumentState.EntityType.Clients -> "clients"
                EntityDocumentState.EntityType.Loans -> "loans"
                EntityDocumentState.EntityType.EKyc -> "clients"
            },
            entityId = state.entityId,
            documentId = state.documentId,
        ).first { it !is DataState.Loading }

        if (response is DataState.Error) {
            emit(DataState.Error(Exception(response.message)))
            return@flow
        } else {
            response.data?.let { httpResponse ->
                val byte = httpResponse.readRawBytes()
                val extension = httpResponse.headers["Content-Type"]?.split('/')?.last()
                    ?: throw Exception(getString(Res.string.error_failed_to_get_document_type))
                FileKitUtil.writeFileToCache(
                    getString(Res.string.default_preview_pdf_name),
                    extension,
                    byte,
                ).collect { writeState ->
                    if (writeState !is DataState.Loading) {
                        emit(writeState)
                    }
                }
            } ?: emit(DataState.Error(Exception("Received null data.")))
        }
    }

    override suspend fun deleteDocument() = runCatching {
        val state = entityDocumentStateMutableStateFlow.first()

        documentsRepository.removeDocument(
            entityType = when (state.entityType) {
                EntityDocumentState.EntityType.Clients -> "clients"
                EntityDocumentState.EntityType.Loans -> "loans"
                EntityDocumentState.EntityType.EKyc -> "clients"
            },
            entityId = state.entityId,
            documentId = state.documentId,
        )
    }

    override fun uploadDocument(
        documentName: String,
        description: String,
    ) = flow {
        emit(DataState.Loading)
        try {
            val state = entityDocumentStateMutableStateFlow.first()

            val multiPartFormDataContent = getMultiPartFormDataContent(
                documentName,
                description,
            )
            val result = documentDialogRepository.createDocument(
                entityType = when (state.entityType) {
                    EntityDocumentState.EntityType.Clients -> "clients"
                    EntityDocumentState.EntityType.Loans -> "loans"
                    EntityDocumentState.EntityType.EKyc -> "clients"
                },
                entityId = state.entityId,
                file = multiPartFormDataContent,
            ).first { it !is DataState.Loading }
            emit(result)
        } catch (e: Exception) {
            emit(DataState.Error(e))
        }
    }

    override fun updateDocument(
        documentName: String,
        description: String,
    ) = flow {
        emit(DataState.Loading)
        try {
            val state = entityDocumentStateMutableStateFlow.first()

            val multiPartFormDataContent = getMultiPartFormDataContent(
                documentName,
                description,
            )
            val result = documentDialogRepository.updateDocument(
                entityType = when (state.entityType) {
                    EntityDocumentState.EntityType.Clients -> "clients"
                    EntityDocumentState.EntityType.Loans -> "loans"
                    EntityDocumentState.EntityType.EKyc -> "clients"
                },
                entityId = state.entityId,
                documentId = state.documentId,
                file = multiPartFormDataContent,
            ).first { it !is DataState.Loading }
            emit(result)
        } catch (e: Exception) {
            emit(DataState.Error(e))
        }
    }

    // createMultipleDocuments

    private suspend fun getMultiPartFormDataContent(
        documentName: String,
        description: String,
    ): MultiPartFormDataContent {
        return try {
            val state = entityDocumentStateMutableStateFlow.first()
            createDocumentRequestBody(
                documentFile = state.entityDocument ?: throw IllegalStateException(
                    getString(Res.string.error_document_not_found),
                ),
                name = documentName,
                description = description,
            )
        } catch (e: Exception) {
            throw e
        }
    }

    override fun updateEntityDocument(platformFile: PlatformFile,clientId: Int) {
        entityDocumentStateMutableStateFlow.update {
            it.copy(entityDocument = platformFile, entityId = clientId)
        }
    }

    override fun updateStep(step: EntityDocumentState.Step) {
        entityDocumentStateMutableStateFlow.update {
            it.copy(step = step)
        }
    }

    override fun changeSubmitMode(submitMode: EntityDocumentState.SubmitMode) {
        entityDocumentStateMutableStateFlow.update {
            it.copy(submitMode = submitMode)
        }
    }

    override fun resetStateAndRefresh() {
        entityDocumentStateMutableStateFlow.update {
            it.copy(
                entityType = EntityDocumentState.EntityType.Clients,
                doARefresh = true,
                entityDocument = null,
                submitMode = EntityDocumentState.SubmitMode.UPLOAD,
                documentPreviewedAndAccepted = false,
                step = EntityDocumentState.Step.ADD,
            )
        }
    }

    override fun resetRefreshState() {
        entityDocumentStateMutableStateFlow.update {
            it.copy(doARefresh = false)
        }
    }


    /* 06-04-26
    override suspend fun uploadMultipleDocuments(
        clientId: Int,
        files: List<PlatformFile>,
        description: String,
    ): Flow<DataState<GenericResponse>> = flow {
        emit(DataState.Loading)

        try {
            val state = entityDocumentStateMutableStateFlow.first()
            val multipart = buildMultiFileMultipart(
                files = files,
                description = description
            )
            val result = documentDialogRepository
                .createMultipleDocuments(
                    entityType = when (state.entityType) {
                        EntityDocumentState.EntityType.Clients -> "clients"
                        EntityDocumentState.EntityType.Loans -> "loans"
                        EntityDocumentState.EntityType.EKyc -> "clients"
                    },
                    entityId = clientId,
                    file = multipart
                )
                .first { it !is DataState.Loading }

            //  Handle the result here instead of blindly emitting
            when (result) {
                is DataState.Error -> {
                    val errorMessage = result.message
                    val isBadRequest = errorMessage.contains("400") ||
                            errorMessage.contains("NoTransformationFound") ||
                            errorMessage.contains("SourceByteReadChannel") ||
                            errorMessage.contains("BadRequest")

                    if (isBadRequest) {
                        emit(DataState.Error((Exception("Please upload a valid Document."))))
                    } else {
                        emit(DataState.Error(Exception(errorMessage)))
                    }
                }
                is DataState.Success -> {
                    val response = result.data

                    // ✅ Extract "status" from dynamic map
                    val status = response.responseFields
                        ?.get("status")
                        ?.jsonPrimitive
                        ?.contentOrNull  // → "SUCCESS" or "FAILED"

                    when (status) {
                        "FAILED" -> {
                            // ✅ Extract "message" field → "PAN verification failed"
                            val failureMessage = response.responseFields["message"]
                                ?.jsonPrimitive
                                ?.contentOrNull
                                ?: response.responseFields["reason"]
                                    ?.jsonPrimitive
                                    ?.contentOrNull
                                ?: "Document verification failed"

                            emit(DataState.Error(Exception(failureMessage)))
                        }
                        "SUCCESS" -> {
                            // ✅ Genuine success — emit as-is
                            emit(result)
                        }
                        else -> {
                            // ✅ Unknown status — emit as-is
                            //emit(result)
                        }
                    }
                }
                *//*is DataState.Success -> emit(result)*//*
                DataState.Loading -> { *//* already filtered above *//* }
            }

        } catch (e: Exception) {
            val isBadRequest = e.message?.contains("400") == true ||
                    e.message?.contains("NoTransformationFound") == true ||
                    e.message?.contains("SourceByteReadChannel") == true ||
                    e is io.ktor.client.call.NoTransformationFoundException

            if (isBadRequest) {
                emit(DataState.Error((Exception("Please upload a valid Document.")))) // with less than 5MB
            } else {
                emit(DataState.Error(Exception(e.message ?: "Upload failed")))
            }
        }
    }
*/

    override suspend fun uploadMultipleDocuments(
        clientId: Int,
        files: List<PlatformFile>,
        description: String,
    ): Flow<DataState<EKycUploadResponse>> = flow {
        emit(DataState.Loading)

        try {
            val state = entityDocumentStateMutableStateFlow.first()
            //val state = entityDocumentStateMutableStateFlow.collect {  }()
            val multipart = buildMultiFileMultipart(
                files = files,
                description = description
            )

            // ✅ Use collect instead of .first{} — avoids AbortFlowException
            documentDialogRepository
                .createMultipleDocuments(
                    entityType = when (state.entityType) {
                        EntityDocumentState.EntityType.Clients -> "clients"
                        EntityDocumentState.EntityType.Loans -> "loans"
                        EntityDocumentState.EntityType.EKyc -> "clients"
                    },
                    entityId = clientId,
                    file = multipart
                )
                .collect { result ->
                    when (result) {
                        DataState.Loading -> { /* skip */ }

                        is DataState.Error -> {
                            val errorMessage = result.message
                            val isBadRequest = errorMessage.contains("400") ||
                                    errorMessage.contains("NoTransformationFound") ||
                                    errorMessage.contains("SourceByteReadChannel") ||
                                    errorMessage.contains("BadRequest")

                            if (isBadRequest) {
                                emit(DataState.Error(Exception("Please upload a valid Document.")))
                            } else {
                                emit(DataState.Error(Exception(errorMessage)))
                            }
                        }

                        is DataState.Success -> {
                            val response = result.data

                            // ✅ Direct field access
                            when (response.status) {
                                "FAILED" -> {
                                    val failureMessage = response.message
                                        ?: response.reason
                                        ?: "Document verification failed"
                                    emit(DataState.Error(Exception(failureMessage)))
                                }
                                "SUCCESS" -> {
                                    emit(result) // ✅ Genuine success
                                }
                                else -> {
                                    emit(DataState.Error(Exception("Unknown response status")))
                                }
                            }
                        }
                    }
                }

        } catch (e: Exception) {
            val isBadRequest = e.message?.contains("400") == true ||
                    e.message?.contains("NoTransformationFound") == true ||
                    e.message?.contains("SourceByteReadChannel") == true ||
                    e is io.ktor.client.call.NoTransformationFoundException

            if (isBadRequest) {
                emit(DataState.Error(Exception("Please upload a valid Document.")))
            } else {
                emit(DataState.Error(Exception(e.message ?: "Upload failed")))
            }
        }
    }

    suspend fun buildMultiFileMultipart(
        files: List<PlatformFile>,
        description: String,
    ): MultiPartFormDataContent {

        // ✅ STEP 1: Read bytes in suspend context
        val fileParts: List<Pair<String, ByteArray>> =
            files.map { file ->
                file.name to file.readBytes()
            }

        // ✅ STEP 2: Build multipart (NON-sUSPEND zone)
        return MultiPartFormDataContent(
            formData {
                fileParts.forEach { (fileName, bytes) ->
                    append(
                        key = "files",
                        value = bytes,
                        headers = Headers.build {
                            append(
                                HttpHeaders.ContentDisposition,
                                "filename=\"$fileName\""
                            )
                            append(
                                HttpHeaders.ContentType,
                                ContentType.Application.OctetStream.toString()
                            )
                        } // form-data; name="files";
                    )
                }
                append("description", description)
            }
        )
    }

    /*override fun uploadMultipleDocuments(
        multiPart: MultiPartFormDataContent
    ): Flow<DataState<GenericResponse>> = flow {

        emit(DataState.Loading)

        try {
            val state = entityDocumentStateMutableStateFlow.first()

            // 1️⃣ Build ONE multipart body containing ALL files . Not Required Here, In Previous step Done.


            // 2️⃣ Call backend API (single request)
            val result = documentDialogRepository
                .createMultipleDocuments(
                    entityType = when (state.entityType) {
                        EntityDocumentState.EntityType.Clients -> "clients"
                        EntityDocumentState.EntityType.Loans -> "loans"
                        EntityDocumentState.EntityType.EKyc -> "ekyc"
                    },
                    entityId = state.entityId,
                    documentId = 0, // not used for create
                    file = multiPart
                )
                .first { it !is DataState.Loading }

            emit(result)

        } catch (e: Exception) {
            emit(DataState.Error(e))
        }
    }
*/
}
