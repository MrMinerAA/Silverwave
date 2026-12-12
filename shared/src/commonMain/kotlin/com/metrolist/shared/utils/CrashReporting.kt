package com.metrolist.shared.utils

import com.metrolist.shared.BuildConfig

// No Silverwave reporting project is configured. Local crash logs remain available.
@Suppress("UNUSED_PARAMETER")
fun isCrashReportingAvailable(appVersion: String = BuildConfig.APP_VERSION): Boolean = false
