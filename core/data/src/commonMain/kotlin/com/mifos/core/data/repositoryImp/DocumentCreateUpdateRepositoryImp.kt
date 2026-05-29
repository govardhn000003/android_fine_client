/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.data.repositoryImp

import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.EKycUploadResponse
import com.mifos.core.common.utils.asDataStateFlow
import com.mifos.core.data.repository.DocumentCreateUpdateRepository
import com.mifos.core.network.GenericResponse
import com.mifos.core.network.datamanager.DataManagerDocument
import io.ktor.client.request.forms.MultiPartFormDataContent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Created by Aditya Gupta on 16/08/23.
 */
class DocumentCreateUpdateRepositoryImp(
    private val dataManagerDocument: DataManagerDocument,
) : DocumentCreateUpdateRepository {

    override suspend fun createDocument(
        entityType: String,
        entityId: Int,
        file: MultiPartFormDataContent,
    ): Flow<DataState<GenericResponse>> = flow {
        emit(
            dataManagerDocument.createDocument(entityType, entityId, file),
        )
    }.asDataStateFlow()


/*
    override suspend fun updateDocument(
        entityType: String,
        entityId: Int,
        documentId: Int,
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        name: String,
        description: String,
    ): Flow<DataState<GenericResponse>> = flow {

        emit(
            dataManagerDocument.updateDocument(
                entityType = entityType,
                entityId = entityId,
                documentId = documentId,
                fileBytes = fileBytes,
                fileName = fileName,
                mimeType = mimeType,
                name = name,
                description = description,
            )
        )

    }.asDataStateFlow()
*/

    override suspend fun updateDocument(
        entityType: String,
        entityId: Int,
        documentId: Int,
        file: MultiPartFormDataContent,
    ): Flow<DataState<GenericResponse>> = flow {

        emit(
            dataManagerDocument.updateDocument(
                entityType,
                entityId,
                documentId,
                file,
            )
        )

    }.asDataStateFlow()

    /*override suspend fun createMultipleDocuments(
        entityType: String,
        entityId: Int,
        files: MultiPartFormDataContent,
    ): Flow<DataState<GenericResponse>> = flow {
        emit(
            dataManagerDocument.createMultipleDocuments(entityType,entityId, files),
        )
    }.asDataStateFlow()*/
    // createMultipleDocuments

/*    override suspend fun createMultipleDocuments(
        entityType: String,
        entityId: Int,
        files: MultiPartFormDataContent,
    ): Flow<DataState<Flow<DataState<EKycUploadResponse>>>> = flow {  //  GenericResponse → EKycUploadResponse
        emit(
            dataManagerDocument.createMultipleDocuments(entityType, entityId, files),
        )
    }.asDataStateFlow()*/

    override suspend fun createMultipleDocuments(
        entityType: String,
        entityId: Int,
        files: MultiPartFormDataContent,
    ): Flow<DataState<EKycUploadResponse>> {  //  Clean return type
        //  Return directly — no flow { } wrapping needed
        // because dataManagerDocument already returns Flow<DataState<EKycUploadResponse>>
        return dataManagerDocument.createMultipleDocuments(entityType, entityId, files)
    }
}
