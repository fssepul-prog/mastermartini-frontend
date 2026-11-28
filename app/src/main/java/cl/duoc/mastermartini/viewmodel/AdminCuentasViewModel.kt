package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mastermartini.data.model.Cuenta
import cl.duoc.mastermartini.data.model.CrearCuentaSolicitud
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.model.CrearCuentaUiState
import cl.duoc.mastermartini.repository.CuentaRepository
import cl.duoc.mastermartini.repository.Resultado
import cl.duoc.mastermartini.repository.SesionRepository
import cl.duoc.mastermartini.repository.dataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminCuentasUiState(
    val cuentas: List<Cuenta> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null,
)

// Capa administrador: listar, crear cuentas, cambiar el rol y programar o cancelar la eliminación (12 días).
class AdminCuentasViewModel(private val repo: CuentaRepository) : ViewModel() {

    private val _estado = MutableStateFlow(AdminCuentasUiState())
    val estado: StateFlow<AdminCuentasUiState> = _estado

    private val _formulario = MutableStateFlow(CrearCuentaUiState())
    val formulario: StateFlow<CrearCuentaUiState> = _formulario

    fun cargar() {
        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            when (val r = repo.listar()) {
                is Resultado.Exito -> _estado.update { it.copy(cuentas = r.valor.sortedBy(Cuenta::id), cargando = false) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, mensaje = r.mensaje) }
            }
        }
    }

    fun cambiarRol(cuenta: Cuenta, rol: Rol) = ejecutar("Rol de ${cuenta.nombre} actualizado") { repo.cambiarRol(cuenta.id, rol) }

    fun programarEliminacion(cuenta: Cuenta) =
        ejecutar("La cuenta de ${cuenta.nombre} se eliminará en 12 días") { repo.programarEliminacion(cuenta.id) }

    fun cancelarEliminacion(cuenta: Cuenta) =
        ejecutar("Eliminación de ${cuenta.nombre} cancelada") { repo.cancelarEliminacion(cuenta.id) }

    fun ocultarMensaje() = _estado.update { it.copy(mensaje = null) }

    // Reemplaza en la lista la cuenta que devolvió el servidor, o muestra su mensaje de error.
    private fun ejecutar(exito: String, accion: suspend () -> Resultado<Cuenta>) {
        viewModelScope.launch {
            when (val r = accion()) {
                is Resultado.Exito -> _estado.update { e ->
                    e.copy(cuentas = e.cuentas.map { if (it.id == r.valor.id) r.valor else it }, mensaje = exito)
                }
                is Resultado.Error -> _estado.update { it.copy(mensaje = r.mensaje) }
            }
        }
    }

    fun onNombre(v: String) = editar { it.copy(nombre = v) }
    fun onCorreo(v: String) = editar { it.copy(correo = v) }
    fun onClave(v: String) = editar { it.copy(clave = v) }
    fun onTelefono(v: String) = editar { it.copy(telefono = v) }
    fun onRol(v: Rol) = editar { it.copy(rol = v) }

    private fun editar(cambio: (CrearCuentaUiState) -> CrearCuentaUiState) = _formulario.update {
        val nuevo = cambio(it)
        if (it.errores.isNotEmpty()) nuevo.copy(errores = validarCuenta(nuevo)) else nuevo
    }

    fun crearCuenta(onCreada: () -> Unit) {
        val f = _formulario.value
        val errores = validarCuenta(f)
        _formulario.update { it.copy(errores = errores) }
        if (errores.isNotEmpty() || f.enviando) return
        _formulario.update { it.copy(enviando = true) }
        viewModelScope.launch {
            val solicitud = CrearCuentaSolicitud(f.nombre.trim(), f.correo.trim(), f.clave, f.rol, f.telefono.trim().ifBlank { null })
            when (val r = repo.crear(solicitud)) {
                is Resultado.Exito -> {
                    _estado.update { it.copy(cuentas = it.cuentas + r.valor, mensaje = "Cuenta de ${r.valor.nombre} creada") }
                    _formulario.value = CrearCuentaUiState()
                    onCreada()
                }
                is Resultado.Error -> _formulario.update {
                    val campo = if (r.codigo == 409) mapOf("correo" to r.mensaje) else r.campos.ifEmpty { mapOf("general" to r.mensaje) }
                    it.copy(enviando = false, errores = campo)
                }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { AdminCuentasViewModel(Dependencias.cuentas(SesionRepository(this[APPLICATION_KEY]!!.dataStore))) }
        }
    }
}

// Mismas reglas que valida ms-usuarios al crear una cuenta; el teléfono es opcional.
fun validarCuenta(f: CrearCuentaUiState): Map<String, String> = buildMap {
    if (f.nombre.trim().length < 3) put("nombre", "Ingresa el nombre completo")
    if (!correoValido(f.correo)) put("correo", "Ingresa un correo válido, ej: nombre@correo.cl")
    if (f.clave.length < 8) put("clave", "Mínimo 8 caracteres")
    if (f.telefono.isNotBlank() && f.telefono.count(Char::isDigit) != 9) put("telefono", "Ingresa 9 dígitos, ej: 9 1234 5678")
}
