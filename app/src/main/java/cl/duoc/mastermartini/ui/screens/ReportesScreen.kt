package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.formatoPesos
import cl.duoc.mastermartini.data.model.lineasDeNegocio
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.viewmodel.Periodo
import cl.duoc.mastermartini.viewmodel.VentasViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val fechaCorta = DateTimeFormatter.ofPattern("dd-MM-yyyy")

// Reportes de ventas del administrador. Las barras se dibujan con Compose, sin librerías de gráficos.
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportesScreen(viewModel: VentasViewModel, onVolver: () -> Unit) {
    val e by viewModel.reportes.collectAsState()
    var eligiendoFechas by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { if (e.reporte == null) viewModel.cargarReporte() }

    Scaffold(
        topBar = {
            BarraSuperior("Reportes de ventas") {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
            }
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Periodo.entries.forEach { p ->
                    FilterChip(
                        selected = e.periodo == p,
                        onClick = { if (p == Periodo.RANGO) eligiendoFechas = true else viewModel.elegirPeriodo(p) },
                        label = { Text(p.etiqueta) },
                    )
                }
            }
            if (e.desde != null && e.hasta != null) {
                Text("Del ${e.desde!!.format(fechaCorta)} al ${e.hasta!!.format(fechaCorta)}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            e.error?.let { error ->
                MensajeError(error)
                Button(onClick = viewModel::cargarReporte) { Text("Reintentar") }
            }
            if (e.cargando) CircularProgressIndicator()
            val r = e.reporte ?: return@Column

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Metrica("Total vendido", formatoPesos(r.totalVendido.toInt()), Modifier.weight(1f))
                Metrica("Pedidos", r.cantidadPedidos.toString(), Modifier.weight(1f))
            }
            Metrica("Ticket promedio", formatoPesos(r.ticketPromedio.toInt()), Modifier.fillMaxWidth())
            Text("Los pedidos cancelados no se suman a lo vendido.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Seccion("Pedidos por estado") {
                val maximo = r.porEstado.values.maxOrNull() ?: 0
                r.porEstado.forEach { (estado, cantidad) -> Barra(estado.etiqueta, cantidad.toString(), cantidad, maximo) }
            }
            Seccion("Productos más vendidos") {
                if (r.topProductos.isEmpty()) Vacio()
                val maximo = r.topProductos.maxOfOrNull { it.unidades } ?: 0
                r.topProductos.forEachIndexed { i, p -> Barra("${i + 1}. ${p.nombre}", "${p.unidades} u · ${formatoPesos(p.monto.toInt())}", p.unidades, maximo) }
            }
            Seccion("Ventas por línea de negocio") {
                if (r.porLinea.isEmpty()) Vacio()
                val maximo = r.porLinea.values.maxOrNull() ?: 0
                r.porLinea.forEach { (linea, monto) -> Barra(lineasDeNegocio[linea] ?: linea, formatoPesos(monto.toInt()), monto, maximo) }
            }
            Seccion("Ventas por tipo de negocio del cliente") {
                if (r.porTipoNegocio.isEmpty()) Vacio()
                val maximo = r.porTipoNegocio.values.maxOrNull() ?: 0
                r.porTipoNegocio.forEach { (tipo, monto) -> Barra(tipo, formatoPesos(monto.toInt()), monto, maximo) }
            }
        }
    }

    if (eligiendoFechas) {
        val rango = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { eligiendoFechas = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val desde = rango.selectedStartDateMillis?.let(::aFecha)
                        val hasta = rango.selectedEndDateMillis?.let(::aFecha) ?: desde
                        if (desde != null && hasta != null) viewModel.elegirRango(desde, hasta)
                        eligiendoFechas = false
                    },
                    enabled = rango.selectedStartDateMillis != null,
                ) { Text("Ver reporte") }
            },
            dismissButton = { TextButton(onClick = { eligiendoFechas = false }) { Text("Cancelar") } },
        ) {
            DateRangePicker(state = rango, modifier = Modifier.height(480.dp))
        }
    }
}

// El selector entrega la fecha en milisegundos UTC.
private fun aFecha(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atOffset(ZoneOffset.UTC).toLocalDate()

@Composable
private fun Metrica(titulo: String, valor: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary)) {
        Column(Modifier.padding(14.dp)) {
            Text(titulo, style = MaterialTheme.typography.labelLarge)
            Text(valor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            contenido()
        }
    }
}

// Barra horizontal proporcional al mayor valor de la sección; el número se lee junto a ella.
@Composable
private fun Barra(etiqueta: String, valor: String, cantidad: Long, maximo: Long) {
    Column(Modifier.semantics(mergeDescendants = true) { contentDescription = "$etiqueta: $valor" }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(etiqueta, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Text(valor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 8.dp))
        }
        Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
            if (cantidad > 0 && maximo > 0) {
                Box(Modifier.fillMaxWidth(cantidad.toFloat() / maximo).height(10.dp).clip(RoundedCornerShape(5.dp)).background(MaterialTheme.colorScheme.primary))
            }
        }
    }
}

@Composable
private fun Vacio() {
    Text("Sin ventas en este período.", color = MaterialTheme.colorScheme.onSurfaceVariant)
}
