package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.data.model.CambiarEstado
import cl.duoc.mastermartini.data.model.EstadoPedido
import cl.duoc.mastermartini.data.model.Pedido
import cl.duoc.mastermartini.data.model.PedidoSolicitud
import cl.duoc.mastermartini.data.model.ReporteVentas
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// ms-pedidos (puerto 8084). El cliente compra; el vendedor y el administrador gestionan; los reportes son del administrador.
interface PedidosApi {
    @POST("api/v1/pedidos")
    suspend fun crear(@Body datos: PedidoSolicitud): Pedido

    @GET("api/v1/pedidos/mios")
    suspend fun mios(): List<Pedido>

    @PUT("api/v1/pedidos/{id}/cancelacion")
    suspend fun cancelar(@Path("id") id: Long): Pedido

    @GET("api/v1/pedidos")
    suspend fun listar(@Query("estado") estado: EstadoPedido?): List<Pedido>

    @PUT("api/v1/pedidos/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: Long, @Body datos: CambiarEstado): Pedido

    // Fechas como 2026-11-30.
    @GET("api/v1/reportes/ventas")
    suspend fun reporte(@Query("desde") desde: String, @Query("hasta") hasta: String): ReporteVentas
}
