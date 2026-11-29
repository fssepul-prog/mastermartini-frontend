package cl.duoc.mastermartini.model

data class Contenido(
    val id: Long,
    val tipo: TipoContenido,
    val categoria: CategoriaPreparacion,
    val titulo: String,
    val detalle: String,
    val descripcion: String,
    val imagen: Int? = null, // Imagen local de la app; si no hay, se muestra un ícono según el tipo.
    val video: VideoReferencia? = null,
    val receta: Receta? = null,
    val modulos: List<Modulo> = emptyList(),
    val linea: String = "PP",
    val insumos: List<String> = emptyList(), // códigos de productos del catálogo que usa la receta
    val destacado: Boolean = false,
    val visitas: Long = 0,
)
