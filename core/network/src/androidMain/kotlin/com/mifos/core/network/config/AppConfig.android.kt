package com.mifos.core.network.config

import com.mifos.core.network.BuildConfig

object AppConfig {
}
actual fun getBaseUrl(): String =
    BuildConfig.BASE_URL