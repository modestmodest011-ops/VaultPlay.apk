package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetFileDescriptor
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.core.view.WindowCompat
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.ScannedAudioTrack
import com.example.ui.VaultWebCommand
import com.example.util.UrlDecision
import com.example.util.UrlPolicy
import kotlinx.coroutines.flow.SharedFlow
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FilterInputStream
import java.io.InputStream
import java.io.RandomAccessFile
import java.util.Locale

private const val VAULT_PITCH_BLACK_INT = 0xFF040604.toInt()
private const val LOCAL_TRACK_PATH_PREFIX = "/__vaultplay_local__/track/"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VaultPlayWebView(
    isOnline: Boolean,
    safeTopDp: Float,
    safeBottomDp: Float,
    safeLeftDp: Float,
    safeRightDp: Float,
    fontScale: Float,
    tracksPayloadJson: String,
    findTrackById: (Long) -> ScannedAudioTrack?,
    onRescanMusic: () -> Unit,
    onSetAutoScan: (Boolean) -> Unit,
    onRequestAudioPermission: () -> Unit,
    savedState: Bundle?,
    commands: SharedFlow<VaultWebCommand>,
    onPageStarted: (canGoBack: Boolean) -> Unit,
    onPageVisible: () -> Unit,
    onPageFinished: (canGoBack: Boolean) -> Unit,
    onMainFrameError: (String?) -> Unit,
    onOpenExternalUri: (Uri) -> Unit,
    onBlockedNavigation: () -> Unit,
    onSaveState: (Bundle) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentSafeTopDp by rememberUpdatedState(safeTopDp)
    val currentSafeBottomDp by rememberUpdatedState(safeBottomDp)
    val currentSafeLeftDp by rememberUpdatedState(safeLeftDp)
    val currentSafeRightDp by rememberUpdatedState(safeRightDp)
    val currentFontScale by rememberUpdatedState(fontScale)
    val currentTracksPayloadJson by rememberUpdatedState(tracksPayloadJson)
    val currentFindTrackById by rememberUpdatedState(findTrackById)
    val currentOnRescanMusic by rememberUpdatedState(onRescanMusic)
    val currentOnSetAutoScan by rememberUpdatedState(onSetAutoScan)
    val currentOnRequestAudioPermission by rememberUpdatedState(onRequestAudioPermission)
    val currentOnPageStarted by rememberUpdatedState(onPageStarted)
    val currentOnPageVisible by rememberUpdatedState(onPageVisible)
    val currentOnPageFinished by rememberUpdatedState(onPageFinished)
    val currentOnMainFrameError by rememberUpdatedState(onMainFrameError)
    val currentOnOpenExternalUri by rememberUpdatedState(onOpenExternalUri)
    val currentOnBlockedNavigation by rememberUpdatedState(onBlockedNavigation)
    val currentOnSaveState by rememberUpdatedState(onSaveState)

    var isPageVisibleOrLoaded by remember { mutableStateOf(false) }
    var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    val multiFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        pendingFileCallback?.onReceiveValue(
            if (uris.isEmpty()) null else uris.toTypedArray()
        )
        pendingFileCallback = null
    }
    val singleFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        pendingFileCallback?.onReceiveValue(
            if (uri == null) null else arrayOf(uri)
        )
        pendingFileCallback = null
    }

    val currentView by rememberUpdatedState(androidx.compose.ui.platform.LocalView.current)
    val jsBridge = remember {
        VaultPlayJsBridge(
            mainHandler = Handler(Looper.getMainLooper()),
            onRescan = { currentOnRescanMusic() },
            onSetAutoScan = { enabled -> currentOnSetAutoScan(enabled) },
            onRequestPermission = { currentOnRequestAudioPermission() },
            getStateJson = { currentTracksPayloadJson },
            onSetLightSystemBars = { isLightTop, isLightBottom ->
                val activity = context.findActivity()
                val window = activity?.window
                if (window != null) {
                    val controller = WindowCompat.getInsetsController(window, currentView)
                    controller.isAppearanceLightStatusBars = isLightTop
                    controller.isAppearanceLightNavigationBars = isLightBottom
                }
            }
        )
    }

    val webView = remember {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(VAULT_PITCH_BLACK_INT)
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isVerticalScrollBarEnabled = false
            isHorizontalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER

            val currentWebView = this
            CookieManager.getInstance().apply {
                setAcceptCookie(true)
                setAcceptThirdPartyCookies(currentWebView, false)
            }

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
                setSupportMultipleWindows(false)
                textZoom = 100
                cacheMode = if (isOnline) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    safeBrowsingEnabled = true
                }
            }

            addJavascriptInterface(jsBridge, "VaultPlayAndroid")

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val url = request?.url?.toString()
                    val isMainFrame = request?.isForMainFrame ?: true
                    return when (val decision = UrlPolicy.evaluateNavigation(url, isMainFrame)) {
                        UrlDecision.AllowInWebView -> false
                        is UrlDecision.OpenExternally -> {
                            currentOnOpenExternalUri(Uri.parse(decision.url))
                            true
                        }
                        UrlDecision.Block -> {
                            if (isMainFrame) {
                                currentOnBlockedNavigation()
                            }
                            true
                        }
                    }
                }

                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val uri = request?.url ?: return super.shouldInterceptRequest(view, request)
                    val host = uri.host?.lowercase(Locale.US).orEmpty()
                    val path = uri.path.orEmpty()
                    if (uri.scheme.equals("https", ignoreCase = true) &&
                        (host == UrlPolicy.PRIMARY_HOST || host == "www.${UrlPolicy.PRIMARY_HOST}") &&
                        path.startsWith(LOCAL_TRACK_PATH_PREFIX)
                    ) {
                        val idString = path.removePrefix(LOCAL_TRACK_PATH_PREFIX)
                        val trackId = idString.toLongOrNull()
                        val track = trackId?.let { currentFindTrackById(it) }
                        return serveLocalTrackResponse(context, track, request)
                    }
                    return super.shouldInterceptRequest(view, request)
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    isPageVisibleOrLoaded = false
                    currentOnPageStarted(view?.canGoBack() ?: false)
                }

                override fun onPageCommitVisible(view: WebView?, url: String?) {
                    super.onPageCommitVisible(view, url)
                    isPageVisibleOrLoaded = true
                    view?.let {
                        it.evaluateJavascript(
                            buildVaultPlayEnhancementsScript(
                                safeTopDp = currentSafeTopDp,
                                safeBottomDp = currentSafeBottomDp,
                                safeLeftDp = currentSafeLeftDp,
                                safeRightDp = currentSafeRightDp,
                                fontScale = currentFontScale
                            ),
                            null
                        )
                        pushLibraryStateToWebView(it, currentTracksPayloadJson)
                    }
                    currentOnPageVisible()
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    isPageVisibleOrLoaded = true
                    view?.let {
                        it.evaluateJavascript(
                            buildVaultPlayEnhancementsScript(
                                safeTopDp = currentSafeTopDp,
                                safeBottomDp = currentSafeBottomDp,
                                safeLeftDp = currentSafeLeftDp,
                                safeRightDp = currentSafeRightDp,
                                fontScale = currentFontScale
                            ),
                            null
                        )
                        pushLibraryStateToWebView(it, currentTracksPayloadJson)
                    }
                    currentOnPageFinished(view?.canGoBack() ?: false)
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        currentOnMainFrameError(error?.description?.toString())
                    }
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    webView: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    pendingFileCallback?.onReceiveValue(null)
                    pendingFileCallback = filePathCallback
                    val mimeTypes = resolvePickerMimeTypes(fileChooserParams?.acceptTypes)
                    val allowMultiple =
                        fileChooserParams?.mode == FileChooserParams.MODE_OPEN_MULTIPLE
                    return runCatching {
                        if (allowMultiple) {
                            multiFilePickerLauncher.launch(mimeTypes)
                        } else {
                            singleFilePickerLauncher.launch(mimeTypes)
                        }
                        true
                    }.getOrElse {
                        pendingFileCallback?.onReceiveValue(null)
                        pendingFileCallback = null
                        false
                    }
                }
            }

            setDownloadListener { url, _, _, _, _ ->
                when (val decision = UrlPolicy.evaluateNavigation(url, isMainFrame = true)) {
                    is UrlDecision.OpenExternally -> currentOnOpenExternalUri(Uri.parse(decision.url))
                    UrlDecision.AllowInWebView -> {
                        runCatching { Uri.parse(url) }.getOrNull()?.let(currentOnOpenExternalUri)
                    }
                    UrlDecision.Block -> currentOnBlockedNavigation()
                }
            }

            val restored = savedState?.let { restoreState(it) }
            if (restored == null && UrlPolicy.isSafeInitialUrl(UrlPolicy.PRIMARY_URL)) {
                loadUrl(UrlPolicy.PRIMARY_URL)
            }
        }
    }

    LaunchedEffect(tracksPayloadJson, isPageVisibleOrLoaded) {
        if (isPageVisibleOrLoaded) {
            pushLibraryStateToWebView(webView, tracksPayloadJson)
        }
    }

    LaunchedEffect(safeTopDp, safeBottomDp, safeLeftDp, safeRightDp, fontScale, isPageVisibleOrLoaded) {
        if (isPageVisibleOrLoaded) {
            val topStr = String.format(Locale.US, "%.1f", safeTopDp)
            val bottomStr = String.format(Locale.US, "%.1f", safeBottomDp)
            val leftStr = String.format(Locale.US, "%.1f", safeLeftDp)
            val rightStr = String.format(Locale.US, "%.1f", safeRightDp)
            val fontScaleStr = String.format(Locale.US, "%.3f", fontScale)
            webView.evaluateJavascript(
                "window.__vpUpdateInsets && window.__vpUpdateInsets($topStr, $bottomStr, $leftStr, $rightStr, $fontScaleStr);",
                null
            )
        }
    }

    LaunchedEffect(commands, webView) {
        commands.collect { command ->
            when (command) {
                VaultWebCommand.GoBack -> if (webView.canGoBack()) webView.goBack()
                VaultWebCommand.Reload -> webView.reload()
            }
        }
    }

    DisposableEffect(lifecycleOwner, webView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> webView.onResume()
                Lifecycle.Event.ON_PAUSE -> webView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            val bundle = Bundle()
            webView.saveState(bundle)
            currentOnSaveState(bundle)
            pendingFileCallback?.onReceiveValue(null)
            pendingFileCallback = null
            webView.removeJavascriptInterface("VaultPlayAndroid")
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        update = { view ->
            view.settings.cacheMode =
                if (isOnline) WebSettings.LOAD_DEFAULT else WebSettings.LOAD_CACHE_ELSE_NETWORK
        },
        modifier = modifier.testTag("vaultplay_webview")
    )
}

