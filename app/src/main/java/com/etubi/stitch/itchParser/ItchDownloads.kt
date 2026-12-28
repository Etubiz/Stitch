package com.etubi.stitch.itchParser


import android.content.Context
import android.content.Intent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.jsoup.Connection
import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.collections.filter
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class DownloadsViewModel(private val url: String) : ViewModel() {
    var downloads by mutableStateOf<ItchDownloads?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    init { load() }

    fun load() {
        viewModelScope.launch {
            error = null
            try {
                downloads = ItchDownloads.load(url)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Couldn't load downloads"
            }
        }
    }
}

data class ItchUpload(
    val id: String,
    val name: String,
    val size: String,
    val isAndroid: Boolean,
    val date: LocalDateTime?,
)//: Serializable

val ItchUploadSaver = Saver<ItchUpload?, List<Any>>(
    save = { upload ->
        if (upload == null) {
            listOf(false)
        } else {
            listOf(
                true,
                upload.id,
                upload.name,
                upload.size,
                upload.isAndroid,
                upload.date?.toString() ?: ""
            )
        }
    },
    restore = { saved ->
        if (saved[0] == false) {
            null
        } else {
            ItchUpload(
                id = saved[1] as String,
                name = saved[2] as String,
                size = saved[3] as String,
                isAndroid = saved[4] as Boolean,
                date = (saved[5] as? String)
                    ?.takeIf { it.isNotEmpty() }
                    ?.let(LocalDateTime::parse)
            )
        }
    }
)

class ItchDownloads(
    private val session: Connection,
    private val gameUrl: String,
    private val csrf: String,
    private val downloadPageUrl: String?,
    val uploads: List<ItchUpload>,
) {
    // Newest by date if every APK shows one, otherwise by upload id (ids increase over time).
    val newestAndroid: ItchUpload?
        get() {
            val android = uploads.filter { it.isAndroid }
            return if (android.all { it.date != null }) android.maxByOrNull { it.date!! }
            else android.maxByOrNull { it.id.toLongOrNull() ?: 0L }
        }

    // Signed links expire quickly, so call this only when the user taps download.
    suspend fun resolve(upload: ItchUpload): String = withContext(Dispatchers.IO) {
        // Pay-what-you-want: the token in the download page address is not a purchase key,
        // so it must not be sent as one. The session cookies and CSRF token are enough.
        val query = if (downloadPageUrl == null)
            "?source=view_game&as_props=1&after_download_lightbox=true" else ""

        val body = session.newRequest().url("$gameUrl/file/${upload.id}$query")
            .method(Connection.Method.POST)
            .data("csrf_token", csrf)
            .header("X-Requested-With", "XMLHttpRequest")
            .referrer(downloadPageUrl ?: gameUrl)
            .ignoreContentType(true)
            .execute()
            .body()

        val json = JSONObject(body)
        if (json.optBoolean("external")) throw IOException("This file is hosted outside itch.io")
        json.optString("url").ifEmpty {
            val reason = json.optJSONArray("errors")?.join(", ") ?: "no link returned"
            throw IOException("itch.io refused the download: $reason")
        }
    }

    companion object {
        suspend fun load(url: String): ItchDownloads = withContext(Dispatchers.IO) {
            val gameUrl = url.substringBefore('?').substringBefore('#').trimEnd('/')
            val session = Jsoup.newSession().timeout(20_000) // keeps cookies between requests

            var doc = session.newRequest().url(gameUrl).get()
            var csrf = doc.csrfToken()
            var downloadPageUrl: String? = null

            // Pay-what-you-want: the "No thanks, just take me to the downloads" route.
            // Paid games return no url here, so nothing is ever bought.
            if (doc.selectFirst(".buy_btn") != null) {
                val link = runCatching {
                    JSONObject(session.post("$gameUrl/download_url", csrf)).optString("url")
                }.getOrDefault("")

                if (link.isNotEmpty()) {
                    doc = session.newRequest().url(link).get()
                    csrf = doc.csrfToken()
                    downloadPageUrl = link
                }
            }

            val uploads = doc.select(".upload_list_widget .upload").mapNotNull(::parseUpload)
            ItchDownloads(session, gameUrl, csrf, downloadPageUrl, uploads)
        }

        private fun org.jsoup.nodes.Document.csrfToken(): String =
            selectFirst("meta[name=csrf_token]")?.attr("value")
                ?: throw IOException("No CSRF token on page")

        private fun Connection.post(url: String, csrf: String): String =
            newRequest().url(url)
                .method(Connection.Method.POST)
                .data("csrf_token", csrf)
                .ignoreContentType(true) // response is JSON
                .execute()
                .body()

        private fun parseUpload(el: Element): ItchUpload? {
            val id = el.selectFirst("[data-upload_id]")?.attr("data-upload_id") ?: return null
            val name = el.selectFirst(".upload_name .name")
                ?.let { it.attr("title").ifBlank { it.text() } }
                ?: "File $id"

            return ItchUpload(
                id = id,
                name = name,
                size = el.selectFirst(".file_size")?.text().orEmpty(),
                isAndroid = el.selectFirst(".icon-android") != null ||
                        name.endsWith(".apk", ignoreCase = true),
                date = el.select("abbr[title]").mapNotNull { parseDate(it.attr("title")) }
                    .maxOrNull(),
            )
        }

        private val dateRegex = Regex("""\d{1,2} [A-Za-z]+ \d{4} @ \d{1,2}:\d{2}""")
        private val dateFormat = DateTimeFormatter.ofPattern("d MMMM yyyy '@' H:mm", Locale.ENGLISH)

        private fun parseDate(text: String): LocalDateTime? = dateRegex.find(text)?.let {
            runCatching { LocalDateTime.parse(it.value, dateFormat) }.getOrNull()
        }
    }
}

// Streams to the app cache under the server's file name.
suspend fun downloadFile(
    context: Context,
    url: String,
    fallbackName: String,
    onProgress: (Float?) -> Unit,
): File = withContext(Dispatchers.IO) {
    val dir = File(context.cacheDir, "apks").apply { mkdirs() }
    dir.listFiles()?.forEach { it.delete() } // leftovers from earlier downloads
    val connection = URL(url).openConnection() as HttpURLConnection
    try {
        if (connection.responseCode != 200) throw IOException("HTTP ${connection.responseCode}")
        val name = connection.getHeaderField("Content-Disposition")
            ?.let { Regex("filename=\"?([^\";]+)").find(it)?.groupValues?.get(1) }
            ?: fallbackName
        val file = File(dir, name.substringAfterLast('/'))
        val total = connection.contentLengthLong

        connection.inputStream.use { input ->
            file.outputStream().use { output ->
                val buffer = ByteArray(64 * 1024)
                var done = 0L
                while (true) {
                    ensureActive()
                    val read = input.read(buffer)
                    if (read < 0) break
                    output.write(buffer, 0, read)
                    done += read
                    onProgress(if (total > 0) done.toFloat() / total else null)
                }
            }
        }
        file
    } finally {
        connection.disconnect()
    }
}

fun isApk(context: Context, file: File): Boolean =
    context.packageManager.getPackageArchiveInfo(file.path, 0) != null

fun installApk(context: Context, file: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    context.startActivity(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}