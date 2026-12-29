package com.example.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.util.Log
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.PillTag
import com.example.ui.components.formatTimerMMSS
import com.example.ui.components.openExternalUrl
import com.example.ui.theme.StudyPalette

data class InAppMediaRequest(
    val title: String,
    val subtitle: String,
    val url: String,
    val forceWebMode: Boolean = true,
)

private const val YT_STATE_ENDED = 0
private const val YT_STATE_PLAYING = 1
private const val YT_STATE_PAUSED = 2
private const val YT_STATE_BUFFERING = 3

fun extractYouTubeVideoId(url: String): String? {
    val parsed = runCatching { Uri.parse(url) }.getOrNull() ?: return null
    val host = parsed.host?.lowercase() ?: return null
    val candidate = when {
        host.contains("youtu.be") -> parsed.lastPathSegment
        host.contains("youtube.com") -> {
            parsed.getQueryParameter("v")
                ?: when {
                    parsed.pathSegments.size >= 2 && parsed.pathSegments[0] in setOf("embed", "shorts", "live") ->
                        parsed.pathSegments[1]
                    else -> null
                }
        }
        else -> null
    }
    return candidate?.takeIf { it.length == 11 && it.all { ch -> ch.isLetterOrDigit() || ch == '_' || ch == '-' } }
}

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

