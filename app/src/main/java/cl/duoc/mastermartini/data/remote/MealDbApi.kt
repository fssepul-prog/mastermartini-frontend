package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.data.model.PostreDetalleRespuesta
import cl.duoc.mastermartini.data.model.PostresRespuesta
import retrofit2.http.GET
import retrofit2.http.Query

// API externa TheMealDB: gratuita, sin registro. La "1" de la dirección es su clave pública de prueba.
interface MealDbApi {
    @GET("filter.php")
    suspend fun porCategoria(@Query("c") categoria: String): PostresRespuesta

    @GET("lookup.php")
    suspend fun detalle(@Query("i") id: String): PostreDetalleRespuesta

    companion object {
        const val URL = "https://www.themealdb.com/api/json/v1/1/"
    }
}