private class VaultPlayJsBridge(
    private val mainHandler: Handler,
    private val onRescan: () -> Unit,
    private val onSetAutoScan: (Boolean) -> Unit,
    private val onRequestPermission: () -> Unit,
    private val getStateJson: () -> String,
    private val onSetLightSystemBars: (Boolean, Boolean) -> Unit
) {
    @JavascriptInterface
    fun rescanMusic() {
        mainHandler.post { onRescan() }
    }

    @JavascriptInterface
    fun setAutoScan(enabled: Boolean) {
        mainHandler.post { onSetAutoScan(enabled) }
    }

    @JavascriptInterface
    fun requestAudioPermission() {
        mainHandler.post { onRequestPermission() }
    }

    @JavascriptInterface
    fun setLightSystemBars(isLightTop: Boolean, isLightBottom: Boolean) {
        mainHandler.post { onSetLightSystemBars(isLightTop, isLightBottom) }
    }

    @JavascriptInterface
    fun getLibraryStateJson(): String = getStateJson()
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}

private fun pushLibraryStateToWebView(webView: WebView, payloadJson: String) {
    val quotedJson = JSONObject.quote(payloadJson)
    webView.evaluateJavascript(
        "window.__vpOnLibraryUpdate && window.__vpOnLibraryUpdate($quotedJson);",
        null
    )
}

