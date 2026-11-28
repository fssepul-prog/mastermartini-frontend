package cl.duoc.mastermartini.model

import cl.duoc.mastermartini.data.model.Rol

// Estado de los formularios de inicio de sesión, eliminación de cuenta y cuentas del administrador.
data class LoginUiState(
    val correo: String = "",
    val clave: String = "",
    val error: String? = null,
    val enviando: Boolean = false,
)

data class EliminarCuentaUiState(
    val correo: String = "",
    val error: String? = null,
    val enviando: Boolean = false,
)

data class CrearCuentaUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val telefono: String = "",
    val rol: Rol = Rol.VENDEDOR,
    val errores: Map<String, String> = emptyMap(),
    val enviando: Boolean = false,
)
