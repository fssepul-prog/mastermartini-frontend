package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.Postre
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.ImagenRemota
import cl.duoc.mastermartini.ui.components.VideoEmbebido
import cl.duoc.mastermartini.viewmodel.PostresViewModel

// Lista de postres de TheMealDB (API externa) con búsqueda por nombre.
@Composable
fun PostresScreen(viewModel: PostresViewModel, onAbrir: (String) -> Unit, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsState()
    LaunchedEffect(Unit) { viewModel.cargar() }
    Scaffold(topBar = { BarraSuperior("Postres del mundo") { BotonVolver(onVolver) } }) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            item {
                OutlinedTextField(
                    value = estado.busqueda,
                    onValueChange = viewModel::onBusqueda,
                    label = { Text("Buscar postre (en inglés)") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    "Recetas internacionales de TheMealDB. Vienen en inglés, tal como las entrega la fuente.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            }
            when {
                estado.cargando -> item { Cargando() }
                estado.error != null -> item { ErrorConReintento(estado.error!!, viewModel::cargar) }
                estado.filtrados.isEmpty() -> item { Text("No hay postres que coincidan con \"${estado.busqueda.trim()}\".") }
            }
            items(estado.filtrados, key = { it.idMeal }) { postre ->
                ListItem(
                    headlineContent = { Text(postre.strMeal, fontWeight = FontWeight.Bold) },
                    supportingContent = postre.pais?.let { { Text(it) } },
                    leadingContent = { ImagenRemota(postre.miniatura, null, Modifier.size(56.dp)) },
                    modifier = Modifier.clickable { onAbrir(postre.idMeal) },
                )
            }
        }
    }
}

// Detalle de un postre: foto o video, país, ingredientes y preparación.
@Composable
fun PostreDetalleScreen(viewModel: PostresViewModel, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsState()
    val postre = estado.detalle
    Scaffold(topBar = { BarraSuperior(postre?.nombre ?: "Postre") { BotonVolver(onVolver) } }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                estado.cargandoDetalle -> Cargando()
                estado.errorDetalle != null -> Box(Modifier.padding(24.dp)) { Text(estado.errorDetalle!!, color = MaterialTheme.colorScheme.error) }
                postre != null -> DetallePostre(postre)
            }
        }
    }
}

@Composable
private fun DetallePostre(postre: Postre) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (postre.videoId != null) {
            VideoEmbebido(postre.videoId, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        } else {
            ImagenRemota(postre.imagen, postre.nombre, Modifier.fillMaxWidth().height(220.dp))
        }
        Text(
            listOfNotNull("POSTRE INTERNACIONAL", postre.pais?.uppercase()).joinToString(" · "),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(postre.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Seccion("Ingredientes (en inglés)")
        postre.ingredientes.forEach {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(it.nombre, Modifier.weight(1f))
                Text(it.cantidad, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 12.dp))
            }
        }
        Seccion("Preparación")
        postre.pasos.forEach { Text(it) }
        if (postre.videoId != null) {
            val uriHandler = LocalUriHandler.current
            OutlinedButton(onClick = { uriHandler.openUri("https://www.youtube.com/watch?v=${postre.videoId}") }) {
                Text("Abrir en YouTube")
            }
        }
        Text("Fuente: TheMealDB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun Seccion(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun BotonVolver(onVolver: () -> Unit) {
    IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
}

@Composable
private fun Cargando() {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

@Composable
fun ErrorConReintento(mensaje: String, onReintentar: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(mensaje, color = MaterialTheme.colorScheme.error)
        OutlinedButton(onClick = onReintentar) { Text("Reintentar") }
    }
}
