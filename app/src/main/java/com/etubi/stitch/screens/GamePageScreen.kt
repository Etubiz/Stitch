package com.etubi.stitch.screens

import android.R.attr.text
import android.R.attr.textStyle
import android.system.Os.link
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults.verticalAlignment
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import androidx.core.net.toUri
import com.etubi.stitch.R
import com.etubi.stitch.functions.hasCustomDarkBackground
import com.etubi.stitch.itchParser.ItchGame
import com.etubi.stitch.uiComponents.DownloadDropdown
import com.etubi.stitch.uiComponents.DropButton
import com.etubi.stitch.uiComponents.DropButtonStyle
import com.etubi.stitch.uiComponents.DropButtonStyles
import org.jsoup.nodes.Document

//class GamePageViewModel(
//    private val url: String
//): ViewModel() {
//    private val _state = MutableStateFlow(url)
//    val state = _state.asStateFlow()
//}

fun Color.toCssHex(): String = String.format("#%06X", toArgb() and 0xFFFFFF)

@Composable
fun GamePageScreen(
    game: ItchGame,
    onBackButtonClick: () -> Unit = {},
    onAddToLibraryClick: () -> Unit = {}
) {
    var html by remember(game.url) { mutableStateOf<String?>(null) }
    var error by remember(game.url) { mutableStateOf<String?>(null) }

    var pendingUrl by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val isDarkTheme = isSystemInDarkTheme()
    val darkBackgroundColor = MaterialTheme.colorScheme.background
    val darkSurfaceColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val darkFontColor = MaterialTheme.colorScheme.onSurface
    val darkLinkColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        LaunchedEffect(game.url, isDarkTheme) {
            try {
                html = withContext(Dispatchers.IO) {
                    val doc = Jsoup.connect(game.url)
                        //.userAgent("Mozilla/5.0")
                        .timeout(15000)
                        .get()

                    doc.select(
                        ".primary_header, .header_buy_row, .buy_row, #download, .uploads, #user_tools, .footer"
                    ).remove()

                    if (isDarkTheme && !hasCustomDarkBackground(doc)) {
                        val background = darkBackgroundColor.toCssHex()
                        val surface = darkSurfaceColor.toCssHex()
                        val font = darkFontColor.toCssHex()
                        val link = darkLinkColor.toCssHex()

                        // Turn everything into dark mode (this also removes the background image so it might need work
                        val customCss = """
                            <style>
                                body {
                                    background-color: $background !important;
                                    color: $font !important;
                                }
                        
                                /* Main page containers */
                                .game_frame,
                                .game_info_panel,
                                .formatted_description,
                                .inner_column {
                                    background-color: $background !important;
                                    color: $font !important;
                                }
                                
                                /* paint surfaces */
                                /* .formatted_description, */
                                /* .community_post_list_widget, */
                                .game_info_panel_widget {
                                    background-color: $surface !important;
                                }
                        
                                /* Headings and text */
                                h1, h2, h3, h4, h5, h6, p, span, div, label {
                                    color: $font !important;
                                }
                        
                                /* Links */
                                a {
                                    color: $link !important;
                                }
                            </style>
                        """.trimIndent()

                        doc.head().append(customCss)
                    }

                    doc.outerHtml()
                }
            } catch (e: Exception) {
                error = e.localizedMessage ?: "Failed to load page"
            }
        }

        // Confirmation popup
        pendingUrl?.let { link ->
            AlertDialog(
                shape = RectangleShape,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                onDismissRequest = {
                    pendingUrl = null
                },
                title = {
                    Text("Open in browser")
                },
                text = {
                    Text("Would you like to open this link in your external browser?")
                },
                confirmButton = {
                    DropButton(
                        text = "Open",
                        onClick = {
                            val customTabsIntent = CustomTabsIntent.Builder()
                                .setShowTitle(true)
                                .setShareState(CustomTabsIntent.SHARE_STATE_ON)
                                .build()

                            customTabsIntent.launchUrl(
                                context,
                                link.toUri()
                            )

    //                        val intent = Intent(
    //                            Intent.ACTION_VIEW,
    //                            link.toUri()
    //                        )
    //                        context.startActivity(intent)
                            pendingUrl = null
                        },
                        style = DropButtonStyles.BaseHigh
                    )
                },
                dismissButton = {
                    DropButton(
                        text = "Cancel",
                        onClick = {
                            pendingUrl = null
                        },
                        style = DropButtonStyles.BaseHigh
                    )
                }
            )
        }

        when {
            html != null -> {
                key(game.url) {
                    AndroidView(
                        factory = { context ->
                            WebView(context).apply {

                                if (isDarkTheme)
                                    setBackgroundColor(darkBackgroundColor.toArgb())

                                settings.apply {
                                    javaScriptEnabled = true
                                    domStorageEnabled = true
                                    mediaPlaybackRequiresUserGesture = false
                                }

                                webViewClient = object : WebViewClient() {

                                    override fun shouldOverrideUrlLoading(
                                        view: WebView,
                                        request: WebResourceRequest
                                    ): Boolean {
                                        pendingUrl = request.url.toString()
                                        return true
                                    }

    //                                override fun shouldOverrideUrlLoading(
    //                                    view: WebView,
    //                                    url: String
    //                                ): Boolean {
    //                                    pendingUrl = url
    //                                    return true
    //                                }
                                }

                                webChromeClient = WebChromeClient()

                                loadDataWithBaseURL(
                                    game.url,
                                    html!!,
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        },
                        onRelease = { webView ->
                            webView.stopLoading()
                            webView.loadUrl("about:blank")
                            webView.clearHistory()
                            webView.removeAllViews()
                            webView.destroy()
                        }
                    )
                }
            }

            error != null -> {
                Text("Error: $error")
            }

            else -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
        }


        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp, end = 16.dp, bottom = 16.dp, start = 16.dp)
        ) {

            // Back button
            DropButton(
                modifier = Modifier
                    .height(44.dp)
                    .width(38.dp)
                    .align(Alignment.TopStart),
                onClick = onBackButtonClick,
                contentPadding = PaddingValues(6.dp),
                style = DropButtonStyles.Base.copy(cornerRadius = 4.dp)
            ) {
                Icon(
                    painterResource(R.drawable.arrow_forward_ios),
                    contentDescription = "arrow_back",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.rotate(180f)
                )
            }

            // Add to library button
            DropButton(
                modifier = Modifier
                    .height(44.dp)
                    .width(38.dp)
                    .align(Alignment.TopEnd),
                onClick = onAddToLibraryClick,
                contentPadding = PaddingValues(6.dp),
                style = DropButtonStyles.Base.copy(cornerRadius = 4.dp)
            ) {
                Icon(
                    painterResource(R.drawable.bookmark),
                    contentDescription = "bookmark",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }

            DownloadDropdown(
                gameUrl = game.url,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            )

//            Row(
//                modifier = Modifier
//                    .align(Alignment.BottomCenter)
//                    .height(44.dp),
//                verticalAlignment = Alignment.Bottom,
//            ) {
//
//                DropButton(
//                    onClick = { },
//                    modifier = Modifier
//                        .fillMaxHeight()
//                        .weight(1f, true),
//                    depth = 6.dp,
//                    pressedDepth = 5.dp
//                ) {
//                    Text(
//                        text = game.title,
//                        modifier = Modifier.fillMaxWidth(),
//                        overflow = TextOverflow.Ellipsis,
//                        textAlign = TextAlign.Left,
//                        style = MaterialTheme.typography.titleSmall,
//                        color = MaterialTheme.colorScheme.onSurface
//                    )
//                }
//
//
//
//                VerticalDivider(
//                    modifier = Modifier.fillMaxHeight(),
//                    thickness = 2.dp,
//                    color = MaterialTheme.colorScheme.surfaceContainerLowest
//                )
//
//                DropButton(
//                    onClick = { },
//                    modifier = Modifier
//                        .fillMaxHeight()
//                        .width(112.dp),
//                    text = "Download",
//                    style = DropButtonStyles.Primary
//                    //textStyle = MaterialTheme.typography.titleLarge
//                )
//
//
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
//                    onClick = { },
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
}