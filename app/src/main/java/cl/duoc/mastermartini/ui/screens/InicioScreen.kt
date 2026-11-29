package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import cl.duoc.mastermartini.ui.components.BarraSuperior
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.navigation.Rutas
import cl.duoc.mastermartini.model.Contenido
import cl.duoc.mastermartini.ui.components.BarraInferior
import cl.duoc.mastermartini.ui.components.ImagenContenido
import cl.duoc.mastermartini.ui.components.pestanaPreferencias
import cl.duoc.mastermartini.ui.components.pestanas
import cl.duoc.mastermartini.viewmodel.ContenidoViewModel
import cl.duoc.mastermartini.viewmodel.PostresUiState
import cl.duoc.mastermartini.ui.components.ImagenRemota
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import cl.duoc.mastermartini.data.model.lineasDeNegocio

// Guía 10: TopAppBar + NavigationDrawer. Los datos vienen del ContenidoViewModel.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    viewModel: ContenidoViewModel,
    postres: PostresUiState,
    nombre: String,
    onIr: (Rutas) -> Unit,
    onAbrir: (Contenido) -> Unit,
    onVerPostres: () -> Unit,
    onAbrirPostre: (String) -> Unit,
    onLinea: (String) -> Unit,
) {
    val estado by viewModel.estado.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Master Martini", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(24.dp))
                (pestanas + pestanaPreferencias).forEach { p ->
                    NavigationDrawerItem(
                        label = { Text(p.titulo) },
                        icon = { Icon(p.icono, contentDescription = null) },
                        selected = p.ruta == Rutas.Inicio,
                        onClick = {
                            scope.launch { drawerState.close() }
                            onIr(p.ruta)
                        },
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }
        },
    ) {
        Scaffold(
            topBar = {
                BarraSuperior("Master Martini") {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                    }
                }
            },
            bottomBar = { BarraInferior(Rutas.Inicio, onIr) },
        ) { padding ->
            LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item {
                    Text("Hola, ${nombre.trim().substringBefore(" ").ifBlank { "bienvenido" }}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("¿Qué quieres aprender hoy?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                estado.error?.let { error ->
                    item {
                        Text(error, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Button(onClick = viewModel::cargar) { Text("Reintentar") }
                    }
                }
                estado.destacado?.let { curso -> item { CursoDestacado(curso, onVer = onAbrir) } }
                if (estado.populares.isNotEmpty()) {
                    item { Carrusel("Populares", estado.populares, onAbrir) }
                }
                item {
                    Titulo("Líneas de negocio")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        lineasDeNegocio.entries.chunked(2).forEach { fila ->
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                fila.forEach { (codigo, linea) ->
                                    // Abre el catálogo con los productos de esa línea.
                                    OutlinedCard(
                                        onClick = { onLinea(codigo) },
                                        modifier = Modifier.weight(1f).heightIn(min = 72.dp),
                                    ) {
                                        Text(linea, fontWeight = FontWeight.Bold, modifier = Modifier.padding(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                if (estado.recetasRecientes.isNotEmpty()) {
                    item { Carrusel("Recetas recientes", estado.recetasRecientes, onAbrir) }
                }
                item { InspiracionInternacional(postres, onVerPostres, onAbrirPostre) }
            }
        }
    }
}

// API externa TheMealDB: algunos postres del mundo y acceso a la lista completa.
@Composable
private fun InspiracionInternacional(estado: PostresUiState, onVerTodo: () -> Unit, onAbrir: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Inspiración internacional", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Postres del mundo · TheMealDB", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = onVerTodo) { Text("Ver todo") }
    }
    Spacer(Modifier.size(10.dp))
    when {
        estado.error != null -> Text("No pudimos cargar los postres. Revisa tu conexión.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        estado.postres.isEmpty() -> Text("Cargando postres…", color = MaterialTheme.colorScheme.onSurfaceVariant)
        else -> LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(estado.postres.take(8), key = { it.idMeal }) { postre ->
                OutlinedCard(onClick = { onAbrir(postre.idMeal) }, modifier = Modifier.width(160.dp)) {
                    ImagenRemota(postre.miniatura, null, Modifier.fillMaxWidth().height(100.dp))
                    Column(Modifier.padding(12.dp)) {
                        Text(postre.strMeal, fontWeight = FontWeight.Bold, maxLines = 2)
                        postre.pais?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Carrusel(titulo: String, contenidos: List<Contenido>, onAbrir: (Contenido) -> Unit) {
    Titulo(titulo)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(contenidos, key = { it.id }) { c ->
            OutlinedCard(onClick = { onAbrir(c) }, modifier = Modifier.width(180.dp)) {
                ImagenContenido(c.tipo, c.imagen, Modifier.fillMaxWidth().height(90.dp))
                Column(Modifier.padding(12.dp)) {
                    Text(c.titulo, fontWeight = FontWeight.Bold, maxLines = 2)
                    Text(c.detalle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun CursoDestacado(curso: Contenido, onVer: (Contenido) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ImagenContenido(curso.tipo,curso.imagen,Modifier.fillMaxWidth().height(140.dp))
            Text("CURSO DESTACADO", style = MaterialTheme.typography.labelLarge)
            Text(curso.titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(curso.detalle)
            Spacer(Modifier.size(4.dp))
            Button(
                onClick = { onVer(curso) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
            ) { Text("Ver curso") }
        }
    }
}

@Composable
private fun Titulo(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 10.dp))
}
