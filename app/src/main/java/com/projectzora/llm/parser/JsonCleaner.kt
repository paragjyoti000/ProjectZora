package com.projectzora.llm.parser

object JsonCleaner {

    fun extract(text: String): String {

        val start = text.indexOf('{')

        if (start == -1)
            return text

        var braces = 0
        var end = start

        for (i in start until text.length) {

            when (text[i]) {

                '{' -> braces++

                '}' -> {

                    braces--

                    if (braces == 0) {

                        end = i
                        break

                    }

                }

            }

        }

        return text.substring(start, end + 1)

    }

}