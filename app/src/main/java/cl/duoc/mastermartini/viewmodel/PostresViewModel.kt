package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mastermartini.data.model.Postre
import cl.duoc.mastermartini.data.model.PostreResumen
import cl.duoc.mastermartini.repository.PostresRepository
import cl.duoc.mastermartini.repository.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostresUiState(
    val postres: List<PostreResumen> = emptyList(),
    val busqueda: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val detalle: Postre? = null,
    val cargandoDetalle: Boolean = false,
    val errorDetalle: String? = null,
) {
    val filtrados get() = postres.filter { it.strMeal.contains(busqueda.trim(), ignoreCase = true) }
}

// "Inspiración internacional": lista, búsqueda y detalle de postres de TheMealDB.
class PostresViewModel(private val repo: PostresRepository) : ViewModel() {

    private val _estado = MutableStateFlow(PostresUiState())
    val estado: StateFlow<PostresUiState> = _estado

    // Se llama al abrir Inicio o la lista: solo pide los postres si aún no están.
    fun cargar() {
        val e = _estado.value
        if (e.cargando || e.postres.isNotEmpty()) return
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.postres()) {
                is Resultado.Exito -> _estado.update { it.copy(postres = r.valor, cargando = false) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = r.mensaje) }
            }
        }
    }

    fun onBusqueda(texto: String) = _estado.update { it.copy(busqueda = texto) }

    fun abrir(id: String) {
        _estado.update { it.copy(detalle = null, cargandoDetalle = true, errorDetalle = null) }
        viewModelScope.launch {
            when (val r = repo.detalle(id)) {
                is Resultado.Exito -> _estado.update { it.copy(detalle = r.valor, cargandoDetalle = false) }
                is Resultado.Error -> _estado.update { it.copy(cargandoDetalle = false, errorDetalle = r.mensaje) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory { initializer { PostresViewModel(Dependencias.postres()) } }
    }
}
