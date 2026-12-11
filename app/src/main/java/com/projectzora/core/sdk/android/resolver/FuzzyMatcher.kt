package com.projectzora.core.sdk.android.resolver

object FuzzyMatcher {

    fun score(query: String, target: String): Int {

        val q = normalize(query)
        val t = normalize(target)

        if (q.isEmpty() || t.isEmpty()) return 0

        if (q == t) return 100

        if (t.contains(q)) return 90

        if (t.length >= 3 && q.contains(t)) return 80

        val common = words(query).intersect(words(target).toSet()).size

        return common * 20
    }

    // Ignores spaces and punctuation so "app store" matches "AppStore".
    private fun normalize(text: String): String =
        text.lowercase().filter { it.isLetterOrDigit() }

    private fun words(text: String): Set<String> =
        text.lowercase().split(Regex("[^a-z0-9]+")).filter { it.isNotEmpty() }.toSet()
}
