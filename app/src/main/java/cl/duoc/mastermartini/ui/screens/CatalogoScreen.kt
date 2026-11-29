package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.data.model.lineasDeNegocio
import cl.duoc.mastermartini.navigation.Rutas
import cl.duoc.mastermartini.ui.components.BarraInferior
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.FilaProducto
import cl.duoc.mastermartini.viewmodel.CatalogoViewModel

// Catálogo de productos Master Martini: búsqueda por nombre o código y filtros por categoría y línea de negocio.
@Composable
fun CatalogoScreen(viewModel: CatalogoViewModel, onIr: (Rutas) -> Unit, onAbrir: (Producto) -> Unit) {
    val estado by viewModel.estado.collectAsState()
    LaunchedEffect(Unit) { viewModel.cargar() }

    Scaffold(
        topBar = { BarraSuperior("Catálogo") },
        bottomBar = { BarraInferior(Rutas.Catalogo, onIr) },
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
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = estado.linea == null, onClick = { viewModel.filtrarLinea(null) }, label = { Text("Todas las líneas") }) }
                items(lineasDeNegocio.entries.toList()) { (codigo, nombre) ->
                    FilterChip(selected = estado.linea == codigo, onClick = { viewModel.filtrarLinea(codigo) }, label = { Text(nombre) })
                }
            }
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = estado.categoria == null, onClick = { viewModel.filtrarCategoria(null) }, label = { Text("Todas") }) }
                items(estado.categorias) { c ->
                    FilterChip(selected = estado.categoria == c, onClick = { viewModel.filtrarCategoria(c) }, label = { Text(c) })
                }
            }
            when {
                estado.cargando -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).padding(24.dp))
                estado.error != null -> Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(estado.error!!, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = viewModel::cargar) { Text("Reintentar") }
                }
                estado.filtrados.isEmpty() -> Text(
                    "No hay productos con esos filtros.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
                else -> {
                    Text(
                        "${estado.filtrados.size} productos · precios referenciales",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp),
                    )
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(estado.filtrados, key = { it.codigo }) { p -> FilaProducto(p, onClick = { onAbrir(p) }) }
                    }
                }
            }
        }
    }
}
