package com.etubi.stitch.itchParser

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import androidx.core.net.toUri

/** Saved preference value meaning "the public Downloads folder". Otherwise it is a folder Uri. */
const val DOWNLOADS_FOLDER = "downloads"

// Generic type, so Android keeps the file name and extension unchanged
private const val MIME = "application/octet-stream"

suspend fun saveToFolder(context: Context, file: File, folder: String) = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver

    // The folder picker can't select Downloads itself (Android 11+), so MediaStore is used for it
    val useMediaStore = folder == DOWNLOADS_FOLDER && Build.VERSION.SDK_INT >= 29

    val target: Uri = (if (useMediaStore) {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
            put(MediaStore.MediaColumns.MIME_TYPE, MIME)
        }
        resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
    } else {
        val tree = folder.toUri()
        val parent = DocumentsContract.buildDocumentUriUsingTree(
            tree, DocumentsContract.getTreeDocumentId(tree)
        )
        DocumentsContract.createDocument(resolver, parent, MIME, file.name)
    }) ?: throw IOException("Couldn't create the file, try picking the folder again")

    try {
        val output = resolver.openOutputStream(target)
            ?: throw IOException("Couldn't open the file for writing")
        output.use { out -> file.inputStream().use { it.copyTo(out) } }
    } catch (e: Exception) {
        // Don't leave a half-written file behind
        if (useMediaStore) resolver.delete(target, null, null)
        else DocumentsContract.deleteDocument(resolver, target)
        throw e
    }
}