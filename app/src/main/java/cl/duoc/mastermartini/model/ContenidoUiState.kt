package cl.duoc.mastermartini.model

// Estado de Inicio y Contenidos: todo lo que llegó de ms-contenidos, filtros activos y elemento abierto.
data class ContenidoUiState(
    val todos: List<Contenido> = emptyList(),
    val filtro: TipoContenido? = null,
    val categoria: CategoriaPreparacion? = null,
    val seleccionado: Contenido? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null, // aviso para el administrador al destacar
) {
    val lista get() = todos.filter { (filtro == null || it.tipo == filtro) && (categoria == null || it.categoria == categoria) }

    // Inicio: el curso que marcó el administrador (o el primero), las recetas y lo más visto.
    val destacado get() = todos.filter { it.tipo == TipoContenido.Curso }.let { cursos -> cursos.firstOrNull { it.destacado } ?: cursos.firstOrNull() }
    val recetasRecientes get() = todos.filter { it.tipo == TipoContenido.Receta }
    val populares get() = todos.sortedWith(compareByDescending<Contenido> { it.destacado }.thenByDescending { it.visitas }.thenBy { it.id }).take(4)
}
