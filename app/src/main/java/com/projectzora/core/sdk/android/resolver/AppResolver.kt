package com.projectzora.core.sdk.android.resolver

import android.util.Log
import com.projectzora.core.sdk.android.cache.AppCache
import com.projectzora.core.sdk.android.models.InstalledApp

class AppResolver {

    private val aliases = mapOf(
        "yt" to "YouTube",
        "youtube app" to "YouTube",
        "videos" to "YouTube",
        "browser" to "Chrome",
        "internet" to "Chrome",
        "google chrome" to "Chrome",
        "maps" to "Maps",
        "navigation" to "Maps"
    )

    fun resolve(query: String): InstalledApp? {

        val normalized = aliases[query.lowercase().trim()] ?: query

        val apps = AppCache.getApps()

        val best = apps.maxByOrNull {
            FuzzyMatcher.score(normalized, it.appName)
        }

        Log.d(
            "Zora-Resolver",
            "Query=$query Normalized=$normalized Best=${best?.appName}"
        )

        return if (
            best != null &&
            FuzzyMatcher.score(normalized, best.appName) >= 50
        ) best else null
    }
}
