package cl.duoc.mastermartini.model

data class Modulo(
    val titulo: String,
    val detalle: String,
    val video: VideoReferencia,
    val receta: Receta? = null,
    val insumos: List<String> = emptyList(),
)
