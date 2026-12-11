package com.projectzora.llm.parser

object JsonCleaner {

    /**
     * Returns the first complete top-level JSON object in [text].
     * Braces inside string literals are ignored. If no complete object is found,
     * the text from the first '{' onward is returned so the caller's parser can report the failure.
     */
    fun extract(text: String): String {

        val start = text.indexOf('{')

        if (start == -1)
            return text

        var depth = 0
        var inString = false
        var escaped = false

        for (i in start until text.length) {

            val c = text[i]

            if (inString) {

                when {
                    escaped -> escaped = false
                    c == '\\' -> escaped = true
                    c == '"' -> inString = false
                }
                continue

            }

            when (c) {

                '"' -> inString = true

                '{' -> depth++

                '}' -> {

                    depth--

                    if (depth == 0) {

                        return text.substring(start, i + 1)

                    }

                }

            }

        }

        return text.substring(start)

    }

}