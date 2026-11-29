package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.navigation.Rutas
import cl.duoc.mastermartini.ui.components.BarraInferior
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.ImagenContenido
import cl.duoc.mastermartini.ui.components.pestanasAdmin
import cl.duoc.mastermartini.viewmodel.ContenidoViewModel

// Capa administrador: elige qué contenidos se destacan en Inicio y ve cuántas visitas tiene cada uno.
@Composable
fun AdminContenidosScreen(viewModel: ContenidoViewModel, onIr: (Rutas) -> Unit) {
    val estado by viewModel.estado.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { viewModel.cargar() } // trae las visitas al día
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.ocultarMensaje()
        }
    }

    Scaffold(
        topBar = { BarraSuperior("Contenidos · Administrador") },
        bottomBar = { BarraInferior(Rutas.AdminContenidos, onIr, pestanasAdmin) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text(
                    "Los contenidos destacados aparecen primero en \"Populares\" y el curso destacado va en la portada de Inicio.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            estado.error?.let { item { MensajeError(it) } }
            items(estado.todos, key = { it.id }) { c ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        ImagenContenido(c.tipo, c.imagen, Modifier.size(56.dp))
                        Column(Modifier.weight(1f)) {
                            Text("${c.tipo.name.uppercase()} · ${c.categoria.etiqueta}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(c.titulo, fontWeight = FontWeight.Bold)
                            Text("${c.visitas} visitas", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = c.destacado,
                            onCheckedChange = { viewModel.destacar(c, it) },
                            modifier = Modifier.semantics { contentDescription = "Destacar ${c.titulo}" },
                        )
                    }
                }
            }
        }
    }
}
