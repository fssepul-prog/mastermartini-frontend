package cl.duoc.mastermartini.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.data.model.formatoPesos
import cl.duoc.mastermartini.viewmodel.CANTIDAD_MAXIMA

// Fila del catálogo y de los insumos de una receta: foto, nombre, formato y precio referencial.
@Composable
fun FilaProducto(producto: Producto, onClick: () -> Unit, detalle: String = producto.formato) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ImagenRemota(producto.imagenUrl(), null, Modifier.size(64.dp))
            Column(Modifier.weight(1f)) {
                Text(producto.nombre, fontWeight = FontWeight.Bold)
                Text(detalle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatoPesos(producto.precio), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

// Botones − y + para la cantidad: nunca baja de 1 ni pasa de 200.
@Composable
fun SelectorCantidad(cantidad: Int, onCambiar: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedIconButton(onClick = { onCambiar(cantidad - 1) }, enabled = cantidad > 1) {
            Text("−", style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { contentDescription = "Quitar uno" })
        }
        Text(
            "$cantidad",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = 36.dp).semantics { contentDescription = "Cantidad $cantidad" },
        )
        OutlinedIconButton(onClick = { onCambiar(cantidad + 1) }, enabled = cantidad < CANTIDAD_MAXIMA) {
            Icon(Icons.Default.Add, contentDescription = "Agregar uno")
        }
    }
}
