package cl.duoc.mastermartini.model

data class Contenido(
    val id: Int,
    val tipo: TipoContenido,
    val categoria: CategoriaPreparacion,
    val titulo: String,
    val detalle: String,
    val descripcion: String,
    val imagen: Int? = null, // Asignación para el casillero de imágenes. Si un apartado no tiene una asignada, queda con una alternativa (sin implementar).
    val video: VideoReferencia? = null,
    val receta: Receta? = null,
    val modulos: List<Modulo> = emptyList(),
)
