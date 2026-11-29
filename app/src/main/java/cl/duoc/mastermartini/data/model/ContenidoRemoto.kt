package cl.duoc.mastermartini.data.model

// Contenido tal como lo entrega ms-contenidos. El repositorio lo convierte al modelo que usan las pantallas.
data class VideoDto(val titulo: String, val videoId: String)

data class IngredienteDto(val nombre: String, val cantidad: String)

data class RecetaDto(
    val ingredientes: List<IngredienteDto>? = null,
    val implementos: List<String>? = null,
    val resumen: List<String>? = null,
)

data class ModuloDto(
    val titulo: String,
    val detalle: String,
    val video: VideoDto,
    val receta: RecetaDto? = null,
    val insumos: List<String>? = null,
)

data class ContenidoDto(
    val id: Long,
    val tipo: String,
    val categoria: String,
    val linea: String,
    val titulo: String,
    val detalle: String,
    val descripcion: String,
    val imagen: String? = null,
    val video: VideoDto? = null,
    val receta: RecetaDto? = null,
    val insumos: List<String>? = null,
    val destacado: Boolean = false,
    val visitas: Long = 0,
    val modulos: List<ModuloDto>? = null,
)

data class Destacar(val destacado: Boolean)

data class Visitas(val visitas: Long)
