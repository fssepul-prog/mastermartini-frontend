package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.repository.CatalogoRepository
import cl.duoc.mastermartini.repository.Resultado
import java.text.Normalizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogoUiState(
    val productos: List<Producto> = emptyList(),
    val texto: String = "",
    val categoria: String? = null,
    val linea: String? = null,
    val seleccionado: Producto? = null,
    val cargando: Boolean = false,
    val error: String? = null,
) {
    val categorias get() = productos.map { it.categoria }.distinct()

    val filtrados get() = productos.filter { p ->
        (categoria == null || p.categoria == categoria) && (linea == null || linea in p.lineas) &&
            sinTildes("${p.nombre} ${p.codigo}").contains(sinTildes(texto.trim()))
    }

    // Insumos de una receta en su mismo orden; los códigos que ya no están en el catálogo se omiten.
    fun insumos(codigos: List<String>): List<Producto> = codigos.mapNotNull { c -> productos.firstOrNull { it.codigo == c } }
}

// "OraSì" y "orasi" deben coincidir, igual que en la búsqueda de ms-catalogo.
fun sinTildes(texto: String) = Normalizer.normalize(texto, Normalizer.Form.NFD).replace(Regex("\\p{M}"), "").lowercase()

// Catálogo para clientes e invitados: búsqueda, filtros y ficha del producto.
class CatalogoViewModel(private val repo: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(CatalogoUiState())
    val estado: StateFlow<CatalogoUiState> = _estado

    // Se llama al abrir el catálogo o una receta: solo pide los productos si aún no están.
    fun cargar() {
        val e = _estado.value
        if (e.cargando || e.productos.isNotEmpty()) return
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.productos()) {
                is Resultado.Exito -> _estado.update { it.copy(productos = r.valor, cargando = false) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = r.mensaje) }
            }
        }
    }

    fun onTexto(texto: String) = _estado.update { it.copy(texto = texto) }
    fun filtrarCategoria(categoria: String?) = _estado.update { it.copy(categoria = categoria) }
    fun filtrarLinea(linea: String?) = _estado.update { it.copy(linea = linea) }
    fun seleccionar(producto: Producto) = _estado.update { it.copy(seleccionado = producto) }

    companion object {
        val Factory = viewModelFactory { initializer { CatalogoViewModel(Dependencias.catalogo()) } }
    }
}
