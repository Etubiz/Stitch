package com.etubi.stitch.uiComponents


import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.etubi.stitch.itchParser.DOWNLOADS_FOLDER
import com.etubi.stitch.itchParser.ItchDownloads
import com.etubi.stitch.itchParser.ItchUpload
import com.etubi.stitch.itchParser.downloadFile
import com.etubi.stitch.itchParser.installApk
import com.etubi.stitch.itchParser.isApk
import com.etubi.stitch.itchParser.saveToFolder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File
import com.etubi.stitch.R
import androidx.core.net.toUri
import androidx.core.content.edit
import androidx.lifecycle.viewmodel.compose.viewModel
import com.etubi.stitch.itchParser.DownloadsViewModel
import com.etubi.stitch.itchParser.ItchUploadSaver

@Composable
fun DownloadDropdown(gameUrl: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel = viewModel { DownloadsViewModel(gameUrl) }
    var downloads = viewModel.downloads

    //var downloads by rememberSaveable(gameUrl) { mutableStateOf<ItchDownloads?>(null) }
    //var selected by rememberSaveable(gameUrl) { mutableStateOf<ItchUpload?>(null) }
    var selected by rememberSaveable(
        stateSaver = ItchUploadSaver
    ) {
        mutableStateOf<ItchUpload?>(null)
    }
    var message by remember(gameUrl) { mutableStateOf<String?>(null) }
    var progress by rememberSaveable(gameUrl) { mutableStateOf<Float?>(null) }
    var busy by rememberSaveable(gameUrl) { mutableStateOf(false) }
    var expanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(gameUrl) {
        try {
            val result = ItchDownloads.load(gameUrl)
            downloads = result
            selected = result.newestAndroid ?: result.uploads.firstOrNull()
            if (result.uploads.isEmpty()) message = "No free downloads on this page"
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            message = "Couldn't load downloads: ${e.message}"
        }
    }

    val prefs = remember { context.getSharedPreferences("downloads", Context.MODE_PRIVATE) }
    var folder by remember { mutableStateOf(prefs.getString("folder", null)) }
    var askFolder by remember { mutableStateOf(false) }
    var downloadAfterPick by remember { mutableStateOf(false) }
    var pendingApk by remember { mutableStateOf<File?>(null) }

    // First install only: Android asks the user to allow installs from this app
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (context.packageManager.canRequestPackageInstalls()) {
            pendingApk?.let { installApk(context, it) }
        }
    }

    fun install(file: File) {
        if (context.packageManager.canRequestPackageInstalls()) {
            installApk(context, file)
        } else {
            pendingApk = file
            permissionLauncher.launch(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    "package:${context.packageName}".toUri()
                    // Uri.parse("package:${context.packageName}")
                )
            )
        }
    }

    fun download() {
        val source = downloads ?: return
        val upload = selected ?: return
        val target = folder ?: return
        busy = true
        message = null
        progress = null
        scope.launch {
            try {
                val url = source.resolve(upload)
                val file = downloadFile(context, url, upload.name) { progress = it }
                saveToFolder(context, file, target)
                message = "Saved ${file.name}"
                if (isApk(context, file)) install(file) else file.delete()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = "Download failed: ${e.message}"
            } finally {
                busy = false
            }
        }
    }

    fun chooseFolder(value: String) {
        prefs.edit { putString("folder", value) }
        folder = value
        if (downloadAfterPick) download()
    }

    val folderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
                )
                chooseFolder(uri.toString())
            } catch (e: Exception) {
                Log.e("Downloads", "Using folder $uri failed", e)
                message = "Couldn't use that folder: ${e.message}"
            }
        }
    }

    if (askFolder) {
        AlertDialog(
            shape = RectangleShape,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            onDismissRequest = { askFolder = false },
            title = { Text("Where should Downloads go?") },
            confirmButton = {
                DropButton(
                    onClick = { askFolder = false; folderPicker.launch(null) },
                    style = DropButtonStyles.BaseHigh
                ) {
                    Text("Pick your folder")
                }
            },
            dismissButton = {
                if (Build.VERSION.SDK_INT >= 29) {
                    DropButton(
                        onClick = { askFolder = false; chooseFolder(DOWNLOADS_FOLDER) },
                        style = DropButtonStyles.BaseHigh
                    ) {
                        Text("Downloads folder")
                    }
                }
            },
        )
    }

