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
        "navigation" to "Maps",
        "app store" to "Play Store",
        "playstore" to "Play Store",
        "google play" to "Play Store"
    )

    /**
     * Returns every installed app that plausibly matches [query], best match first.
     * The caller should try them in order, so a match that cannot be launched falls through to the next.
     */
    fun candidates(query: String): List<InstalledApp> {

        val normalized = aliases[query.lowercase().trim()] ?: query

        val scored = AppCache.getApps()
            .map { app ->
                // The package's last segment (for example "youtube") can match when the label does not.
                val packageScore = FuzzyMatcher.score(normalized, app.packageName.substringAfterLast('.')) - 10
                app to maxOf(FuzzyMatcher.score(normalized, app.appName), packageScore)
            }
            .filter { it.second >= MIN_SCORE }
            .sortedByDescending { it.second }

        Log.d(
            "Zora-Resolver",
            "Query=$query Normalized=$normalized Candidates=${scored.size}"
        )

        return scored.map { it.first }
    }

    private companion object {

        const val MIN_SCORE = 20

    }
}
