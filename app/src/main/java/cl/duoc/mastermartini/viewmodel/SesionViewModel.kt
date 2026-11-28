package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mastermartini.data.model.Cuenta
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.data.model.Sesion
import cl.duoc.mastermartini.model.EliminarCuentaUiState
import cl.duoc.mastermartini.model.LoginUiState
import cl.duoc.mastermartini.repository.CuentaRepository
import cl.duoc.mastermartini.repository.Resultado
import cl.duoc.mastermartini.repository.SesionRepository
import cl.duoc.mastermartini.repository.dataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Sesión opcional: sin iniciar sesión se ven recetas, videos y cursos; para comprar se pide la cuenta.
class SesionViewModel(
    private val sesiones: SesionRepository,
    private val cuentas: CuentaRepository,
) : ViewModel() {

    val sesion: StateFlow<Sesion?> = sesiones.sesion.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _login = MutableStateFlow(LoginUiState())
    val login: StateFlow<LoginUiState> = _login

    private val _eliminar = MutableStateFlow(EliminarCuentaUiState())
    val eliminar: StateFlow<EliminarCuentaUiState> = _eliminar

    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso

    // Para que la pantalla de carga sepa a qué capa ir según el rol guardado.
    suspend fun rolGuardado(): Rol? = sesiones.actual()?.cuenta?.rol

    fun onCorreo(v: String) = _login.update { it.copy(correo = v, error = null) }
    fun onClave(v: String) = _login.update { it.copy(clave = v, error = null) }

    fun iniciarSesion(onIngreso: (Rol) -> Unit) {
        val datos = _login.value
        if (datos.enviando) return
        if (datos.correo.isBlank() || datos.clave.isBlank()) {
            _login.update { it.copy(error = "Ingresa tu correo y tu contraseña") }
            return
        }
        _login.update { it.copy(enviando = true, error = null) }
        viewModelScope.launch {
            when (val r = cuentas.iniciarSesion(datos.correo, datos.clave)) {
                is Resultado.Exito -> {
                    sesiones.guardar(r.valor)
                    _login.value = LoginUiState()
                    onIngreso(r.valor.cuenta.rol)
                }
                is Resultado.Error -> _login.update { it.copy(enviando = false, error = r.mensaje) }
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch { sesiones.cerrar() }
    }

    fun onCorreoConfirmacion(v: String) = _eliminar.update { it.copy(correo = v, error = null) }

    // El cliente confirma escribiendo su correo; la cuenta se borra 12 días después.
    fun programarEliminacion(onProgramada: () -> Unit) {
        val datos = _eliminar.value
        if (datos.enviando) return
        if (!correoValido(datos.correo)) {
            _eliminar.update { it.copy(error = "Escribe el correo con el que te registraste") }
            return
        }
        _eliminar.update { it.copy(enviando = true, error = null) }
        viewModelScope.launch {
            when (val r = cuentas.programarMiEliminacion(datos.correo)) {
                is Resultado.Exito -> {
                    actualizar(r.valor)
                    _eliminar.value = EliminarCuentaUiState()
                    onProgramada()
                }
                is Resultado.Error -> {
                    _eliminar.update { it.copy(enviando = false, error = r.mensaje) }
                    cerrarSiVencio(r)
                }
            }
        }
    }

    fun cancelarEliminacion() {
        viewModelScope.launch {
            when (val r = cuentas.cancelarMiEliminacion()) {
                is Resultado.Exito -> {
                    actualizar(r.valor)
                    _aviso.value = "Cancelaste la eliminación de tu cuenta"
                }
                is Resultado.Error -> {
                    _aviso.value = r.mensaje
                    cerrarSiVencio(r)
                }
            }
        }
    }

    fun ocultarAviso() {
        _aviso.value = null
    }

    private suspend fun actualizar(cuenta: Cuenta) = sesiones.actualizarCuenta(cuenta)

    // Un 401 con sesión guardada significa que el token venció o la cuenta fue suspendida.
    private suspend fun cerrarSiVencio(e: Resultado.Error) {
        if (e.codigo == 401) sesiones.cerrar()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val sesiones = SesionRepository(this[APPLICATION_KEY]!!.dataStore)
                SesionViewModel(sesiones, Dependencias.cuentas(sesiones))
            }
        }
    }
}
