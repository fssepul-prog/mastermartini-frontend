package cl.duoc.mastermartini.model

// Datos publicados por el autor del video: cada sección solo se muestra si tiene información.
data class Receta(
    val ingredientes: List<Ingrediente> = emptyList(),
    val implementos: List<String> = emptyList(),
    val resumen: List<String> = emptyList(),
)