private fun buildYouTubeEmbedHtml(videoId: String): String {
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
          <style>
            * { margin: 0; padding: 0; box-sizing: border-box; }
            html, body { width: 100%; height: 100%; background: #000; overflow: hidden; }
            #player { width: 100%; height: 100%; }
          </style>
        </head>
        <body>
          <div id="player"></div>
          <script>
            var tag = document.createElement('script');
            tag.src = "https://www.youtube.com/iframe_api";
            var firstScriptTag = document.getElementsByTagName('script')[0];
            firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

            var player;

            function onYouTubeIframeAPIReady() {
              player = new YT.Player('player', {
                videoId: '$videoId',
                playerVars: {
                  'playsinline': 1,
                  'autoplay': 1,
                  'rel': 0,
                  'modestbranding': 1,
                  'fs': 0,
                  'controls': 1
                },
                events: {
                  'onReady': onPlayerReady,
                  'onStateChange': onPlayerStateChange,
                  'onError': onPlayerError
                }
              });
            }

            function onPlayerReady(event) {
              try {
                event.target.playVideo();
              } catch (e) {}
            }

            function onPlayerStateChange(event) {
              try {
                if (window.AndroidVideoBridge) {
                  window.AndroidVideoBridge.onPlayerStateChanged(event.data);
                }
              } catch (e) {}
            }

            function onPlayerError(event) {
              try {
                if (window.AndroidVideoBridge) {
                  window.AndroidVideoBridge.onPlaybackError(event.data);
                }
              } catch (e) {}
            }
          </script>
        </body>
        </html>
    """.trimIndent()
}

private const val WEB_VIEW_TAG = "InAppVideoPlayer"

private const val WEB_MODE_OBSERVER_JS = """
    (function() {
      if (window.__topperFocusHooked) return;
      window.__topperFocusHooked = true;
      function attach(v) {
        if (v.__tfAttached) return;
        v.__tfAttached = true;
        v.addEventListener('play', function() {
          if (window.__tfRate) { try { v.playbackRate = window.__tfRate; } catch(e) {} }
          if (window.AndroidVideoBridge) window.AndroidVideoBridge.onPlayerStateChanged(1);
        });
        v.addEventListener('pause', function() {
          if (window.AndroidVideoBridge) window.AndroidVideoBridge.onPlayerStateChanged(2);
        });
        v.addEventListener('ended', function() {
          if (window.AndroidVideoBridge) window.AndroidVideoBridge.onPlayerStateChanged(0);
        });
      }
      function scan() {
        document.querySelectorAll('video').forEach(attach);
      }
      scan();
      var scheduled = false;
      var observer = new MutationObserver(function() {
        if (scheduled) return;
        scheduled = true;
        setTimeout(function() {
          scheduled = false;
          scan();
        }, 400);
      });
      if (document.body) {
        observer.observe(document.body, { childList: true, subtree: true });
      }
    })();
"""

private const val WEB_VIEW_DESTROYED_TAG = "__tf_destroyed__"

private fun safelyDestroyWebView(webView: WebView?, rendererGone: Boolean = false) {
    if (webView == null || webView.tag == WEB_VIEW_DESTROYED_TAG) return
    webView.tag = WEB_VIEW_DESTROYED_TAG
    runCatching {
        webView.stopLoading()
        webView.onPause()
        webView.removeJavascriptInterface("AndroidVideoBridge")
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()
        (webView.parent as? ViewGroup)?.removeView(webView)
        if (!rendererGone) {
            webView.loadUrl("about:blank")
            webView.clearHistory()
        }
        webView.removeAllViews()
        webView.destroy()
    }.onFailure { err ->
        Log.w(WEB_VIEW_TAG, "Error during WebView teardown", err)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppVideoPlayerScreen(
    request: InAppMediaRequest,
    onClose: () -> Unit,
    lockedTimerSeconds: Int? = null,
    isFocusLocked: Boolean = false,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val videoId = remember(request.url) { extractYouTubeVideoId(request.url) }
    var useWebMode by remember(request.url, request.forceWebMode) {
        mutableStateOf(request.forceWebMode || videoId == null)
    }
    var isFullScreen by remember { mutableStateOf(false) }
    var showFullScreenOverlay by remember { mutableStateOf(true) }

    var playerState by remember { mutableIntStateOf(if (videoId != null && !useWebMode) YT_STATE_BUFFERING else YT_STATE_PAUSED) }
    var isPageLoading by remember { mutableStateOf(true) }
    var embedErrorCode by remember { mutableStateOf<Int?>(null) }
    var pageLoadFailed by remember { mutableStateOf(false) }
    var rendererCrashed by remember { mutableStateOf(false) }
    var webViewReloadKey by remember { mutableIntStateOf(0) }
    var videoFinishedMessage by remember { mutableStateOf(false) }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var currentWebUrl by remember(request.url) { mutableStateOf(request.url) }

    fun reloadPlayer(forceWeb: Boolean = useWebMode) {
        embedErrorCode = null
        pageLoadFailed = false
        rendererCrashed = false
        isPageLoading = true
        useWebMode = forceWeb
        webViewReloadKey += 1
    }

    // Pause/resume WebView decoders with lifecycle
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    if (!rendererCrashed) {
                        runCatching { webViewRef?.onResume() }
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    if (!rendererCrashed) {
                        runCatching { webViewRef?.onPause() }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Handle full-screen immersive bars and orientation smoothly
    LaunchedEffect(isFullScreen) {
        val act = activity ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(act.window, view)
        if (isFullScreen) {
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
            showFullScreenOverlay = true
        } else {
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    // Ensure clean teardown: restore orientation, system bars, and destroy WebView
    DisposableEffect(Unit) {
        onDispose {
            activity?.let { act ->
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(act.window, view).show(WindowInsetsCompat.Type.systemBars())
            }
            val currentView = webViewRef
            webViewRef = null
            safelyDestroyWebView(currentView)
        }
    }

    // Back press: exit full-screen first, then go back inside WebView, then close player
    BackHandler {
        when {
            isFullScreen -> isFullScreen = false
            useWebMode && webViewRef?.canGoBack() == true -> webViewRef?.goBack()
            else -> onClose()
        }
    }

    val bridge = remember {
        object {
            @JavascriptInterface
            fun onPlayerStateChanged(state: Int) {
                val act = activity ?: return
                if (act.isFinishing || act.isDestroyed) return
                act.runOnUiThread {
                    if (act.isFinishing || act.isDestroyed) return@runOnUiThread
                    playerState = state
                    when (state) {
                        YT_STATE_PLAYING -> videoFinishedMessage = false
                        YT_STATE_ENDED -> videoFinishedMessage = true
                        else -> Unit
                    }
                }
            }

            @JavascriptInterface
            fun onPlaybackError(code: Int) {
                val act = activity ?: return
                if (act.isFinishing || act.isDestroyed) return
                act.runOnUiThread {
                    if (act.isFinishing || act.isDestroyed) return@runOnUiThread
                    embedErrorCode = code
                    playerState = YT_STATE_PAUSED
                }
            }
        }
    }

    val isVideoActivelyPlaying = playerState == YT_STATE_PLAYING

    Surface(
        color = if (isFullScreen) Color.Black else MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isFullScreen) Modifier else Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
            ),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Top Bar (hidden in Full Screen)
            if (!isFullScreen) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("player_close_btn"),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Close player",
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = request.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${request.subtitle} • ${if (useWebMode) "Web Mode" else "In-App Player"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (isFocusLocked && lockedTimerSeconds != null) {
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFFDC2626).copy(alpha = 0.14f),
                                modifier = Modifier.testTag("player_focus_lock_timer_pill"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = "Focus Lock Active",
                                        tint = Color(0xFFDC2626),
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = formatTimerMMSS(lockedTimerSeconds),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFDC2626),
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = { isFullScreen = true },
                            modifier = Modifier.testTag("player_fullscreen_top_btn"),
                        ) {
                            Icon(
                                Icons.Default.Fullscreen,
                                contentDescription = "Enter full screen",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Video / Web Viewport (Half Screen 16:9 or Full Screen fill)
            Box(
                modifier = if (isFullScreen) {
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                        .clickable { showFullScreenOverlay = !showFullScreenOverlay }
                } else {
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.Black)
                }
            ) {
                if (!rendererCrashed) {
                    key(webViewReloadKey) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                val initialModeTag = if (!useWebMode && videoId != null) {
                                    "embed:$videoId"
                                } else {
                                    "web:${request.url}"
                                }
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                    )
                                    setBackgroundColor(AndroidColor.BLACK)
                                    // Set tag BEFORE loading so update() does not trigger a duplicate initial load
                                    tag = initialModeTag
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false)
                                    }
                                    settings.apply {
                                        javaScriptEnabled = true
                                        domStorageEnabled = true
                                        mediaPlaybackRequiresUserGesture = false
                                        loadWithOverviewMode = true
                                        useWideViewPort = true
                                        setSupportZoom(true)
                                        builtInZoomControls = true
                                        displayZoomControls = false
                                        cacheMode = WebSettings.LOAD_DEFAULT
                                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    }
                                    addJavascriptInterface(bridge, "AndroidVideoBridge")
                                    webChromeClient = WebChromeClient()
                                    webViewClient = object : WebViewClient() {
                                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                            isPageLoading = true
                                            pageLoadFailed = false
                                            url?.let { currentWebUrl = it }
                                        }

                                        override fun onPageFinished(view: WebView?, url: String?) {
                                            isPageLoading = false
                                            canGoBack = view?.canGoBack() == true
                                            canGoForward = view?.canGoForward() == true
                                            url?.let { currentWebUrl = it }
                                            if (useWebMode && !rendererCrashed) {
                                                runCatching {
                                                    view?.evaluateJavascript(WEB_MODE_OBSERVER_JS, null)
                                                }
                                            }
                                        }

                                        override fun onReceivedError(
                                            view: WebView?,
                                            req: WebResourceRequest?,
                                            error: WebResourceError?,
                                        ) {
                                            if (req?.isForMainFrame == true) {
                                                isPageLoading = false
                                                pageLoadFailed = true
                                            }
                                        }

                                        override fun onRenderProcessGone(
                                            view: WebView?,
                                            detail: RenderProcessGoneDetail?,
                                        ): Boolean {
                                            val didCrash = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                                detail?.didCrash() == true
                                            } else {
                                                true
                                            }
                                            Log.w(WEB_VIEW_TAG, "WebView renderer gone (didCrash=$didCrash). Recovering.")
                                            // Tear down the dead WebView and keep the host app alive
                                            if (webViewRef === view) {
                                                webViewRef = null
                                            }
                                            safelyDestroyWebView(view, rendererGone = true)
                                            playerState = YT_STATE_PAUSED
                                            isPageLoading = false
                                            rendererCrashed = true
                                            return true
                                        }

                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            req: WebResourceRequest?,
                                        ): Boolean {
                                            val scheme = req?.url?.scheme?.lowercase() ?: return false
                                            // Keep http/https inside the app's distraction-free WebView
                                            return scheme !in setOf("http", "https")
                                        }
                                    }
                                    webViewRef = this
                                    if (!useWebMode && videoId != null) {
                                        loadDataWithBaseURL(
                                            "https://www.youtube-nocookie.com",
                                            buildYouTubeEmbedHtml(videoId),
                                            "text/html",
                                            "UTF-8",
                                            null,
                                        )
                                    } else {
                                        loadUrl(request.url)
                                    }
                                }
                            },
                            update = { webView ->
                                if (rendererCrashed) return@AndroidView
                                // Only reload when mode explicitly changes via tag comparison
                                val currentModeTag = if (!useWebMode && videoId != null) {
                                    "embed:$videoId"
                                } else {
                                    "web:${request.url}"
                                }
                                if (webView.tag != currentModeTag) {
                                    webView.tag = currentModeTag
                                    embedErrorCode = null
                                    pageLoadFailed = false
                                    isPageLoading = true
                                    webView.stopLoading()
                                    if (!useWebMode && videoId != null) {
                                        webView.loadDataWithBaseURL(
                                            "https://www.youtube-nocookie.com",
                                            buildYouTubeEmbedHtml(videoId),
                                            "text/html",
                                            "UTF-8",
                                            null,
                                        )
                                    } else {
                                        webView.loadUrl(request.url)
                                    }
                                }
                            },
                            onRelease = { webView ->
                                if (webViewRef === webView) {
                                    webViewRef = null
                                }
                                safelyDestroyWebView(webView)
                            },
                        )
                    }
                }

                if (isPageLoading && !rendererCrashed && !pageLoadFailed) {
                    CircularProgressIndicator(
                        color = StudyPalette.SunGold,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                // Graceful recovery UI if Chromium renderer process crashes or is reclaimed
                if (rendererCrashed || pageLoadFailed) {
                    Surface(
                        color = Color(0xF00F172A),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = null,
                                tint = StudyPalette.SunGold,
                                modifier = Modifier.size(34.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = if (rendererCrashed) "Video player restarted" else "Couldn't load this page",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (rendererCrashed) {
                                    "Your device reset the video engine to free memory."
                                } else {
                                    "Check your connection, reload, or open it externally."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { reloadPlayer(forceWeb = true) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("player_reload_recovery_btn"),
                                ) {
                                    Text(
                                        if (useWebMode) "Reload Web Mode" else "Use Web Mode",
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                OutlinedButton(
                                    onClick = { openExternalUrl(context, currentWebUrl) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                ) {
                                    Text("Open Outside")
                                }
                            }
                        }
                    }
                } else if (embedErrorCode != null && !useWebMode) {
                    // Graceful fallback if a YouTube video disables external embedding
                    Surface(
                        color = Color(0xEE0F172A),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                Icons.Default.Language,
                                contentDescription = null,
                                tint = StudyPalette.SunGold,
                                modifier = Modifier.size(36.dp),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "This lecture prefers Web Mode",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Text(
                                text = "Tap below to watch it right inside EasyPass Web Mode.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    embedErrorCode = null
                                    useWebMode = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = StudyPalette.YoutubeRed),
                            ) {
                                Text("Open in Web Mode", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Full Screen Floating Controls Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = isFullScreen && showFullScreenOverlay,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Top bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .background(Color.Black.copy(alpha = 0.62f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                IconButton(
                                    onClick = { isFullScreen = false },
                                    modifier = Modifier.testTag("player_exit_fullscreen_btn"),
                                ) {
                                    Icon(
                                        Icons.Default.FullscreenExit,
                                        contentDescription = "Exit full screen to half screen",
                                        tint = Color.White,
                                    )
                                }
                                Text(
                                    text = request.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (isFocusLocked && lockedTimerSeconds != null) {
                                Spacer(Modifier.width(8.dp))
                                PillTag(
                                    text = "LOCKED ${formatTimerMMSS(lockedTimerSeconds)}",
                                    containerColor = Color(0xFFDC2626),
                                    contentColor = Color.White,
                                )
                            }
                        }

                        // Clean bottom bar: exit full screen only (no speed/quality clutter)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { isFullScreen = false },
                            ) {
                                Text(
                                    text = "Half Screen",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Half-Screen Controls Panel (hidden in Full Screen)
            if (!isFullScreen) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Completion / Restored Banner
                    if (videoFinishedMessage) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = StudyPalette.ChemistrySoft,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = StudyPalette.ChemistryGreen,
                                )
                                Text(
                                    text = "Video finished! Great study session.",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF065F46),
                                )
                            }
                        }
                    }

                    // Screen Mode & Web Mode Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { isFullScreen = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_fullscreen_btn"),
                        ) {
                            Icon(Icons.Default.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Full Screen", fontWeight = FontWeight.Bold)
                        }
                        if (videoId != null) {
                            OutlinedButton(
                                onClick = { useWebMode = !useWebMode },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_toggle_web_mode_btn"),
                            ) {
                                Icon(
                                    if (useWebMode) Icons.Default.PlayCircleFilled else Icons.Default.Language,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (useWebMode) "Video Mode" else "Web Mode")
                            }
                        }
                    }

                    // Clean distraction-free playback — no speed or quality cards shown while watching.

                    // Web Mode Mini Navigation Bar (Back / Forward / Reload / External Fallback)
                    if (useWebMode) {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(
                                    onClick = { webViewRef?.goBack() },
                                    enabled = canGoBack,
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                                IconButton(
                                    onClick = { webViewRef?.goForward() },
                                    enabled = canGoForward,
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward")
                                }
                                IconButton(onClick = { webViewRef?.reload() }) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Reload page")
                                }
                                IconButton(onClick = { openExternalUrl(context, currentWebUrl) }) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open in external browser")
                                }
                            }
                        }
                    }

                    // Quick Status Footer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (isVideoActivelyPlaying) "Now Playing • Stay Focused" else "Ready to Learn • Half Screen Mode",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedButton(
                            onClick = onClose,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Exit")
                        }
                    }
                }
            }
        }
    }
}
