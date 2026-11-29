package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.data.model.CambiarRolSolicitud
import cl.duoc.mastermartini.data.model.ConfirmarEliminacionSolicitud
import cl.duoc.mastermartini.data.model.CrearCuentaSolicitud
import cl.duoc.mastermartini.data.model.Cuenta
import cl.duoc.mastermartini.data.model.DespachoSolicitud
import cl.duoc.mastermartini.data.model.LoginSolicitud
import cl.duoc.mastermartini.data.model.RegistroSolicitud
import cl.duoc.mastermartini.data.model.Sesion
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Guía 14: endpoints de ms-usuarios (puerto 8081).
interface UsuariosApi {

    @POST("api/v1/auth/registro")
    suspend fun registrar(@Body datos: RegistroSolicitud): Sesion

    @POST("api/v1/auth/login")
    suspend fun iniciarSesion(@Body datos: LoginSolicitud): Sesion

    @POST("api/v1/usuarios/me/eliminacion")
    suspend fun programarMiEliminacion(@Body datos: ConfirmarEliminacionSolicitud): Cuenta

    @DELETE("api/v1/usuarios/me/eliminacion")
    suspend fun cancelarMiEliminacion(): Cuenta

    @PUT("api/v1/usuarios/me/despacho")
    suspend fun guardarDespacho(@Body datos: DespachoSolicitud): Cuenta

    // Solo administrador.
    @GET("api/v1/usuarios")
    suspend fun listar(): List<Cuenta>

    @POST("api/v1/usuarios")
    suspend fun crear(@Body datos: CrearCuentaSolicitud): Cuenta

    @PUT("api/v1/usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: Long, @Body datos: CambiarRolSolicitud): Cuenta

    @POST("api/v1/usuarios/{id}/eliminacion")
    suspend fun programarEliminacion(@Path("id") id: Long): Cuenta

    @DELETE("api/v1/usuarios/{id}/eliminacion")
    suspend fun cancelarEliminacion(@Path("id") id: Long): Cuenta
}
