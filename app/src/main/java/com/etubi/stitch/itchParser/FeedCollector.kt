package com.etubi.stitch.itchParser

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream

//<item>
//<guid>https://baltverge.itch.io/skillwarz</guid>
//<title>SkillWarz [Free] [Shooter] [Android]</title>
//<plainTitle>SkillWarz</plainTitle>
//<imageurl>
//https://img.itch.zone/aW1nLzIzMjI0NTYyLnBuZw==/315x250%23c/U%2F7UWe.png
//</imageurl>
//<price>$0.00</price>
//<currency>USD</currency>
//<link>https://baltverge.itch.io/skillwarz</link>
//<description>
//<img src="https://img.itch.zone/aW1nLzIzMjI0NTYyLnBuZw==/315x250%23c/U%2F7UWe.png" alt="SkillWarz"/>
//</description>
//<pubDate>Tue, 05 Jun 2018 16:30:01 GMT</pubDate>
//<createDate>Tue, 05 Jun 2018 16:30:01 GMT</createDate>
//<updateDate>Sat, 12 Dec 2026 13:48:59 GMT</updateDate>
//<platforms>
//<android>yes</android>
//</platforms>
//</item>

@Serializable
data class ItchGame(
    val title: String,
    val tags: List<String>,
    val url: String,
    val description: String,
    val imageUrl: String?,
)

class FeedCollector(private val client: OkHttpClient = OkHttpClient()) {

    suspend fun fetchAndroidGames(page: Int = 1): List<ItchGame> = withContext(Dispatchers.IO) {

        val request = Request.Builder()
            //.url("https://itch.io/games/new-and-popular/free/platform-android.xml?page=$page")
            .url("https://itch.io/games/top-sellers/free/platform-android.xml")
            .header("User-Agent", "MyItchClient/0.1")
            .build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful) { "HTTP ${response.code}" }
            parseFeed(response.body.byteStream())
        }
    }

    private fun parseFeed(input: InputStream): List<ItchGame> {
        val parser = Xml.newPullParser()
        parser.setInput(input, null)

        val games = mutableListOf<ItchGame>()
        var inItem = false
        var title = ""; var tagsString = ""; var link = ""; var desc = ""; var image: String? = null

        // Add dummys
        games += ItchGame(
            "Dummy Game",
            listOf("Tag 1", "Tag 2",  "Tag 3"),
            "",
            "Game description with a few words",
            "")
        
        games += ItchGame(
            "The Parrot Effect",
            listOf("Shooter"),
            "https://rombas.itch.io/the-parrot-effect",
            "The game",
            "https://img.itch.zone/aW1nLzEzNTg4MTkwLnBuZw==/315x250%23c/rHs394.png")

//        games += ItchGame(
//            "Mindustry",
//            listOf("Strategy"),
//            "https://anuke.itch.io/mindustry",
//            "apk file here",
//            "https://img.itch.zone/aW1nLzI2NjkyMjUxLnBuZw==/315x250%23c/ojkigl.png")

        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when {
                    parser.name == "item" -> {
                        inItem = true; title = ""; tagsString = ""; link = ""; desc = ""; image = null
                    }
                    inItem && parser.name == "plainTitle" -> title = parser.nextText()
                    inItem && parser.name == "title" -> tagsString = parser.nextText()
                    inItem && parser.name == "link" -> link = parser.nextText()
                    inItem && parser.name == "description" -> desc = parser.nextText().substringBefore('<')
                    inItem && parser.name == "imageurl" -> image = parser.nextText()
                }
                XmlPullParser.END_TAG -> if (parser.name == "item") {
                    games += ItchGame(title,extractTags(tagsString),  link, desc, image)
                }
            }
            event = parser.next()
        }
        return games
    }

    private fun extractTags(input: String): List<String> {

        var result: List<String> = Regex("""\[([^\]]+)\]""")
            .findAll(input)
            .map { it.groupValues[1] }
            .toList()

        val filteredTags = listOf("Free", "Windows", "macOS", "Linux", "Android")
        result = result.filterNot{ it in filteredTags }
        return result;
    }
}