/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/android-client/blob/master/LICENSE.md
 */
package com.mifos.core.ui.util

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.extension
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.utils.io.InternalAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext


@OptIn(InternalAPI::class)
suspend fun multipartRequestBody(
    isMultiFile: Boolean,
    file: PlatformFile,
    name: String? = null,
    description: String? = null,
): MultiPartFormDataContent {
    val mimeType = getMimeTypeFromPlatformFile(file)
    val byteArray = file.readBytes()
    return MultiPartFormDataContent(
        formData {
            append(
                "file",
                byteArray,
                Headers.build {
                    append(HttpHeaders.ContentType, mimeType)
                    append(HttpHeaders.ContentDisposition, "filename=\"${file.name}\"")
                },
            )
            name?.let { append("name", it) }
            name?.let { append("fileName", it) }
            description?.let { append("description", it) }
        },
    )
}

fun getMimeTypeFromPlatformFile(file: PlatformFile): String {
    return when (file.extension.lowercase()) {
        "jpeg", "jpg" -> "image/jpeg"
        "png" -> "image/png"
        "pdf" -> "application/pdf"
        "doc" -> "application/msword"
        "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        "xls" -> "application/vnd.ms-excel"
        "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        else -> "application/octet-stream"
    }
}


fun createMultiFileMultipart(
    files: List<Pair<String, ByteArray>>,
    description: String
): MultiPartFormDataContent {

    require(description.isNotBlank()) {
        "description must not be empty"
    }

    return MultiPartFormDataContent(
        formData {
            // REQUIRED
            append("description", description)

            // REQUIRED: repeated "files"
            files.forEach { (fileName, bytes) ->
                append(
                    key = "files",
                    value = bytes,
                    headers = Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg")
                    }
                )
                append("name", description)
                append("fileName", fileName)
            }
            /* append(HttpHeaders.ContentDisposition,
                            "form-data; name=\"files\"; filename=\"$fileName\"")
                            */
        }
    )
}

/*
fun createMultiFileMultipart(
    files: List<Pair<String, ByteArray>>, // (filename, bytes)
    description: String,
): MultiPartFormDataContent {
    return MultiPartFormDataContent(
        formData {
            // description field
            //append("documentId", documentId)
            append("description", description)

            // multiple "files" fields
            files.forEach { (fileName, fileBytes) ->
                append(
                    key = "files",
                    value = fileBytes,
                    headers = Headers.build {
                        append(HttpHeaders.ContentType, "image/jpeg") // or detect
                        append(
                            HttpHeaders.ContentDisposition,
                            "form-data; name=\"files\"; filename=\"$fileName\""
                        )
                    } // form-data; name="files";
                )
                append("fileName", fileName)
                append("name", "cCDD")
            }

        }
    )
}
*/


fun buildMultiFileMultipart(
    name: String,
    description: String,
    files: List<UploadFile>
): MultiPartFormDataContent {

    return MultiPartFormDataContent(
        formData {
            /*if (name.isNotBlank()) {
                append("name", name)
            }*/
            append("name", name)
            append("fileName", name)
            append("description", description)

            files.forEach { file ->
                append(
                    key = "file",                   // SAME key for all files
                    value = file.bytes,
                    headers = Headers.build {
                        append(HttpHeaders.ContentType, file.mimeType)
                        append(
                            HttpHeaders.ContentDisposition,
                            "form-data; name=\"file\"; filename=\"${file.fileName}\""
                        )
                    }
                )
            }
        }
    )
}

suspend fun buildSingleFileMultipart(
    file: PlatformFile,
    name: String,
    description: String?
): MultiPartFormDataContent {

    val bytes = file.readBytes()
    val mimeType = when (file.extension.lowercase()) {
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "pdf" -> "application/pdf"
        else -> "application/octet-stream"
    }

    return MultiPartFormDataContent(
        formData {
            // REQUIRED by Fineract
            append("name", name)

            // Optional
            description?.takeIf { it.isNotBlank() }?.let {
                append("description", it)
            }

            append(
                key = "file",
                value = bytes,
                headers = Headers.build {
                    append(HttpHeaders.ContentType, mimeType)
                    // 🚫 DO NOT set Content-Disposition
                }
            )
        }
    )
}

suspend fun mapPlatformFiles(
    files: List<PlatformFile>
): List<UploadFile> = withContext(Dispatchers.IO) {
    files.map { file ->
        val mimeType = getMimeTypeFromPlatformFile(file)

        UploadFile(
            fileName = file.name,
            mimeType = mimeType, // safe default
            bytes = file.readBytes()               // ✅ suspend OK here
        )
    }
}

data class UploadFile(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray
)


