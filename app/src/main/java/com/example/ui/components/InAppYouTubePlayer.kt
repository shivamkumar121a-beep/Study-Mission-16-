package com.example.ui.components

import android.annotation.SuppressLint
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep

/**
 * Converts any standard YouTube link, channel URL, or search query into a mobile-friendly
 * in-app URL that plays directly inside Study Mission 16+ without redirecting to the external YouTube app.
 */
fun toInAppYouTubeUrl(rawUrl: String): String {
    val trimmed = rawUrl.trim()
    if (trimmed.isBlank()) return "https://m.youtube.com/results?search_query=UPSC+Geography+Hindi"
    return trimmed
        .replace("https://www.youtube.com", "https://m.youtube.com")
        .replace("http://www.youtube.com", "https://m.youtube.com")
        .replace("https://youtube.com", "https://m.youtube.com")
}

fun buildInAppYouTubeSearchUrl(query: String): String {
    val encoded = Uri.encode(query.trim().ifBlank { "UPSC Geography Hindi" })
    return "https://m.youtube.com/results?search_query=$encoded"
}

/**
 * 100% In-App YouTube Player & Search Browser.
 * Intercepts all YouTube links, intent:// schemes, and vnd.youtube: redirects so every video,
 * playlist, channel, and search result stays strictly inside Study Mission 16+.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppYouTubeWebView(
    targetUrl: String,
    headerLabel: String,
    modifier: Modifier = Modifier,
    showControlsBar: Boolean = true,
    onTitleChanged: (String) -> Unit = {}
) {
    val normalizedUrl = remember(targetUrl) { toInAppYouTubeUrl(targetUrl) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var loadProgress by remember { mutableIntStateOf(0) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var currentPageTitle by remember(headerLabel) { mutableStateOf(headerLabel) }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                loadUrl("about:blank")
                destroy()
            }
            webViewRef = null
        }
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(NavyDeep)
            .testTag("in_app_youtube_webview")
    ) {
        if (showControlsBar) {
            Surface(
                color = NavyDeep,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = { webViewRef?.goBack() },
                            enabled = canGoBack,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "पीछे",
                                tint = if (canGoBack) Color.White else Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { webViewRef?.goForward() },
                            enabled = canGoForward,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "आगे",
                                tint = if (canGoForward) Color.White else Color.White.copy(alpha = 0.35f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = currentPageTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { webViewRef?.reload() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "रीलोड करें",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (loadProgress in 1..99) {
            LinearProgressIndicator(
                progress = { loadProgress / 100f },
                color = GoldBright,
                trackColor = NavyDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mediaPlaybackRequiresUserGesture = false
                        settings.loadsImagesAutomatically = true
                        settings.useWideViewPort = true
                        settings.loadWithOverviewMode = true
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        // Standard mobile Chrome UA prevents YouTube from forcing external app intent banners
                        settings.userAgentString =
                            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                            }

                            override fun onReceivedTitle(view: WebView?, title: String?) {
                                val clean = title?.replace(" - YouTube", "")?.trim().orEmpty()
                                if (clean.isNotBlank()) {
                                    currentPageTitle = clean
                                    onTitleChanged(clean)
                                }
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri = request?.url ?: return false
                                val urlStr = uri.toString()
                                val scheme = uri.scheme?.lowercase().orEmpty()
                                val host = uri.host?.lowercase().orEmpty()

                                // Intercept intent:// or vnd.youtube: links so Android NEVER kicks user to external YouTube app
                                if (scheme == "intent" || scheme == "vnd.youtube") {
                                    val fallbackVideo = extractVideoIdFromUri(urlStr)
                                    if (fallbackVideo != null) {
                                        view?.loadUrl("https://m.youtube.com/watch?v=$fallbackVideo")
                                    }
                                    return true
                                }

                                // Allow all YouTube / Google video domains directly inside our in-app WebView
                                if (host.contains("youtube.com") ||
                                    host.contains("youtu.be") ||
                                    host.contains("youtube-nocookie.com") ||
                                    host.contains("googlevideo.com")
                                ) {
                                    if (host == "youtu.be") {
                                        val vid = uri.lastPathSegment.orEmpty()
                                        if (vid.isNotBlank()) {
                                            view?.loadUrl("https://m.youtube.com/watch?v=$vid")
                                            return true
                                        }
                                    }
                                    return false
                                }

                                // Block external ad/redirect schemes from leaving the app
                                return true
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                canGoBack = view?.canGoBack() == true
                                canGoForward = view?.canGoForward() == true
                                // Hide "Open in YouTube App" banners smoothly so study stays distraction-free inside our app
                                view?.evaluateJavascript(
                                    """
                                    (function() {
                                      try {
                                        var banners = document.querySelectorAll('ytm-app-promo-banner, .open-in-app-banner, ytm-pivot-bar-renderer');
                                        banners.forEach(function(el) { el.style.display = 'none'; });
                                      } catch(e) {}
                                    })();
                                    """.trimIndent(),
                                    null
                                )
                            }
                        }

                        loadUrl(normalizedUrl)
                        webViewRef = this
                    }
                },
                update = { view ->
                    val currentTagUrl = view.tag as? String
                    if (currentTagUrl != normalizedUrl) {
                        view.tag = normalizedUrl
                        view.loadUrl(normalizedUrl)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

private fun extractVideoIdFromUri(raw: String): String? {
    val regex = Regex("(?:v=|youtu\\.be/|embed/|vnd\\.youtube:)([a-zA-Z0-9_-]{11})")
    return regex.find(raw)?.groupValues?.getOrNull(1)
}
