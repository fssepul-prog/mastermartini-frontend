package cl.duoc.mastermartini.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

private val cliente = OkHttpClient()
private val cache = LruCache<String, ImageBitmap>(40) // guarda las últimas imágenes para no descargarlas otra vez al hacer scroll

// Imagen descargada desde internet (TheMealDB o ms-catalogo). Sin dirección, mientras carga o si falla, muestra un ícono.
@Composable
fun ImagenRemota(url: String?, descripcion: String?, modifier: Modifier = Modifier) {
    val imagen by produceState(url?.let(cache::get), url) {
        if (value == null && url != null) {
            value = withContext(Dispatchers.IO) {
                runCatching {
                    cliente.newCall(Request.Builder().url(url).build()).execute().use { r ->
                        r.body?.byteStream()?.use(BitmapFactory::decodeStream)?.asImageBitmap()
                    }
                }.getOrNull()
            }?.also { cache.put(url, it) }
        }
    }
    val forma = modifier.clip(RoundedCornerShape(12.dp))
    imagen?.let {
        Image(it, contentDescription = descripcion, contentScale = ContentScale.Crop, modifier = forma)
    } ?: Box(forma.background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.Star, contentDescription = descripcion, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
    }
}
