package cl.duoc.mastermartini.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mastermartini.data.model.RegistroSolicitud
import cl.duoc.mastermartini.model.UsuarioErrores
import cl.duoc.mastermartini.model.UsuarioUiState
import cl.duoc.mastermartini.repository.CuentaRepository
import cl.duoc.mastermartini.repository.FotoRepository
import cl.duoc.mastermartini.repository.Resultado
import cl.duoc.mastermartini.repository.SesionRepository
import cl.duoc.mastermartini.repository.dataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Guías 11 y 13: formulario de registro (validado aquí y en ms-usuarios) y foto de perfil.
// Recibe sus repositorios desde fuera para poder probarlo con repositorios simulados (Guía 15).
class UsuarioViewModel(
    private val cuentas: CuentaRepository,
    private val sesiones: SesionRepository,
    private val fotos: FotoRepository,
) : ViewModel() {

    private val _estado = MutableStateFlow(UsuarioUiState())
    val estado: StateFlow<UsuarioUiState> = _estado

    // Guía 13: Uri de la imagen elegida o capturada (null = sin foto).
    // shortcut: la foto vive solo mientras la app está abierta, guardarla en DataStore si se pide que persista.
    private val _fotoUri = MutableStateFlow<Uri?>(null)
    val fotoUri: StateFlow<Uri?> = _fotoUri

    fun onNombre(v: String) = editar { it.copy(nombre = v) }
    fun onCorreo(v: String) = editar { it.copy(correo = v) }
    fun onTelefono(v: String) = editar { it.copy(telefono = v) }
    fun onRut(v: String) = editar { it.copy(rutEmpresa = v) }
    fun onTipoNegocio(v: String) = editar { it.copy(tipoNegocio = v) }
    fun onClave(v: String) = editar { it.copy(clave = v) }
    fun onTerminos(v: Boolean) = editar { it.copy(aceptaTerminos = v) }

    // Tras el primer intento de envío, los errores se recalculan en tiempo real mientras se corrige.
    private fun editar(cambio: (UsuarioUiState) -> UsuarioUiState) = _estado.update {
        val nuevo = cambio(it).copy(errorGeneral = null)
        if (it.errores != UsuarioErrores()) nuevo.copy(errores = validar(nuevo)) else nuevo
    }

    fun validarFormulario(): Boolean {
        val errores = validar(_estado.value)
        _estado.update { it.copy(errores = errores) }
        return errores == UsuarioErrores()
    }

    // Valida en la app, envía a ms-usuarios y, si responde bien, guarda la sesión y avisa para navegar.
    fun registrar(onRegistrado: () -> Unit) {
        if (_estado.value.enviando || !validarFormulario()) return
        val d = _estado.value
        _estado.update { it.copy(enviando = true, errorGeneral = null) }
        viewModelScope.launch {
            val solicitud = RegistroSolicitud(
                d.nombre.trim(), d.correo.trim(), d.telefono.trim(), d.rutEmpresa.trim(), d.tipoNegocio, d.clave, d.aceptaTerminos,
            )
            when (val r = cuentas.registrar(solicitud)) {
                is Resultado.Exito -> {
                    sesiones.guardar(r.valor)
                    _estado.value = UsuarioUiState()
                    onRegistrado()
                }
                is Resultado.Error -> _estado.update { it.copy(enviando = false).conErrorDelServidor(r) }
            }
        }
    }

    // Los errores de campo que devuelve el servidor se muestran en su campo, igual que los locales.
    private fun UsuarioUiState.conErrorDelServidor(e: Resultado.Error): UsuarioUiState {
        if (e.codigo == 409) return copy(errores = errores.copy(correo = e.mensaje))
        if (e.campos.isEmpty()) return copy(errorGeneral = e.mensaje)
        val c = e.campos
        return copy(
            errores = UsuarioErrores(
                nombre = c["nombre"], correo = c["correo"], telefono = c["telefono"], rutEmpresa = c["rutEmpresa"],
                tipoNegocio = c["tipoNegocio"], clave = c["clave"], terminos = c["aceptaTerminos"],
            ),
        )
    }

    fun nuevaUriParaCamara(): Uri = fotos.nuevaUriParaCamara()

    // Cancelar la cámara o la galería no cambia la foto actual.
    fun fotoTomada(uri: Uri, exito: Boolean) {
        if (exito) _fotoUri.value = uri
    }

    fun fotoDeGaleria(uri: Uri?) {
        if (uri != null) _fotoUri.value = uri
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]!!
                val sesiones = SesionRepository(app.dataStore)
                UsuarioViewModel(Dependencias.cuentas(sesiones), sesiones, FotoRepository(app))
            }
        }
    }
}