private fun serveLocalTrackResponse(
    context: Context,
    track: ScannedAudioTrack?,
    request: WebResourceRequest
): WebResourceResponse {
    val corsOrigin = UrlPolicy.PRIMARY_URL
    if (request.method.equals("OPTIONS", ignoreCase = true)) {
        return WebResourceResponse(
            "text/plain",
            "UTF-8",
            204,
            "No Content",
            mapOf(
                "Access-Control-Allow-Origin" to corsOrigin,
                "Access-Control-Allow-Methods" to "GET, HEAD, OPTIONS",
                "Access-Control-Allow-Headers" to "Range",
                "Access-Control-Max-Age" to "3600"
            ),
            ByteArrayInputStream(ByteArray(0))
        )
    }

    if (track == null) {
        return WebResourceResponse(
            "text/plain",
            "UTF-8",
            404,
            "Not Found",
            mapOf("Access-Control-Allow-Origin" to corsOrigin),
            ByteArrayInputStream(ByteArray(0))
        )
    }

    val mimeType = track.mimeType.ifBlank { "audio/mpeg" }
    val rangeHeader = request.requestHeaders?.entries
        ?.firstOrNull { it.key.equals("Range", ignoreCase = true) }
        ?.value

    return runCatching {
        val trackUri = Uri.parse(track.contentUri)
        if (trackUri.scheme.equals("file", ignoreCase = true)) {
            val file = File(trackUri.path.orEmpty())
            if (!file.exists() || !file.canRead()) {
                return notFoundAudioResponse(corsOrigin)
            }
            val totalLength = file.length()
            buildRangedAudioResponse(
                mimeType = mimeType,
                corsOrigin = corsOrigin,
                totalLength = totalLength,
                rangeHeader = rangeHeader,
                openSlice = { start, count ->
                    if (start == 0L && count == totalLength) {
                        BufferedInputStream(FileInputStream(file), 65536)
                    } else {
                        BufferedInputStream(RandomAccessBoundedInputStream(file, start, count), 65536)
                    }
                }
            )
        } else {
            val afd = context.contentResolver.openAssetFileDescriptor(trackUri, "r")
            val afdLength = afd?.length ?: AssetFileDescriptor.UNKNOWN_LENGTH
            val totalLength = when {
                afdLength > 0L -> afdLength
                track.sizeBytes > 0L -> track.sizeBytes
                else -> -1L
            }
            if (afd != null && totalLength > 0L) {
                buildRangedAudioResponse(
                    mimeType = mimeType,
                    corsOrigin = corsOrigin,
                    totalLength = totalLength,
                    rangeHeader = rangeHeader,
                    openSlice = { start, count ->
                        val rawStream = BufferedInputStream(afd.createInputStream(), 65536)
                        if (start > 0L) skipFully(rawStream, start)
                        BoundedAssetInputStream(rawStream, afd, count)
                    },
                    onErrorCleanup = { runCatching { afd.close() } }
                )
            } else {
                runCatching { afd?.close() }
                val stream = context.contentResolver.openInputStream(trackUri)
                    ?: return notFoundAudioResponse(corsOrigin)
                WebResourceResponse(
                    mimeType,
                    null,
                    200,
                    "OK",
                    mapOf(
                        "Access-Control-Allow-Origin" to corsOrigin,
                        "Accept-Ranges" to "none",
                        "Cache-Control" to "no-store"
                    ),
                    stream
                )
            }
        }
    }.getOrElse {
        notFoundAudioResponse(corsOrigin)
    }
}

