package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.EstadoPedido
import cl.duoc.mastermartini.data.model.Pedido
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.DetallePedido
import cl.duoc.mastermartini.ui.components.TarjetaPedido
import cl.duoc.mastermartini.viewmodel.CompraViewModel

// Pedidos del cliente con su estado. Mientras está pendiente lo puede cancelar.
@Composable
fun MisPedidosScreen(viewModel: CompraViewModel, onVolver: () -> Unit) {
    val estado by viewModel.misPedidos.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var abierto by remember { mutableStateOf<Pedido?>(null) }
    LaunchedEffect(Unit) { viewModel.cargarMisPedidos() }
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.ocultarMensaje()
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior("Mis pedidos") {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                estado.cargando && estado.pedidos.isEmpty() -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                estado.pedidos.isEmpty() -> Text(
                    "Aún no tienes pedidos. Agrega productos al carro y confirma tu compra.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp),
                )
                else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(estado.pedidos, key = { it.id }) { p -> TarjetaPedido(p, onClick = { abierto = p }) }
                }
            }
        }
    }

    // El detalle se abre en un diálogo con la versión más reciente del pedido.
    abierto?.let { elegido ->
        val p = estado.pedidos.firstOrNull { it.id == elegido.id } ?: elegido
        AlertDialog(
            onDismissRequest = { abierto = null },
            title = { Text("Pedido N° ${p.id}") },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) { DetallePedido(p, mostrarCliente = false) } },
            confirmButton = { TextButton(onClick = { abierto = null }) { Text("Cerrar") } },
            dismissButton = if (p.estado == EstadoPedido.PENDIENTE) {
                {
                    TextButton(onClick = {
                        viewModel.cancelar(p)
                        abierto = null
                    }) { Text("Cancelar pedido", color = MaterialTheme.colorScheme.error) }
                }
            } else null,
        )
    }
}
