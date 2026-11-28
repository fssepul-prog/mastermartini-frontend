package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.data.model.Postre
import cl.duoc.mastermartini.data.model.postreDesde
import cl.duoc.mastermartini.data.remote.MealDbApi

// Postres del mundo desde TheMealDB. No pasa por los microservicios.
class PostresRepository(private val api: MealDbApi) {

    suspend fun postres() = llamarApi { api.porCategoria("Dessert").meals.orEmpty().sortedBy { it.strMeal } }

    suspend fun detalle(id: String): Resultado<Postre> =
        when (val r = llamarApi { api.detalle(id).meals?.firstOrNull() }) {
            is Resultado.Exito -> r.valor?.let { Resultado.Exito(postreDesde(it)) } ?: Resultado.Error("No encontramos ese postre.")
            is Resultado.Error -> r
        }
}
