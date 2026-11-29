package cl.duoc.mastermartini.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.Entrega
import cl.duoc.mastermartini.data.model.EstadoPedido
import cl.duoc.mastermartini.data.model.Pedido
import cl.duoc.mastermartini.data.model.formatoPesos

// Resumen de un pedido para las listas del cliente, el vendedor y el administrador.
@Composable
fun TarjetaPedido(pedido: Pedido, onClick: () -> Unit, mostrarCliente: Boolean = false) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Pedido N° ${pedido.id}", fontWeight = FontWeight.Bold)
                EtiquetaEstado(pedido.estado)
            }
            if (mostrarCliente) Text(pedido.clienteNombre.orEmpty(), style = MaterialTheme.typography.bodyMedium)
            Text(
                "${pedido.fechaCorta} · ${pedido.items.sumOf { it.cantidad }.let { if (it == 1) "1 unidad" else "$it unidades" }} · ${pedido.entrega.etiqueta}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(formatoPesos(pedido.total.toInt()), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun EtiquetaEstado(estado: EstadoPedido) {
    val color = when (estado) {
        EstadoPedido.CANCELADO -> MaterialTheme.colorScheme.errorContainer
        EstadoPedido.ENTREGADO -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    AssistChip(onClick = {}, label = { Text(estado.etiqueta) }, colors = AssistChipDefaults.assistChipColors(containerColor = color))
}

// Todo lo que el vendedor necesita para preparar y entregar el pedido.
@Composable
fun DetallePedido(pedido: Pedido, mostrarCliente: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(pedido.fechaCorta, color = MaterialTheme.colorScheme.onSurfaceVariant)
            EtiquetaEstado(pedido.estado)
        }
        if (mostrarCliente) {
            Subtitulo("Cliente")
            Text("${pedido.clienteNombre.orEmpty()} · ${pedido.tipoNegocio.orEmpty()}")
            Text("${pedido.clienteCorreo.orEmpty()} · ${pedido.clienteTelefono?.let { "+56 $it" }.orEmpty()}")
        }
        Subtitulo("Entrega")
        Text(pedido.entrega.etiqueta)
        if (pedido.entrega == Entrega.DESPACHO) Text("${pedido.direccion}, ${pedido.comuna}, región ${pedido.region}")
        Subtitulo("Documento")
        Text(if (pedido.razonSocial != null) "${pedido.documento.etiqueta} a ${pedido.razonSocial} (RUT ${pedido.rutEmpresa.orEmpty()})" else pedido.documento.etiqueta)
        Subtitulo("Productos")
        pedido.items.forEach { i ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${i.cantidad} x ${i.nombre} (${i.formato})", Modifier.weight(1f))
                Text(formatoPesos(i.subtotal.toInt()), modifier = Modifier.padding(start = 12.dp))
            }
        }
        HorizontalDivider()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Total referencial", fontWeight = FontWeight.Bold)
            Text(formatoPesos(pedido.total.toInt()), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Subtitulo(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
}
