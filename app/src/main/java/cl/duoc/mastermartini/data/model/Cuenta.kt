package cl.duoc.mastermartini.data.model

enum class Rol { CLIENTE, VENDEDOR, ADMIN }

// Cuenta tal como la devuelve ms-usuarios (nunca trae la contraseña).
data class Cuenta(
    val id: Long,
    val nombre: String,
    val correo: String,
    val telefono: String? = null,
    val rutEmpresa: String? = null,
    val tipoNegocio: String? = null,
    val rol: Rol = Rol.CLIENTE,
    val estado: String = "ACTIVA",
    val eliminacionProgramadaPara: String? = null,
    val eliminacionPorAdmin: Boolean = false,
    val direccion: String? = null, // dirección de despacho: se guarda al confirmar el primer pedido
    val comuna: String? = null,
    val region: String? = null,
) {
    val eliminacionProgramada: Boolean get() = estado == "ELIMINACION_PROGRAMADA"
}

// Respuesta de registro e inicio de sesión: el token JWT y la cuenta.
data class Sesion(val token: String, val cuenta: Cuenta)
