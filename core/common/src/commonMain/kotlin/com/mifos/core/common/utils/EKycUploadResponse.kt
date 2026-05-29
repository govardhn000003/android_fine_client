package com.mifos.core.common.utils

import kotlinx.serialization.Serializable

@Serializable
data class EKycUploadResponse(
    val status: String? = null,           // "SUCCESS" or "FAILED"
    val message: String? = null,          // "PAN verification failed"
    val reason: String? = null,           // "Invalid PAN / mismatch"
    val uploadedFiles: Int? = null,       // 1
    val savedDocumentIds: List<Int>? = null, // [98]
)

