package com.projectzora.core.sdk.android.resolver

object FuzzyMatcher {

    fun score(query: String, target: String): Int {

        val q = query.lowercase().trim()
        val t = target.lowercase().trim()

        if (q == t) return 100

        if (t.contains(q)) return 90

        if (q.contains(t)) return 80

        val qWords = q.split(" ")
        val tWords = t.split(" ")

        val common = qWords.intersect(tWords.toSet()).size

        return common * 20
    }
}
