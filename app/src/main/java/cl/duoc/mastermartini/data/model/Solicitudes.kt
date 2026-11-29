package cl.duoc.mastermartini.data.model

// Cuerpos que la app envía a ms-usuarios.
data class RegistroSolicitud(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val rutEmpresa: String,
    val tipoNegocio: String,
    val clave: String,
    val aceptaTerminos: Boolean,
)

data class LoginSolicitud(val correo: String, val clave: String)

data class CrearCuentaSolicitud(
    val nombre: String,
    val correo: String,
    val clave: String,
    val rol: Rol,
    val telefono: String? = null,
)

data class CambiarRolSolicitud(val rol: Rol)

data class DespachoSolicitud(val direccion: String, val comuna: String, val region: String)

data class ConfirmarEliminacionSolicitud(val correo: String)

// Formato de error de la API: un mensaje general y, si son errores de validación, el mensaje de cada campo.
data class ErrorRespuesta(val error: String? = null, val campos: Map<String, String>? = null)
