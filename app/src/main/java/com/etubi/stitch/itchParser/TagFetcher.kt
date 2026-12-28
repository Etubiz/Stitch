package com.etubi.stitch.itchParser

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.jsoup.HttpStatusException
import org.jsoup.Jsoup
import kotlin.time.Duration.Companion.milliseconds

class TagFetcher {
//    suspend fun fetchTags(): List<String> =
//        withContext(Dispatchers.IO) {
//            val document = Jsoup.connect("https://itch.io/games/platform-android")
//                .timeout(15000)
//                .get()
//
//            document.select("a[href*=\"/games/tag-\"]")
//                .mapNotNull {
//                    it.text().trim().takeIf(String::isNotEmpty)
//                }
//                .distinct()
//                .sorted()
//        }


    // Does not fetch all tags, will require work
    suspend fun fetchTags(
        url: String = "https://itch.io/games/platform-android"
    ): List<String> = withContext(Dispatchers.IO) {
        val doc = Jsoup.connect(url)
            //.userAgent("Mozilla/5.0 (compatible; ItchTagFetcher/1.0)")
            .timeout(10_000)
            .get()

        val tagRegex = Regex("""/tag-([a-z0-9-]+)$""")

        doc.select("a[href*=\"/tag-\"]")
            .mapNotNull { link ->
                val href = link.attr("href").substringBefore("?")
                val match = tagRegex.find(href) ?: return@mapNotNull null
                val name = link.text().trim()
                val slug = match.groupValues[1]
                if (name.isNotEmpty()) slug to name else null
            }
            .toMap() // deduplicates by slug
            .values
            .toList()
            .sorted()
    }
}