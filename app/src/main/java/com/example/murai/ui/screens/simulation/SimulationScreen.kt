package com.example.murai.ui.screens.simulation

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PrecisionManufacturing
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.murai.data.model.Experiment
import com.example.murai.ui.theme.MuraiTheme

/**
 * Local Android WebView runner safely optimized for Android 7 (API 24) on Intel Atom hardware.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SimulationScreen(
    experiment: Experiment,
    enableHardwareAcceleration: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primaryAccent = MuraiTheme.colors.primaryAccent
    val surfaceOverlay = MuraiTheme.colors.surfaceOverlay
    val onSurfaceText = MuraiTheme.colors.onSurfaceText
    val isDark = MuraiTheme.colors.isDarkMode
    val screenBg = if (isDark) Color(0xFF0B0C0E) else Color(0xFFF3F4F6)

    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }

    val simulationUrl = remember(experiment, isDark) {
        val simPath = experiment.simulationPath.orEmpty()
        val path = if (simPath.isNotBlank()) {
            simPath
        } else {
            val safeId = experiment.id.ifBlank { "exp_unknown" }
            "simulations/${safeId.replace("exp_", "")}.html"
        }
        val themeParam = if (isDark) "dark" else "light"
        "file:///android_asset/$path?theme=$themeParam"
    }

    // Safely hold WebView reference outside of Compose MutableState to prevent proxy casting crashes
    val webViewRef = remember { arrayOf<WebView?>(null) }

    BackHandler {
        val wv = webViewRef[0]
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onBackClick()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        webViewRef[0]?.onPause()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        webViewRef[0]?.onResume()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg)
    ) {
        // Top Apple-Style Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(surfaceOverlay)
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable { onBackClick() }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Back",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = primaryAccent
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = experiment.shortTitle.orEmpty().ifBlank { experiment.title },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = onSurfaceText,
                        letterSpacing = (-0.3).sp
                    )
                    Text(
                        text = "Interactive Physics Simulation",
                        fontSize = 12.sp,
                        color = if (isDark) Color(0xFF98989D) else Color(0xFF6E6E73),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Reload Action Pill
            IconButton(
                onClick = {
                    try {
                        webViewRef[0]?.reload()
                    } catch (_: Exception) {
                    }
                },
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(surfaceOverlay)
                    .pointerHoverIcon(PointerIcon.Hand)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reload Simulation",
                    tint = primaryAccent
                )
            }
        }

        // WebView Runner Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(22.dp))
        ) {
            AndroidView(
                factory = { ctx ->
                    // Wrapping WebView inside a FrameLayout prevents View hierarchy detachment crashes in Compose
                    FrameLayout(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )

                        val webView = WebView(ctx).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )

                            // Apply Hardware Acceleration toggle
                            post {
                                try {
                                    if (enableHardwareAcceleration) {
                                        setLayerType(View.LAYER_TYPE_HARDWARE, null)
                                    } else {
                                        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
                                    }
                                } catch (_: Exception) {}
                            }

                            isFocusable = true
                            isFocusableInTouchMode = true

                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                allowFileAccess = true
                                allowContentAccess = true
                                @Suppress("DEPRECATION")
                                allowFileAccessFromFileURLs = true
                                @Suppress("DEPRECATION")
                                allowUniversalAccessFromFileURLs = true
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                builtInZoomControls = false
                                displayZoomControls = false
                                cacheMode = WebSettings.LOAD_DEFAULT
                            }

                            webChromeClient = WebChromeClient()

                            webViewClient = object : WebViewClient() {
                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    isLoading = true
                                    hasError = false
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    super.onReceivedError(view, request, error)
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                        hasError = true
                                    }
                                }
                            }

                            try {
                                loadUrl(simulationUrl)
                            } catch (_: Exception) {
                                hasError = true
                                isLoading = false
                            }
                        }
                        webViewRef[0] = webView
                        addView(webView)
                    }
                },
                update = { _ ->
                    val targetLayer = if (enableHardwareAcceleration) {
                        View.LAYER_TYPE_HARDWARE
                    } else {
                        View.LAYER_TYPE_SOFTWARE
                    }
                    webViewRef[0]?.let { wv ->
                        if (wv.layerType != targetLayer) {
                            wv.setLayerType(targetLayer, null)
                        }
                    }
                },
                onRelease = { frameLayout ->
                    try {
                        val webView = webViewRef[0]
                        if (webView != null) {
                            frameLayout.removeView(webView)
                            webView.stopLoading()
                            webView.clearHistory()
                            webView.removeAllViews()
                            webView.destroy()
                        }
                        webViewRef[0] = null
                    } catch (_: Exception) {}
                },
                modifier = Modifier.fillMaxSize()
            )

            // Loading Indicator Overlay
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xD9090D16)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = primaryAccent)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Loading Interactive Physics Simulation...",
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }

            // Error Overlay
            if (hasError) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xF2090D16))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Simulation File Not Found",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please place your single HTML simulation file in app/src/main/assets/simulations/ (${experiment.simulationPath}).",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}
