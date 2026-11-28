package cl.duoc.mastermartini.model

// Guía 11: estado del formulario de registro y sus errores por campo.
data class UsuarioUiState(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val rutEmpresa: String = "",
    val tipoNegocio: String = "",
    val clave: String = "",
    val aceptaTerminos: Boolean = false,
    val errores: UsuarioErrores = UsuarioErrores(),
    // Mientras espera la respuesta de ms-usuarios; evita enviar el registro dos veces.
    val enviando: Boolean = false,
    // Error que no es de un campo, por ejemplo sin conexión con el servidor.
    val errorGeneral: String? = null,
)
