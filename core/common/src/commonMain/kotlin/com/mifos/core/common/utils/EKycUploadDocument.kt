package com.mifos.core.common.utils

import io.github.vinceglb.filekit.PlatformFile

data class EKycUploadDocument(val documentTypeId: Long,
                              val file: PlatformFile)
