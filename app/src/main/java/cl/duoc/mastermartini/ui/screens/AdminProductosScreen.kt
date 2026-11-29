package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.data.model.formatoPesos
import cl.duoc.mastermartini.navigation.Rutas
import cl.duoc.mastermartini.ui.components.BarraInferior
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.ImagenRemota
import cl.duoc.mastermartini.ui.components.pestanasAdmin
import cl.duoc.mastermartini.viewmodel.AdminProductosViewModel

// Capa administrador: productos del catálogo con opciones para crear, editar y eliminar.
@Composable
fun AdminProductosScreen(viewModel: AdminProductosViewModel, onIr: (Rutas) -> Unit, onFormulario: () -> Unit) {
    val estado by viewModel.estado.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<Producto?>(null) }

    LaunchedEffect(Unit) { if (estado.productos.isEmpty()) viewModel.cargar() }
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.ocultarMensaje()
        }
    }

    Scaffold(
        topBar = { BarraSuperior("Productos · Administrador") },
        bottomBar = { BarraInferior(Rutas.AdminProductos, onIr, pestanasAdmin) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    viewModel.nuevo()
                    onFormulario()
                },
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Nuevo producto") },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = estado.texto,
                onValueChange = viewModel::onTexto,
                label = { Text("Buscar por nombre o código") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Box(Modifier.fillMaxSize()) {
                if (estado.cargando && estado.productos.isEmpty()) CircularProgressIndicator(Modifier.align(Alignment.Center))
                LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(estado.filtrados, key = { it.codigo }) { p ->
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                ImagenRemota(p.imagenUrl(), null, Modifier.size(56.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("${p.codigo} · ${p.nombre}", fontWeight = FontWeight.Bold)
                                    Text("${p.formato} · ${formatoPesos(p.precio)}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = {
                                    viewModel.editar(p)
                                    onFormulario()
                                }) { Icon(Icons.Default.Edit, contentDescription = "Editar ${p.nombre}") }
                                IconButton(onClick = { porEliminar = p }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar ${p.nombre}", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    porEliminar?.let { p ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("¿Eliminar ${p.nombre}?") },
            text = { Text("El producto ${p.codigo} saldrá del catálogo. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(p)
                    porEliminar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } },
        )
    }
}
