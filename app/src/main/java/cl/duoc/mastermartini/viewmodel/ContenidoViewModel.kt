package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mastermartini.model.CategoriaPreparacion
import cl.duoc.mastermartini.model.Contenido
import cl.duoc.mastermartini.model.ContenidoUiState
import cl.duoc.mastermartini.model.TipoContenido
import cl.duoc.mastermartini.repository.ContenidoRepository
import cl.duoc.mastermartini.repository.Resultado
import cl.duoc.mastermartini.repository.SesionRepository
import cl.duoc.mastermartini.repository.dataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Compartido por Inicio, Contenidos y el administrador: la UI solo observa el estado y llama funciones.
class ContenidoViewModel(private val repo: ContenidoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(ContenidoUiState())
    val estado: StateFlow<ContenidoUiState> = _estado

    init {
        cargar()
    }

    fun cargar() {
        if (_estado.value.cargando) return
        _estado.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.contenidos()) {
                is Resultado.Exito -> _estado.update { it.copy(todos = r.valor, cargando = false) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, error = r.mensaje) }
            }
        }
    }

    fun filtrar(tipo: TipoContenido?) = _estado.update { it.copy(filtro = tipo) }

    fun filtrarCategoria(categoria: CategoriaPreparacion?) = _estado.update { it.copy(categoria = categoria) }

    // Abrir un contenido suma una visita: así se arma la sección "Populares" de Inicio.
    fun seleccionar(contenido: Contenido?) {
        _estado.update { it.copy(seleccionado = contenido) }
        if (contenido == null) return
        viewModelScope.launch {
            (repo.registrarVisita(contenido.id) as? Resultado.Exito)?.let { r -> reemplazar(contenido.id) { it.copy(visitas = r.valor) } }
        }
    }

    // Administrador: el curso destacado va en la portada y los destacados encabezan "Populares".
    fun destacar(contenido: Contenido, destacado: Boolean) {
        viewModelScope.launch {
            when (val r = repo.destacar(contenido.id, destacado)) {
                is Resultado.Exito -> {
                    reemplazar(contenido.id) { it.copy(destacado = r.valor) }
                    val texto = if (r.valor) "ahora es destacado" else "ya no es destacado"
                    _estado.update { it.copy(mensaje = "${contenido.titulo} $texto") }
                }
                is Resultado.Error -> _estado.update { it.copy(mensaje = r.mensaje) }
            }
        }
    }

    fun ocultarMensaje() = _estado.update { it.copy(mensaje = null) }

    private fun reemplazar(id: Long, cambio: (Contenido) -> Contenido) = _estado.update { e ->
        e.copy(
            todos = e.todos.map { if (it.id == id) cambio(it) else it },
            seleccionado = e.seleccionado?.let { if (it.id == id) cambio(it) else it },
        )
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ContenidoViewModel(Dependencias.contenidos(SesionRepository(this[APPLICATION_KEY]!!.dataStore))) }
        }
    }
}
