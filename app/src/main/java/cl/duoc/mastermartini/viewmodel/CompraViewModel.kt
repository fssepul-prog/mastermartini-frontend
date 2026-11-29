package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mastermartini.data.model.DespachoSolicitud
import cl.duoc.mastermartini.data.model.Documento
import cl.duoc.mastermartini.data.model.Entrega
import cl.duoc.mastermartini.data.model.ItemCarro
import cl.duoc.mastermartini.data.model.ItemSolicitud
import cl.duoc.mastermartini.data.model.Pedido
import cl.duoc.mastermartini.data.model.PedidoSolicitud
import cl.duoc.mastermartini.data.model.regionesDeChile
import cl.duoc.mastermartini.repository.CarroRepository
import cl.duoc.mastermartini.repository.CuentaRepository
import cl.duoc.mastermartini.repository.PedidoRepository
import cl.duoc.mastermartini.repository.Resultado
import cl.duoc.mastermartini.repository.SesionRepository
import cl.duoc.mastermartini.repository.dataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CompraUiState(
    val entrega: Entrega = Entrega.DESPACHO,
    val direccion: String = "",
    val comuna: String = "",
    val region: String = "",
    val documento: Documento = Documento.BOLETA,
    val razonSocial: String = "",
    val errores: Map<String, String> = emptyMap(),
    val enviando: Boolean = false,
)

data class MisPedidosUiState(
    val pedidos: List<Pedido> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null,
)

// Cliente: confirmar la compra del carro (dirección, despacho o retiro, boleta o factura) y seguir sus pedidos.
class CompraViewModel(
    private val pedidos: PedidoRepository,
    private val cuentas: CuentaRepository,
    private val sesiones: SesionRepository,
    private val carro: CarroRepository,
) : ViewModel() {

    private val _formulario = MutableStateFlow(CompraUiState())
    val formulario: StateFlow<CompraUiState> = _formulario

    private val _misPedidos = MutableStateFlow(MisPedidosUiState())
    val misPedidos: StateFlow<MisPedidosUiState> = _misPedidos

    // Al abrir la compra se completa la dirección guardada en la cuenta, si la hay.
    fun iniciar() {
        viewModelScope.launch {
            val c = sesiones.actual()?.cuenta ?: return@launch
            _formulario.update { f ->
                if (f.direccion.isNotBlank()) f
                else f.copy(direccion = c.direccion.orEmpty(), comuna = c.comuna.orEmpty(), region = c.region.orEmpty())
            }
        }
    }

    fun onEntrega(v: Entrega) = cambiar { it.copy(entrega = v) }
    fun onDireccion(v: String) = cambiar { it.copy(direccion = v) }
    fun onComuna(v: String) = cambiar { it.copy(comuna = v) }
    fun onRegion(v: String) = cambiar { it.copy(region = v) }
    fun onDocumento(v: Documento) = cambiar { it.copy(documento = v) }
    fun onRazonSocial(v: String) = cambiar { it.copy(razonSocial = v) }

    private fun cambiar(cambio: (CompraUiState) -> CompraUiState) = _formulario.update {
        val nuevo = cambio(it)
        if (it.errores.isNotEmpty()) nuevo.copy(errores = validarCompra(nuevo)) else nuevo
    }

    fun confirmar(items: List<ItemCarro>, onListo: (Pedido) -> Unit) {
        val f = _formulario.value
        val errores = validarCompra(f) + if (items.isEmpty()) mapOf("general" to "Tu carro está vacío") else emptyMap()
        _formulario.update { it.copy(errores = errores) }
        if (errores.isNotEmpty() || f.enviando) return
        _formulario.update { it.copy(enviando = true) }
        val despacho = f.entrega == Entrega.DESPACHO
        viewModelScope.launch {
            // La dirección queda en la cuenta para la próxima compra (solo si cambió).
            val cuenta = sesiones.actual()?.cuenta
            if (despacho && (cuenta?.direccion != f.direccion.trim() || cuenta.comuna != f.comuna.trim() || cuenta.region != f.region)) {
                when (val r = cuentas.guardarDespacho(DespachoSolicitud(f.direccion.trim(), f.comuna.trim(), f.region))) {
                    is Resultado.Exito -> sesiones.actualizarCuenta(r.valor)
                    is Resultado.Error -> return@launch fallo(r)
                }
            }
            val solicitud = PedidoSolicitud(
                items.map { ItemSolicitud(it.codigo, it.cantidad) }, f.entrega,
                f.direccion.trim().takeIf { despacho }, f.comuna.trim().takeIf { despacho }, f.region.takeIf { despacho },
                f.documento, f.razonSocial.trim().takeIf { f.documento == Documento.FACTURA },
            )
            when (val r = pedidos.crear(solicitud)) {
                is Resultado.Exito -> {
                    carro.guardar(emptyList())
                    _formulario.update { it.copy(enviando = false, errores = emptyMap(), razonSocial = "") }
                    _misPedidos.update { it.copy(pedidos = listOf(r.valor) + it.pedidos) }
                    onListo(r.valor)
                }
                is Resultado.Error -> fallo(r)
            }
        }
    }

    private fun fallo(e: Resultado.Error) =
        _formulario.update { it.copy(enviando = false, errores = e.campos.ifEmpty { mapOf("general" to e.mensaje) }) }

    fun cargarMisPedidos() {
        _misPedidos.update { it.copy(cargando = true) }
        viewModelScope.launch {
            when (val r = pedidos.mios()) {
                is Resultado.Exito -> _misPedidos.update { it.copy(pedidos = r.valor, cargando = false) }
                is Resultado.Error -> _misPedidos.update { it.copy(cargando = false, mensaje = r.mensaje) }
            }
        }
    }

    fun cancelar(pedido: Pedido) {
        viewModelScope.launch {
            when (val r = pedidos.cancelar(pedido.id)) {
                is Resultado.Exito -> _misPedidos.update { e ->
                    e.copy(pedidos = e.pedidos.map { if (it.id == pedido.id) r.valor else it }, mensaje = "Pedido N° ${pedido.id} cancelado")
                }
                is Resultado.Error -> _misPedidos.update { it.copy(mensaje = r.mensaje) }
            }
        }
    }

    fun ocultarMensaje() = _misPedidos.update { it.copy(mensaje = null) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val dataStore = this[APPLICATION_KEY]!!.dataStore
                val sesiones = SesionRepository(dataStore)
                CompraViewModel(Dependencias.pedidos(sesiones), Dependencias.cuentas(sesiones), sesiones, CarroRepository(dataStore))
            }
        }
    }
}

// Mismas reglas que valida ms-pedidos: la dirección solo para despacho y la razón social solo para factura.
fun validarCompra(f: CompraUiState): Map<String, String> = buildMap {
    if (f.entrega == Entrega.DESPACHO) {
        if (f.direccion.trim().length < 5) put("direccion", "Ingresa la calle y el número, ej: Av. Matta 123")
        if (f.comuna.isBlank()) put("comuna", "Ingresa la comuna")
        if (f.region !in regionesDeChile) put("region", "Elige la región")
    }
    if (f.documento == Documento.FACTURA && f.razonSocial.trim().length < 3) put("razonSocial", "Ingresa la razón social de tu empresa")
}
