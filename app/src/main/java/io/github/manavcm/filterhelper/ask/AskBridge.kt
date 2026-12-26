package io.github.manavcm.filterhelper.ask

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import io.github.manavcm.filterhelper.mcp.McpServer
import org.json.JSONObject

/**
 * Carries the chat's MCP messages from the page to the Kotlin server and back.
 * Only the app's own page can use it, never a page the visitor is sent to.
 */
object AskBridge {
    const val ORIGIN = "http://localhost"

    @SuppressLint("RequiresFeature")
    fun attach(view: WebView): Boolean {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) return false
        WebViewCompat.addWebMessageListener(view, "FilterTools", setOf(ORIGIN)) { _, message, _, isMainFrame, reply ->
            val sent = runCatching { JSONObject(message.data ?: "") }.getOrNull()
            if (isMainFrame && sent != null) {
                val answer = McpServer.answer(sent.optString("body"))
                reply.postMessage(JSONObject().put("call", sent.optInt("call")).put("status", answer.status).put("body", answer.body).toString())
            }
        }
        return true
    }
}
