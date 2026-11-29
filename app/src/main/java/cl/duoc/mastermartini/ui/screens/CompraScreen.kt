package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.Documento
import cl.duoc.mastermartini.data.model.Entrega
import cl.duoc.mastermartini.data.model.Pedido
import cl.duoc.mastermartini.data.model.formatoPesos
import cl.duoc.mastermartini.data.model.regionesDeChile
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.viewmodel.CarroViewModel
import cl.duoc.mastermartini.viewmodel.CompraViewModel
import cl.duoc.mastermartini.viewmodel.totalCarro

// Confirmar la compra: los datos de despacho y del documento se piden aquí y no en el registro.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompraScreen(viewModel: CompraViewModel, carro: CarroViewModel, onListo: (Pedido) -> Unit, onVolver: () -> Unit) {
    val f by viewModel.formulario.collectAsState()
    val items by carro.items.collectAsState()
    LaunchedEffect(Unit) { viewModel.iniciar() }

    Scaffold(
        topBar = {
            BarraSuperior("Confirmar compra") {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
            }
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("¿Cómo recibes tu pedido?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Entrega.entries.forEach { e -> FilterChip(selected = f.entrega == e, onClick = { viewModel.onEntrega(e) }, label = { Text(e.etiqueta) }) }
            }
            if (f.entrega == Entrega.DESPACHO) {
                CampoCompra("Calle y número", f.direccion, viewModel::onDireccion, f.errores["direccion"])
                CampoCompra("Comuna", f.comuna, viewModel::onComuna, f.errores["comuna"])
                var abierto by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }) {
                    OutlinedTextField(
                        value = f.region,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Región") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(abierto) },
                        isError = f.errores["region"] != null,
                        supportingText = f.errores["region"]?.let { { Text(it) } },
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    )
                    ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                        regionesDeChile.forEach { r ->
                            DropdownMenuItem(text = { Text(r) }, onClick = {
                                viewModel.onRegion(r)
                                abierto = false
                            })
                        }
                    }
                }
                Text("Guardaremos esta dirección para tus próximas compras.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Text("Te avisaremos cuando tu pedido esté listo para retirar.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Text("Documento", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Documento.entries.forEach { d -> FilterChip(selected = f.documento == d, onClick = { viewModel.onDocumento(d) }, label = { Text(d.etiqueta) }) }
            }
            if (f.documento == Documento.FACTURA) {
                CampoCompra("Razón social", f.razonSocial, viewModel::onRazonSocial, f.errores["razonSocial"])
                Text("La factura usa el RUT de empresa de tu cuenta.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            HorizontalDivider()
            Text("Resumen", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            items.forEach { i ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${i.cantidad} x ${i.nombre}", Modifier.weight(1f))
                    Text(formatoPesos(i.subtotal), modifier = Modifier.padding(start = 12.dp))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total referencial", fontWeight = FontWeight.Bold)
                Text(formatoPesos(totalCarro(items)), fontWeight = FontWeight.Bold)
            }
            Text("El pago se coordina con el vendedor al confirmar tu pedido.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            f.errores["general"]?.let { MensajeError(it) }
            Button(
                onClick = { viewModel.confirmar(items, onListo) },
                enabled = !f.enviando,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) { Text(if (f.enviando) "Enviando…" else "Enviar pedido") }
        }
    }
}

@Composable
private fun CampoCompra(etiqueta: String, valor: String, onCambio: (String) -> Unit, error: String?) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        trailingIcon = error?.let { { Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}
