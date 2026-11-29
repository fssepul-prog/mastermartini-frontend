package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mastermartini.data.model.Entrega
import cl.duoc.mastermartini.data.model.EstadoPedido
import cl.duoc.mastermartini.data.model.Pedido
import cl.duoc.mastermartini.data.model.ReporteVentas
import cl.duoc.mastermartini.repository.PedidoRepository
import cl.duoc.mastermartini.repository.Resultado
import cl.duoc.mastermartini.repository.SesionRepository
import cl.duoc.mastermartini.repository.dataStore
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VentasUiState(
    val pedidos: List<Pedido> = emptyList(),
    val filtro: EstadoPedido? = null,
    val seleccionado: Pedido? = null,
    val cargando: Boolean = false,
    val mensaje: String? = null,
)

enum class Periodo(val etiqueta: String, val dias: Long) { SEMANA("Últimos 7 días", 7), MES("Últimos 30 días", 30), RANGO("Elegir fechas", 0) }

data class ReportesUiState(
    val periodo: Periodo = Periodo.MES,
    val desde: LocalDate? = null,
    val hasta: LocalDate? = null,
    val reporte: ReporteVentas? = null,
    val cargando: Boolean = false,
    val error: String? = null,
)

// Estados a los que puede pasar un pedido: las mismas reglas que aplica ms-pedidos.
fun siguientesEstados(p: Pedido): List<EstadoPedido> = when (p.estado) {
    EstadoPedido.PENDIENTE -> listOf(EstadoPedido.CONFIRMADO, EstadoPedido.CANCELADO)
    EstadoPedido.CONFIRMADO -> listOf(if (p.entrega == Entrega.DESPACHO) EstadoPedido.DESPACHADO else EstadoPedido.LISTO_RETIRO, EstadoPedido.CANCELADO)
    EstadoPedido.DESPACHADO, EstadoPedido.LISTO_RETIRO -> listOf(EstadoPedido.ENTREGADO)
    EstadoPedido.ENTREGADO, EstadoPedido.CANCELADO -> emptyList()
}

// Vendedor y administrador: gestionar pedidos. Solo el administrador ve los reportes (el servidor lo exige).
class VentasViewModel(private val repo: PedidoRepository, private val hoy: () -> LocalDate = LocalDate::now) : ViewModel() {

    private val _estado = MutableStateFlow(VentasUiState())
    val estado: StateFlow<VentasUiState> = _estado

    private val _reportes = MutableStateFlow(ReportesUiState())
    val reportes: StateFlow<ReportesUiState> = _reportes

    fun cargar() {
        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            when (val r = repo.listar(_estado.value.filtro)) {
                is Resultado.Exito -> _estado.update { it.copy(pedidos = r.valor, cargando = false) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, mensaje = r.mensaje) }
            }
        }
    }

    fun filtrar(estado: EstadoPedido?) {
        _estado.update { it.copy(filtro = estado) }
        cargar()
    }

    fun seleccionar(p: Pedido) = _estado.update { it.copy(seleccionado = p) }

    fun cambiarEstado(p: Pedido, nuevo: EstadoPedido) {
        viewModelScope.launch {
            when (val r = repo.cambiarEstado(p.id, nuevo)) {
                is Resultado.Exito -> _estado.update { e ->
                    // Si hay un filtro y el pedido ya no cumple, sale de la lista.
                    val lista = e.pedidos.map { if (it.id == p.id) r.valor else it }.filter { e.filtro == null || it.estado == e.filtro }
                    e.copy(pedidos = lista, seleccionado = r.valor, mensaje = "Pedido N° ${p.id}: ${nuevo.etiqueta.lowercase()}")
                }
                is Resultado.Error -> _estado.update { it.copy(mensaje = r.mensaje) }
            }
        }
    }

    fun ocultarMensaje() = _estado.update { it.copy(mensaje = null) }

    fun elegirPeriodo(periodo: Periodo) {
        if (periodo == Periodo.RANGO) {
            _reportes.update { it.copy(periodo = periodo) }
            return
        }
        val fin = hoy()
        _reportes.update { it.copy(periodo = periodo, desde = fin.minusDays(periodo.dias - 1), hasta = fin) }
        cargarReporte()
    }

    fun elegirRango(desde: LocalDate, hasta: LocalDate) {
        if (desde.isAfter(hasta)) {
            _reportes.update { it.copy(error = "La fecha de inicio debe ser anterior a la de término") }
            return
        }
        _reportes.update { it.copy(periodo = Periodo.RANGO, desde = desde, hasta = hasta) }
        cargarReporte()
    }

    fun cargarReporte() {
        val e = _reportes.value
        val fin = e.hasta ?: hoy()
        val inicio = e.desde ?: fin.minusDays(Periodo.MES.dias - 1)
        _reportes.update { it.copy(desde = inicio, hasta = fin, cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.reporte(inicio, fin)) {
                is Resultado.Exito -> _reportes.update { it.copy(reporte = r.valor, cargando = false) }
                is Resultado.Error -> _reportes.update { it.copy(cargando = false, error = r.mensaje) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { VentasViewModel(Dependencias.pedidos(SesionRepository(this[APPLICATION_KEY]!!.dataStore))) }
        }
    }
}
