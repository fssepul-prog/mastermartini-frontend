package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.data.model.Categoria
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.data.model.ProductoSolicitud
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

// ms-catalogo (puerto 8083). Ver es público; crear, editar, eliminar y subir imágenes exige el token de un administrador.
interface CatalogoApi {
    @GET("api/v1/productos")
    suspend fun productos(): List<Producto>

    @GET("api/v1/productos/{codigo}")
    suspend fun producto(@Path("codigo") codigo: String): Producto

    @GET("api/v1/categorias")
    suspend fun categorias(): List<Categoria>

    @POST("api/v1/productos")
    suspend fun crear(@Body datos: ProductoSolicitud): Producto

    @PUT("api/v1/productos/{codigo}")
    suspend fun actualizar(@Path("codigo") codigo: String, @Body datos: ProductoSolicitud): Producto

    @DELETE("api/v1/productos/{codigo}")
    suspend fun eliminar(@Path("codigo") codigo: String)

    @Multipart
    @POST("api/v1/productos/{codigo}/imagen")
    suspend fun subirImagen(@Path("codigo") codigo: String, @Part archivo: MultipartBody.Part): Producto
}
