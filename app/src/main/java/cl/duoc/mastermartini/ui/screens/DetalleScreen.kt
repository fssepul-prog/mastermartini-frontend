package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.model.Contenido
import cl.duoc.mastermartini.model.Modulo
import cl.duoc.mastermartini.model.Receta
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.ImagenContenido
import cl.duoc.mastermartini.ui.components.VideoEmbebido
import cl.duoc.mastermartini.viewmodel.CarroViewModel
import cl.duoc.mastermartini.viewmodel.CatalogoUiState
import cl.duoc.mastermartini.viewmodel.CatalogoViewModel
import cl.duoc.mastermartini.viewmodel.ContenidoViewModel
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.ui.components.FilaProducto
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState

// Teléfono: el detalle es su propia ruta; la flecha y el botón atrás del sistema vuelven a la lista.
@Composable
fun DetalleScreen(
    viewModel: ContenidoViewModel,
    catalogo: CatalogoViewModel,
    carro: CarroViewModel,
    onProducto: (Producto) -> Unit,
    onIniciarSesion: () -> Unit,
    onVolver: () -> Unit,
) {
    val estado by viewModel.estado.collectAsState()
    val productos by catalogo.estado.collectAsState()
    val contenido = estado.seleccionado
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { catalogo.cargar() }
    AvisoCarro(carro, snackbar, onIniciarSesion)
    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            BarraSuperior(contenido?.tipo?.name ?: "") {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        },
    ) { padding ->
        if (contenido != null) {
            DetalleContenido(contenido, Modifier.padding(padding), productos, onProducto, onAgregarTodos = { carro.agregar(it) })
        }
    }
}

@Composable
fun DetalleContenido(
    contenido: Contenido,
    modifier: Modifier = Modifier,
    catalogo: CatalogoUiState = CatalogoUiState(),
    onProducto: (Producto) -> Unit = {},
    onAgregarTodos: (List<Producto>) -> Unit = {},
) {
    var moduloActual by remember(contenido.id) { mutableIntStateOf(0) }
    val modulo = contenido.modulos.getOrNull(moduloActual)
    val scroll = rememberScrollState()
    // Al elegir un módulo sube la pantalla para que se vea su video.
    LaunchedEffect(moduloActual) { scroll.animateScrollTo(0) }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(scroll).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val video = modulo?.video ?: contenido.video
        if (video != null) {
            VideoEmbebido(video.videoId, Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        } else {
            ImagenContenido(contenido.tipo, contenido.imagen, Modifier.fillMaxWidth().height(200.dp))
        }
        Text("${contenido.tipo.name.uppercase()} · ${contenido.categoria.etiqueta}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(contenido.titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(contenido.detalle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(contenido.descripcion)
        if (modulo != null) ListaModulos(contenido.modulos, moduloActual) { moduloActual = it }
        (modulo?.receta ?: contenido.receta)?.let { SeccionesReceta(it) }
        val insumos = catalogo.insumos(modulo?.insumos ?: contenido.insumos)
        if (insumos.isNotEmpty()) {
            TituloSeccion("Productos Master Martini para esta receta")
            insumos.forEach { p -> FilaProducto(p, onClick = { onProducto(p) }, detalle = "${p.formato} · ${p.categoria}") }
            Button(onClick = { onAgregarTodos(insumos) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                Text("  Añadir todos al carro")
            }
        }
        if (video != null) {
            val uriHandler = LocalUriHandler.current
            Text("Video referencial: ${video.titulo} · YouTube", style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = { uriHandler.openUri("https://www.youtube.com/watch?v=${video.videoId}") }) {
                Text("Abrir en YouTube")
            }
        }
    }
}

@Composable
private fun ListaModulos(modulos: List<Modulo>, actual: Int, onElegir: (Int) -> Unit) {
    TituloSeccion("Módulos")
    modulos.forEachIndexed { indice, modulo ->
        ListItem(
            headlineContent = { Text("${indice + 1}. ${modulo.titulo}") },
            supportingContent = { Text(modulo.detalle) },
            colors = ListItemDefaults.colors(
                containerColor = if (indice == actual) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
            ),
            modifier = Modifier.selectable(selected = indice == actual, onClick = { onElegir(indice) }),
        )
    }
}

@Composable
private fun SeccionesReceta(receta: Receta) {
    if (receta.ingredientes.isNotEmpty()) {
        TituloSeccion("Ingredientes")
        receta.ingredientes.forEach { ingrediente ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(ingrediente.nombre, Modifier.weight(1f))
                Text(ingrediente.cantidad, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 12.dp))
            }
        }
    }
    if (receta.implementos.isNotEmpty()) {
        TituloSeccion("Implementos")
        receta.implementos.forEach { Text("• $it") }
    }
    if (receta.resumen.isNotEmpty()) {
        TituloSeccion("Resumen")
        receta.resumen.forEachIndexed { indice, paso -> Text("${indice + 1}. $paso") }
    }
}

@Composable
private fun TituloSeccion(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
}
