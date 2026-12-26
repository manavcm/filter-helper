package io.github.manavcm.filterhelper.ask

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.webkit.WebViewAssetLoader
import io.github.manavcm.filterhelper.BuildConfig
import io.github.manavcm.filterhelper.mcp.McpServer
import io.github.manavcm.filterhelper.filter.FilterAdvisor
import io.github.manavcm.filterhelper.filter.Sample
import io.github.manavcm.filterhelper.ui.Look

@Composable
fun AskScreen(question: String, sample: Sample) = Column(
    Modifier.fillMaxSize().background(Look.Paper).windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
) {
    if (BuildConfig.SITE_KEY.isNotEmpty()) Chat(question) else WithoutKey(question, sample)
}

/** The AI Connect chat, on a page the app serves itself. */
@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun Chat(question: String) = AndroidView(modifier = Modifier.fillMaxSize(), factory = { context ->
    // http://localhost is one of the addresses a TensorPass site key works on.
    val assets = WebViewAssetLoader.Builder().setDomain("localhost").setHttpAllowed(true)
        .addPathHandler("/", WebViewAssetLoader.AssetsPathHandler(context)).build()
    WebView(context).apply {
        setBackgroundColor(Look.Paper.toArgb())            // no white flash while the page loads
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowFileAccess = false
        webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? = assets.shouldInterceptRequest(request.url)
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                if (request.url.host == "localhost") return false
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, request.url).addCategory(Intent.CATEGORY_BROWSABLE))
                } catch (_: ActivityNotFoundException) {
                }
                return true
            }
        }
        AskBridge.attach(this)
        loadUrl("${AskBridge.ORIGIN}/ask/index.html?key=${BuildConfig.SITE_KEY}&q=${Uri.encode(question)}")
    }
})

/** Before a site key is set: what the chat would be told, answered on the phone. */
@Composable
private fun WithoutKey(question: String, sample: Sample) = Column(Modifier.fillMaxWidth().padding(20.dp)) {
    Text("Ask", style = MaterialTheme.typography.displaySmall, color = Look.Ink)
    Text(question, Modifier.padding(top = 22.dp).align(Alignment.End).widthIn(max = 300.dp)
        .background(Look.Ink, RoundedCornerShape(20.dp, 20.dp, 6.dp, 20.dp)).padding(16.dp), style = MaterialTheme.typography.bodyLarge, color = Look.Paper)
    Text(McpServer.describe(FilterAdvisor.advise(sample)), Modifier.padding(top = 14.dp).widthIn(max = 340.dp)
        .background(Look.Card, RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp)).padding(16.dp), style = MaterialTheme.typography.bodyLarge, color = Look.Ink)
    Text("This answer comes from the rules in the app. Add a TensorPass site key to turn on the AI chat.",
        Modifier.padding(top = 16.dp), style = MaterialTheme.typography.bodyMedium, color = Look.Soft)
}
