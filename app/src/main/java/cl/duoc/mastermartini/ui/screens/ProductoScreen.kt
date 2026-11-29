package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.formatoPesos
import cl.duoc.mastermartini.data.model.lineasDeNegocio
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.ImagenRemota
import cl.duoc.mastermartini.ui.components.SelectorCantidad
import cl.duoc.mastermartini.viewmodel.CarroViewModel
import cl.duoc.mastermartini.viewmodel.CatalogoViewModel

// Ficha de un producto: se llega desde el catálogo o desde los insumos de una receta.
@Composable
fun ProductoScreen(catalogo: CatalogoViewModel, carro: CarroViewModel, onIniciarSesion: () -> Unit, onVolver: () -> Unit) {
    val producto = catalogo.estado.collectAsState().value.seleccionado
    val snackbar = remember { SnackbarHostState() }
    var cantidad by rememberSaveable(producto?.codigo) { mutableIntStateOf(1) }
    AvisoCarro(carro, snackbar, onIniciarSesion)

    Scaffold(
        topBar = {
            BarraSuperior(producto?.nombre.orEmpty()) {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        if (producto == null) return@Scaffold
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ImagenRemota(producto.imagenUrl(), producto.nombre, Modifier.fillMaxWidth().height(220.dp))
            Text("${producto.codigo} · ${producto.categoria}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(producto.nombre, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            if (producto.sellos.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    producto.sellos.forEach { AssistChip(onClick = {}, label = { Text(it) }) }
                }
            }
            Dato("Formato", producto.formato)
            Dato("Líneas de negocio", producto.lineas.joinToString { lineasDeNegocio[it] ?: it })
            Dato("Precio referencial", formatoPesos(producto.precio))
            producto.credito?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            HorizontalDivider()
            SelectorCantidad(cantidad, { cantidad = it.coerceIn(1, 200) }, Modifier.align(Alignment.CenterHorizontally))
            Text(
                "Subtotal ${formatoPesos(producto.precio * cantidad)}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Button(onClick = { carro.agregar(listOf(producto), cantidad) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                Text("  Añadir al carro")
            }
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(etiqueta, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(valor, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 12.dp))
    }
}
