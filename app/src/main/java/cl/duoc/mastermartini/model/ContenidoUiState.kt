package cl.duoc.mastermartini.model

// Estado de la pantalla de contenidos: filtros activos, lista filtrada y elemento abierto.
data class ContenidoUiState(
    val filtro: TipoContenido? = null,
    val categoria: CategoriaPreparacion? = null,
    val lista: List<Contenido> = emptyList(),
    val seleccionado: Contenido? = null,
)
