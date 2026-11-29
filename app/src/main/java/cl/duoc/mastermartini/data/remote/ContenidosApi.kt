package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.data.model.ContenidoDto
import cl.duoc.mastermartini.data.model.Destacar
import cl.duoc.mastermartini.data.model.Visitas
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// ms-contenidos (puerto 8082). Ver y sumar visitas es público; destacar es del administrador.
interface ContenidosApi {
    @GET("api/v1/contenidos")
    suspend fun contenidos(): List<ContenidoDto>

    @POST("api/v1/contenidos/{id}/visitas")
    suspend fun registrarVisita(@Path("id") id: Long): Visitas

    @PUT("api/v1/contenidos/{id}/destacado")
    suspend fun destacar(@Path("id") id: Long, @Body datos: Destacar): ContenidoDto
}
