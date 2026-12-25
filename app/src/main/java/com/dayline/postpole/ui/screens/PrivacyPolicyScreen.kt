package com.dayline.postpole.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.dayline.postpole.ui.components.DaylineBackLink
import com.dayline.postpole.ui.theme.DaylineTheme

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    val colors = DaylineTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        DaylineBackLink(
            label = "Data and privacy",
            onClick = onBack,
            modifier = Modifier.padding(start = 26.dp)
        )
        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = { context ->
                val policy = context.assets.open("index.html").bufferedReader().use { it.readText() }
                WebView(context).apply {
                    setBackgroundColor(colors.bg.toArgb())
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.blockNetworkLoads = true
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView,
                            request: WebResourceRequest
                        ): Boolean {
                            if (request.isForMainFrame && request.url.scheme == "mailto") {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_SENDTO, request.url))
                                } catch (_: ActivityNotFoundException) {
                                    Toast.makeText(context, "No email app available", Toast.LENGTH_SHORT).show()
                                }
                            }
                            return true
                        }
                    }
                    loadDataWithBaseURL(null, policy, "text/html", "UTF-8", null)
                }
            },
            onRelease = { it.destroy() }
        )
    }
}
