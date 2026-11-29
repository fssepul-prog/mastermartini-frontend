package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.ItemCarro
import cl.duoc.mastermartini.data.model.formatoPesos
import cl.duoc.mastermartini.navigation.Rutas
import cl.duoc.mastermartini.ui.components.BarraInferior
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.ImagenRemota
import cl.duoc.mastermartini.ui.components.SelectorCantidad
import cl.duoc.mastermartini.viewmodel.CarroViewModel
import cl.duoc.mastermartini.viewmodel.totalCarro

// Carro de compras guardado en el teléfono. "Continuar compra" lleva a confirmar el pedido en ms-pedidos.
@Composable
fun CarroScreen(viewModel: CarroViewModel, onIr: (Rutas) -> Unit, onIniciarSesion: () -> Unit, onComprar: () -> Unit) {
    val items by viewModel.items.collectAsState()
    val conSesion by viewModel.conSesion.collectAsState()

    Scaffold(
        topBar = { BarraSuperior("Carro") },
        bottomBar = { BarraInferior(Rutas.Carro, onIr) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            when {
                !conSesion -> Vacio(
                    "Inicia sesión para usar el carro",
                    "Así guardamos tus productos y luego podrás enviar tu pedido.",
                ) { Button(onClick = onIniciarSesion) { Text("Iniciar sesión") } }
                items.isEmpty() -> Vacio(
                    "Tu carro está vacío",
                    "Agrega productos desde el catálogo o desde los insumos de una receta.",
                ) { Button(onClick = { onIr(Rutas.Catalogo) }) { Text("Ver catálogo") } }
                else -> {
                    LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(items, key = { it.codigo }) { item ->
                            FilaCarro(item, onCantidad = { viewModel.cambiarCantidad(item.codigo, it) }, onQuitar = { viewModel.quitar(item.codigo) })
                        }
                        item { TextButton(onClick = viewModel::vaciar) { Text("Vaciar carro", color = MaterialTheme.colorScheme.error) } }
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Total referencial", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatoPesos(totalCarro(items)), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = onComprar) { Text("Continuar compra") }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilaCarro(item: ItemCarro, onCantidad: (Int) -> Unit, onQuitar: () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ImagenRemota(item.imagen, null, Modifier.size(64.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(item.nombre, fontWeight = FontWeight.Bold)
                Text("${item.formato} · ${formatoPesos(item.precio)} c/u", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                SelectorCantidad(item.cantidad, onCantidad)
                Text("Subtotal ${formatoPesos(item.subtotal)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onQuitar) { Icon(Icons.Default.Delete, contentDescription = "Quitar ${item.nombre}") }
        }
    }
}

@Composable
private fun Vacio(titulo: String, texto: String, accion: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(texto, color = MaterialTheme.colorScheme.onSurfaceVariant)
        accion()
    }
}

// Muestra el aviso del carro; si falta la sesión, ofrece iniciarla.
@Composable
fun AvisoCarro(carro: CarroViewModel, snackbar: SnackbarHostState, onIniciarSesion: () -> Unit) {
    val aviso by carro.aviso.collectAsState()
    val sinSesion = aviso?.startsWith("Inicia sesión") == true
    LaunchedEffect(aviso) {
        aviso?.let {
            val r = snackbar.showSnackbar(it, actionLabel = if (sinSesion) "Iniciar sesión" else null)
            carro.ocultarAviso() // después de mostrarlo: si se borra antes, el efecto se cancela
            if (r == SnackbarResult.ActionPerformed) onIniciarSesion()
        }
    }
}