private inline fun buildRangedAudioResponse(
    mimeType: String,
    corsOrigin: String,
    totalLength: Long,
    rangeHeader: String?,
    openSlice: (start: Long, count: Long) -> InputStream,
    onErrorCleanup: () -> Unit = {}
): WebResourceResponse {
    if (rangeHeader != null && totalLength > 0L) {
        val parsed = parseByteRange(rangeHeader, totalLength)
        if (parsed == null) {
            onErrorCleanup()
            return WebResourceResponse(
                "text/plain",
                "UTF-8",
                416,
                "Range Not Satisfiable",
                mapOf(
                    "Content-Range" to "bytes */$totalLength",
                    "Access-Control-Allow-Origin" to corsOrigin
                ),
                ByteArrayInputStream(ByteArray(0))
            )
        }
        val (start, end) = parsed
        val count = (end - start) + 1L
        val sliceStream = openSlice(start, count)
        return WebResourceResponse(
            mimeType,
            null,
            206,
            "Partial Content",
            mapOf(
                "Content-Type" to mimeType,
                "Accept-Ranges" to "bytes",
                "Content-Range" to "bytes $start-$end/$totalLength",
                "Content-Length" to count.toString(),
                "Access-Control-Allow-Origin" to corsOrigin,
                "Access-Control-Expose-Headers" to "Content-Range, Content-Length, Accept-Ranges",
                "Cache-Control" to "no-store"
            ),
            sliceStream
        )
    }

    val fullStream = openSlice(0L, totalLength)
    return WebResourceResponse(
        mimeType,
        null,
        200,
        "OK",
        mapOf(
            "Content-Type" to mimeType,
            "Accept-Ranges" to "bytes",
            "Content-Length" to totalLength.toString(),
            "Access-Control-Allow-Origin" to corsOrigin,
            "Access-Control-Expose-Headers" to "Content-Range, Content-Length, Accept-Ranges",
            "Cache-Control" to "no-store"
        ),
        fullStream
    )
}