//    Column(modifier.fillMaxWidth().padding(16.dp).background(MaterialTheme.colorScheme.surface), Arrangement.spacedBy(8.dp)) {
//        val uploads = downloads?.uploads.orEmpty()
//
//        if (downloads == null && message == null) CircularProgressIndicator()
//
//        if (uploads.isNotEmpty()) {
//            Box {
//                OutlinedButton(
//                    onClick = { expanded = true },
//                    enabled = !busy,
//                    modifier = Modifier.fillMaxWidth(),
//                ) {
//                    Text("${selected?.label().orEmpty()}  ▾")
//                }
//                DropdownMenu(expanded, onDismissRequest = { expanded = false }) {
//                    uploads.forEach { upload ->
//                        DropdownMenuItem(
//                            text = { Text(upload.label()) },
//                            onClick = { selected = upload; expanded = false },
//                        )
//                    }
//                }
//            }
//
//            val installable = selected?.isAndroid == true &&
//                    selected?.name?.endsWith(".zip", ignoreCase = true) == false
//            Button(
//                onClick = {
//                    if (folder == null) {
//                        downloadAfterPick = true
//                        askFolder = true
//                    } else {
//                        download()
//                    }
//                },
//                enabled = selected != null && !busy,
//                modifier = Modifier.fillMaxWidth(),
//            ) {
//                Text(
//                    when {
//                        busy -> progress?.let { "Downloading ${(it * 100).toInt()}%" } ?: "Downloading…"
//                        installable -> "Download and install"
//                        else -> "Download"
//                    }
//                )
//            }
//
//            if (folder != null) {
//                TextButton(
//                    onClick = { downloadAfterPick = false; askFolder = true },
//                    enabled = !busy,
//                ) { Text("Change download folder") }
//            }
//        }
//
//        message?.let { Text(it) }
//    }


    Row(
        modifier = modifier
            .height(44.dp),
    ) {

        val uploads = downloads?.uploads.orEmpty()

        if (downloads == null && message == null) CircularProgressIndicator()

        if (uploads.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f, true)
            ) {
                DropButton(
                    onClick = { expanded = true },
                    enabled = !busy,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 6.dp, horizontal = 8.dp),
                ) {
                    if (selected?.size?.isNotBlank() ?: true)
                        Text(
                            selected?.size.orEmpty(),
                            color = MaterialTheme.colorScheme.tertiary,
                            style = MaterialTheme.typography.labelMedium
                        )

                    Text(
                        text = " " + selected?.name.orEmpty(),
                        modifier = Modifier.weight(1f, true),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Icon(
                        painterResource(R.drawable.arrow_drop_down),
                        modifier = Modifier
                            .width(18.dp)
                            .fillMaxHeight()
                            .rotate(if (expanded) 180f else 0f),
                        contentDescription = "arrow_drop_down",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                DropdownMenu(
                    expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    uploads.forEach { upload ->
                        DropdownMenuItem(
                            text = {
                                val size: String = if (upload.size.isNotBlank()) upload.size + " "  else ""
                                Text(size + upload.name)
                            },
                            onClick = { selected = upload; expanded = false },
                        )
                    }
                }
            }

            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                thickness = 2.dp,
                color = MaterialTheme.colorScheme.surfaceContainerLowest
            )

            val installable = selected?.isAndroid == true &&
                    selected?.name?.endsWith(".zip", ignoreCase = true) == false
            DropButton(
                onClick = {
                    if (folder == null) {
                        downloadAfterPick = true
                        askFolder = true
                    } else {
                        download()
                    }
                },
                enabled = selected != null && !busy,
                modifier = Modifier
                    .fillMaxHeight()
                    .width(112.dp),
                style = DropButtonStyles.Primary
            ) {
                Text(
                    when {
                        busy -> progress?.let { "${(it * 100).toInt()}%" } ?: "Downloading…"
                        installable -> "Download"
                        else -> "Download"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

//            if (folder != null) {
//
//                VerticalDivider(
//                    modifier = Modifier.fillMaxHeight(),
//                    thickness = 1.dp,
//                    color = MaterialTheme.colorScheme.primaryContainer
//                )
//
//                DropButton(
//                    modifier = Modifier
//                        .fillMaxHeight(),
//                    onClick = { downloadAfterPick = false; askFolder = true },
//                    contentPadding = PaddingValues(vertical = 6.dp, horizontal = 4.dp),
//                    style = DropButtonStyles.Primary
//                ) {
//                    Icon(
//                        painterResource(R.drawable.three_dots),
//                        contentDescription = "three_dots",
//                        tint = MaterialTheme.colorScheme.onPrimary,
//                    )
//                }
//            }
        }
    }

    message?.let {
        Toast.makeText(context, it, Toast.LENGTH_LONG).show()
    }

}