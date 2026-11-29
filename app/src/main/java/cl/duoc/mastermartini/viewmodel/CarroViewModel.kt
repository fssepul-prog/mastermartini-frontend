package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mastermartini.data.model.ItemCarro
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.repository.CarroRepository
import cl.duoc.mastermartini.repository.SesionRepository
import cl.duoc.mastermartini.repository.dataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

const val CANTIDAD_MAXIMA = 200

// Carro de compras: exige sesión, cada producto va de 1 a 200 unidades y queda guardado en el teléfono.
class CarroViewModel(private val carro: CarroRepository, private val sesiones: SesionRepository) : ViewModel() {

    val items: StateFlow<List<ItemCarro>> = carro.items.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val conSesion: StateFlow<Boolean> = sesiones.sesion.map { it != null }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso

    // Si el producto ya está en el carro se suma la cantidad, sin pasar de 200.
    fun agregar(productos: List<Producto>, cantidad: Int = 1) {
        if (productos.isEmpty()) return
        viewModelScope.launch {
            if (sesiones.actual() == null) {
                _aviso.value = "Inicia sesión para usar el carro"
                return@launch
            }
            val lista = carro.items.first().toMutableList()
            productos.forEach { p ->
                val i = lista.indexOfFirst { it.codigo == p.codigo }
                val total = ((lista.getOrNull(i)?.cantidad ?: 0) + cantidad).coerceIn(1, CANTIDAD_MAXIMA)
                val item = ItemCarro(p.codigo, p.nombre, p.formato, p.precio, p.imagenUrl(), total)
                if (i >= 0) lista[i] = item else lista += item
            }
            carro.guardar(lista)
            _aviso.value = if (productos.size == 1) "${productos[0].nombre} en el carro" else "${productos.size} productos añadidos al carro"
        }
    }

    fun cambiarCantidad(codigo: String, cantidad: Int) = editar { lista ->
        lista.map { if (it.codigo == codigo) it.copy(cantidad = cantidad.coerceIn(1, CANTIDAD_MAXIMA)) else it }
    }

    fun quitar(codigo: String) = editar { lista -> lista.filterNot { it.codigo == codigo } }

    fun vaciar() = editar { emptyList() }

    fun ocultarAviso() {
        _aviso.value = null
    }

    private fun editar(cambio: (List<ItemCarro>) -> List<ItemCarro>) {
        viewModelScope.launch { carro.guardar(cambio(carro.items.first())) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val dataStore = this[APPLICATION_KEY]!!.dataStore
                CarroViewModel(CarroRepository(dataStore), SesionRepository(dataStore))
            }
        }
    }
}

fun totalCarro(items: List<ItemCarro>) = items.sumOf { it.subtotal }
