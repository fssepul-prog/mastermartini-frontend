package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.EstadoPedido
import cl.duoc.mastermartini.data.model.Pedido
import cl.duoc.mastermartini.navigation.Rutas
import cl.duoc.mastermartini.ui.components.BarraInferior
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.DetallePedido
import cl.duoc.mastermartini.ui.components.TarjetaPedido
import cl.duoc.mastermartini.ui.components.pestanasAdmin
import cl.duoc.mastermartini.viewmodel.VentasViewModel
import cl.duoc.mastermartini.viewmodel.siguientesEstados

// Pedidos para el vendedor y el administrador. El administrador además llega a los reportes desde aquí.
@Composable
fun VentasScreen(
    viewModel: VentasViewModel,
    titulo: String,
    onAbrir: (Pedido) -> Unit,
    onIr: ((Rutas) -> Unit)? = null, // solo el administrador tiene barra inferior
    onReportes: (() -> Unit)? = null,
    onCerrarSesion: (() -> Unit)? = null,
) {
    val estado by viewModel.estado.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { viewModel.cargar() }
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.ocultarMensaje()
        }
    }

    Scaffold(
        topBar = { BarraSuperior(titulo) },
        bottomBar = { onIr?.let { BarraInferior(Rutas.AdminVentas, it, pestanasAdmin) } },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (onReportes != null || onCerrarSesion != null) {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    onReportes?.let { item { Button(onClick = it) { Text("Ver reportes de ventas") } } }
                    onCerrarSesion?.let {
                        item {
                            TextButton(onClick = it) {
                                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                                Text("  Cerrar sesión")
                            }
                        }
                    }
                }
            }
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = estado.filtro == null, onClick = { viewModel.filtrar(null) }, label = { Text("Todos") }) }
                items(EstadoPedido.entries) { e ->
                    FilterChip(selected = estado.filtro == e, onClick = { viewModel.filtrar(e) }, label = { Text(e.etiqueta) })
                }
                item {
                    IconButton(onClick = viewModel::cargar) { Icon(Icons.Default.Refresh, contentDescription = "Actualizar pedidos") }
                }
            }
            Box(Modifier.fillMaxSize()) {
                when {
                    estado.cargando && estado.pedidos.isEmpty() -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                    estado.pedidos.isEmpty() -> Text(
                        "No hay pedidos con este estado.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                    else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(estado.pedidos, key = { it.id }) { p ->
                            TarjetaPedido(p, onClick = {
                                viewModel.seleccionar(p)
                                onAbrir(p)
                            }, mostrarCliente = true)
                        }
                    }
                }
            }
        }
    }
}

// Detalle con los botones para avanzar el estado según las reglas del pedido.
@Composable
fun PedidoGestionScreen(viewModel: VentasViewModel, onVolver: () -> Unit) {
    val estado by viewModel.estado.collectAsState()
    val pedido = estado.seleccionado
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.ocultarMensaje()
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior(pedido?.let { "Pedido N° ${it.id}" }.orEmpty()) {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (pedido == null) return@Scaffold
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DetallePedido(pedido, mostrarCliente = true)
            val siguientes = siguientesEstados(pedido)
            if (siguientes.isEmpty()) {
                Text("Este pedido ya terminó.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            siguientes.forEach { s ->
                val modificador = Modifier.fillMaxWidth().height(52.dp)
                if (s == EstadoPedido.CANCELADO) {
                    OutlinedButton(onClick = { viewModel.cambiarEstado(pedido, s) }, modifier = modificador) {
                        Text("Cancelar pedido", color = MaterialTheme.colorScheme.error)
                    }
                } else {
                    Button(onClick = { viewModel.cambiarEstado(pedido, s) }, modifier = modificador) { Text("Marcar como ${s.etiqueta.lowercase()}") }
                }
            }
        }
    }
}
