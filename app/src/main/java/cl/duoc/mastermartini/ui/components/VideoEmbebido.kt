package cl.duoc.mastermartini.ui.components

import android.graphics.Color
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

// WebView: un navegador pequeño dentro de la pantalla, que reproduce el video de YouTube sin salir de la app.
@Composable
fun VideoEmbebido(videoId: String, modifier: Modifier = Modifier) {
    key(videoId) { // en tablet el detalle cambia sin salir de la pantalla: otro video necesita otro WebView
        AndroidView(
            modifier = modifier,
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true // el reproductor de YouTube lo necesita
                    webChromeClient = WebChromeClient()
                    webViewClient = WebViewClient()
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    setBackgroundColor(Color.BLACK)
                    // Página propia con un iframe: abrir la URL del embed directo dejaba la imagen en blanco.
                    val html = """<html><body style="margin:0;background:#000"><iframe width="100%" height="100%" style="border:0;position:fixed;inset:0" allow="autoplay; encrypted-media; fullscreen" src="https://www.youtube-nocookie.com/embed/$videoId?playsinline=1"></iframe></body></html>"""
                    loadDataWithBaseURL("https://mastermartini.cl", html, "text/html", "utf-8", null) // sin esta dirección YouTube rechaza el video
                }
            },
            onRelease = { it.destroy() }, // detiene el audio al salir de la pantalla
        )
    }
}
