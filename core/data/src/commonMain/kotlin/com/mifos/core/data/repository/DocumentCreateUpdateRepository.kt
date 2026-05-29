/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.data.repository

import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.EKycUploadDocument
import com.mifos.core.common.utils.EKycUploadResponse
import com.mifos.core.network.GenericResponse
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.util.Platform
import kotlinx.coroutines.flow.Flow

//import io.github.vinceglb.filekit.PlatformFile

/**
 * Created by Aditya Gupta on 16/08/23.
 */
interface DocumentCreateUpdateRepository {

    suspend fun createDocument(
        entityType: String,
        entityId: Int,
        file: MultiPartFormDataContent,
    ): Flow<DataState<GenericResponse>>


    suspend fun updateDocument(
        entityType: String,
        entityId: Int,
        documentId: Int,
        file: MultiPartFormDataContent,
    ): Flow<DataState<GenericResponse>>

/*
    suspend fun updateDocument(
        entityType: String,
        entityId: Int,
        documentId: Int,
        fileBytes: ByteArray,
        fileName: String,
        mimeType: String,
        name: String,
        description: String,
    ): Flow<DataState<GenericResponse>>
*/

    // createMultipleDocuments
    suspend fun createMultipleDocuments(
        entityType: String,
        entityId: Int,
        //documentId: Int,
        file: MultiPartFormDataContent,
    ): Flow<DataState<EKycUploadResponse>>

    interface DocumentRepository {
        suspend fun uploadEkycDocuments(
            clientId: Long,
            documents: List<EKycUploadDocument>,
            name: String,
            description: String,
        )
    }

}
