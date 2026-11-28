package cl.duoc.mastermartini.model

data class PreferenciasUiState(
    val cargando: Boolean = true,
    val preferencias: Preferencias = Preferencias(),
    val guardado: Boolean = false,
)
