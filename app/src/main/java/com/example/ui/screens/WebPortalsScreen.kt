package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.ScriptureGold

enum class WebPortal(
    val id: String,
    val title: String,
    val domain: String,
    val url: String
) {
    PREGUE_A_PALAVRA(
        id = "pregue_a_palavra",
        title = "Pregue a Palavra",
        domain = "pregueapalavra.simdif.com",
        url = "https://pregueapalavra.simdif.com"
    ),
    REC_ONLINE(
        id = "rec_online",
        title = "Rec Online",
        domain = "reconline.simdif.com",
        url = "https://reconline.simdif.com"
    )
}

@Composable
fun WebPortalsScreen(
    modifier: Modifier = Modifier,
    syncedPortalId: String? = null,
    syncedPortalUrl: String? = null,
    onPortalSelectionChanged: ((portalId: String, url: String) -> Unit)? = null
) {
    val context = LocalContext.current
    var localPortalId by rememberSaveable { mutableStateOf(WebPortal.PREGUE_A_PALAVRA.id) }
    val activePortalId = syncedPortalId?.takeIf { id ->
        WebPortal.entries.any { it.id == id }
    } ?: localPortalId

    val selectedPortal = remember(activePortalId) {
        WebPortal.entries.firstOrNull { it.id == activePortalId } ?: WebPortal.PREGUE_A_PALAVRA
    }

    val initialTargetUrl = remember(selectedPortal.id, syncedPortalUrl) {
        val candidate = syncedPortalUrl.orEmpty()
        if (candidate.startsWith("https://${selectedPortal.domain}")) {
            candidate
        } else {
            selectedPortal.url
        }
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var canGoBack by remember(selectedPortal.id) { mutableStateOf(false) }
    var canGoForward by remember(selectedPortal.id) { mutableStateOf(false) }
    var isLoading by remember(selectedPortal.id) { mutableStateOf(true) }
    var loadProgress by remember(selectedPortal.id) { mutableIntStateOf(0) }
    var currentUrl by remember(selectedPortal.id) { mutableStateOf(initialTargetUrl) }
    var pageErrorMessage by remember(selectedPortal.id) { mutableStateOf<String?>(null) }

    // Apply URL pushed remotely from another device when not currently equal
    LaunchedEffect(syncedPortalUrl, selectedPortal.id) {
        val remoteUrl = syncedPortalUrl.orEmpty()
        val wv = webViewRef ?: return@LaunchedEffect
        if (remoteUrl.startsWith("https://${selectedPortal.domain}") &&
            remoteUrl != currentUrl &&
            remoteUrl != wv.url
        ) {
            currentUrl = remoteUrl
            wv.loadUrl(remoteUrl)
        }
    }

    BackHandler(enabled = canGoBack && webViewRef != null) {
        webViewRef?.goBack()
    }

    fun openInExternalBrowser(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Nenhum navegador encontrado para abrir o link.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("web_portals_screen")
    ) {
        // Portal Selector Header
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WebPortal.entries.forEach { portal ->
                        val isSelected = portal == selectedPortal
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    if (selectedPortal != portal) {
                                        localPortalId = portal.id
                                        onPortalSelectionChanged?.invoke(portal.id, portal.url)
                                    }
                                }
                                .testTag("portal_tab_${portal.id}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) {
                                    ScriptureGold
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Public,
                                    contentDescription = null,
                                    tint = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f, fill = false)) {
                                    Text(
                                        text = portal.title,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = portal.domain,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Compact Browser Toolbar
                Row(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { webViewRef?.goBack() },
                        enabled = canGoBack,
                        modifier = Modifier.testTag("portal_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar página"
                        )
                    }

                    IconButton(
                        onClick = { webViewRef?.goForward() },
                        enabled = canGoForward,
                        modifier = Modifier.testTag("portal_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Avançar página"
                        )
                    }

                    IconButton(
                        onClick = {
                            pageErrorMessage = null
                            webViewRef?.loadUrl(selectedPortal.url)
                            onPortalSelectionChanged?.invoke(selectedPortal.id, selectedPortal.url)
                        },
                        modifier = Modifier.testTag("portal_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Página inicial do portal"
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Conexão segura HTTPS",
                                tint = ScriptureGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentUrl.removePrefix("https://").removePrefix("http://"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            if (isLoading) {
                                webViewRef?.stopLoading()
                            } else {
                                pageErrorMessage = null
                                webViewRef?.reload()
                            }
                        },
                        modifier = Modifier.testTag("portal_refresh_button")
                    ) {
                        Icon(
                            imageVector = if (isLoading) Icons.Default.Close else Icons.Default.Refresh,
                            contentDescription = if (isLoading) "Parar carregamento" else "Recarregar página"
                        )
                    }

                    IconButton(
                        onClick = { openInExternalBrowser(currentUrl) },
                        modifier = Modifier.testTag("portal_open_external_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                            contentDescription = "Abrir no navegador externo"
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = isLoading) {
            LinearProgressIndicator(
                progress = { (loadProgress.coerceIn(5, 100)) / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = ScriptureGold,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }

        // WebView Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            key(selectedPortal.id) {
                PortalWebView(
                    initialUrl = initialTargetUrl,
                    onWebViewCreated = { webView ->
                        webViewRef = webView
                    },
                    onWebViewDisposed = {
                        webViewRef = null
                    },
                    onNavigationChanged = { url, back, forward ->
                        currentUrl = url
                        canGoBack = back
                        canGoForward = forward
                        if (url.startsWith("https://${selectedPortal.domain}") &&
                            url != syncedPortalUrl
                        ) {
                            onPortalSelectionChanged?.invoke(selectedPortal.id, url)
                        }
                    },
                    onLoadingChanged = { loading, progress ->
                        isLoading = loading
                        loadProgress = progress
                    },
                    onMainFrameError = { message ->
                        pageErrorMessage = message
                    },
                    onOpenExternalUri = { uri ->
                        openInExternalBrowser(uri.toString())
                    }
                )
            }

            if (pageErrorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .widthIn(max = 460.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = null,
                                tint = ScriptureGold,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Não foi possível carregar ${selectedPortal.title}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Verifique sua conexão com a internet e tente novamente. ($pageErrorMessage)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { openInExternalBrowser(selectedPortal.url) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Abrir fora")
                                }
                                Button(
                                    onClick = {
                                        pageErrorMessage = null
                                        webViewRef?.loadUrl(selectedPortal.url)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Tentar novamente")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun PortalWebView(
    initialUrl: String,
    onWebViewCreated: (WebView) -> Unit,
    onWebViewDisposed: () -> Unit,
    onNavigationChanged: (url: String, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    onLoadingChanged: (isLoading: Boolean, progress: Int) -> Unit,
    onMainFrameError: (String?) -> Unit,
    onOpenExternalUri: (Uri) -> Unit
) {
    AndroidView(
        modifier = Modifier
            .fillMaxSize()
            .testTag("portal_webview"),
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    builtInZoomControls = true
                    displayZoomControls = false
                    allowFileAccess = false
                    allowContentAccess = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        onLoadingChanged(newProgress < 100, newProgress)
                    }
                }

                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val uri = request?.url ?: return false
                        val scheme = uri.scheme?.lowercase() ?: return false
                        return when (scheme) {
                            "https" -> false
                            "http" -> {
                                val httpsUri = uri.buildUpon().scheme("https").build().toString()
                                view?.loadUrl(httpsUri)
                                true
                            }
                            "mailto", "tel", "whatsapp" -> {
                                onOpenExternalUri(uri)
                                true
                            }
                            else -> true
                        }
                    }

                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        onMainFrameError(null)
                        onLoadingChanged(true, 10)
                        onNavigationChanged(
                            url ?: initialUrl,
                            view?.canGoBack() == true,
                            view?.canGoForward() == true
                        )
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        onLoadingChanged(false, 100)
                        onNavigationChanged(
                            url ?: initialUrl,
                            view?.canGoBack() == true,
                            view?.canGoForward() == true
                        )
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        if (request?.isForMainFrame == true) {
                            onLoadingChanged(false, 0)
                            onMainFrameError(
                                error?.description?.toString()?.takeIf { it.isNotBlank() }
                                    ?: "Falha de rede"
                            )
                        }
                    }
                }

                onWebViewCreated(this)
                loadUrl(initialUrl)
            }
        },
        onRelease = { webView ->
            onWebViewDisposed()
            webView.stopLoading()
            webView.destroy()
        }
    )
}