private fun parseByteRange(header: String, totalLength: Long): Pair<Long, Long>? {
    if (!header.startsWith("bytes=", ignoreCase = true) || totalLength <= 0L) return null
    val spec = header.substringAfter('=').substringBefore(',').trim()
    val dashIdx = spec.indexOf('-')
    if (dashIdx < 0) return null
    val startPart = spec.substring(0, dashIdx).trim()
    val endPart = spec.substring(dashIdx + 1).trim()

    val start: Long
    val end: Long
    if (startPart.isEmpty()) {
        val suffixLen = endPart.toLongOrNull() ?: return null
        if (suffixLen <= 0L) return null
        start = (totalLength - suffixLen).coerceAtLeast(0L)
        end = totalLength - 1L
    } else {
        start = startPart.toLongOrNull() ?: return null
        end = if (endPart.isEmpty()) {
            totalLength - 1L
        } else {
            (endPart.toLongOrNull() ?: return null).coerceAtMost(totalLength - 1L)
        }
    }
    return if (start in 0L..end) start to end else null
}

private fun notFoundAudioResponse(corsOrigin: String): WebResourceResponse {
    return WebResourceResponse(
        "text/plain",
        "UTF-8",
        404,
        "Not Found",
        mapOf("Access-Control-Allow-Origin" to corsOrigin),
        ByteArrayInputStream(ByteArray(0))
    )
}

private fun skipFully(stream: InputStream, bytesToSkip: Long) {
    var remaining = bytesToSkip
    val scratch = ByteArray(8192)
    while (remaining > 0L) {
        val skipped = stream.skip(remaining)
        if (skipped > 0L) {
            remaining -= skipped
        } else {
            val read = stream.read(scratch, 0, minOf(scratch.size.toLong(), remaining).toInt())
            if (read < 0) break
            remaining -= read
        }
    }
}

private class BoundedAssetInputStream(
    delegate: InputStream,
    private val afd: AssetFileDescriptor,
    private var remainingBytes: Long
) : FilterInputStream(delegate) {
    override fun read(): Int {
        if (remainingBytes <= 0L) return -1
        val value = super.read()
        if (value >= 0) remainingBytes--
        return value
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (remainingBytes <= 0L) return -1
        val toRead = minOf(len.toLong(), remainingBytes).toInt()
        val count = super.read(b, off, toRead)
        if (count > 0) remainingBytes -= count
        return count
    }

    override fun close() {
        try {
            super.close()
        } finally {
            runCatching { afd.close() }
        }
    }
}

private class RandomAccessBoundedInputStream(
    file: File,
    startOffset: Long,
    private var remainingBytes: Long
) : InputStream() {
    private val raf = RandomAccessFile(file, "r").apply {
        seek(startOffset)
    }

    override fun read(): Int {
        if (remainingBytes <= 0L) return -1
        val value = raf.read()
        if (value >= 0) remainingBytes--
        return value
    }

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (remainingBytes <= 0L) return -1
        val toRead = minOf(len.toLong(), remainingBytes).toInt()
        val count = raf.read(b, off, toRead)
        if (count > 0) remainingBytes -= count
        return count
    }

    override fun close() {
        runCatching { raf.close() }
    }
}

private fun resolvePickerMimeTypes(acceptTypes: Array<String>?): Array<String> {
    if (acceptTypes.isNullOrEmpty()) return arrayOf("audio/*", "*/*")
    val mapped = acceptTypes
        .flatMap { it.split(",") }
        .map { it.trim().lowercase() }
        .filter { it.isNotBlank() }
        .mapNotNull { token ->
            when {
                token.contains("/") -> token
                token in setOf(
                    ".mp3", ".wav", ".m4a", ".aac", ".flac", ".ogg", ".oga", ".opus",
                    ".wma", ".amr", ".awb", ".3gp", ".3ga", ".m4b", ".aiff", ".aif",
                    ".alac", ".mid", ".midi", ".mka", ".ac3", ".webm"
                ) -> "audio/*"
                token in setOf(".jpg", ".jpeg", ".png", ".webp", ".gif") -> "image/*"
                else -> null
            }
        }
        .distinct()
    return if (mapped.isEmpty()) arrayOf("audio/*", "*/*") else mapped.toTypedArray()
}
