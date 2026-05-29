package com.mifos.core.network.services

import com.mifos.core.common.utils.DataState
import com.mifos.core.common.utils.EKycUploadResponse
import com.mifos.core.network.GenericResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.flow.Flow

class MultiDocumentService(private val httpClient: HttpClient,
private val baseUrl: String
) {

    suspend fun createMultipleDocuments(
        entityType: String,
        entityId: Int,
        multipart: MultiPartFormDataContent
    ): EKycUploadResponse {
        //Flow<DataState<EKycUploadResponse>>
        return httpClient.post(
            "$baseUrl/documents/$entityType/$entityId/bulk"
        ) {
            setBody(multipart)

            // REQUIRED
            headers {
                append(HttpHeaders.Accept, ContentType.Application.Json.toString())
            }
        }.body()
    }
}