package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.data.model.CambiarRolSolicitud
import cl.duoc.mastermartini.data.model.ConfirmarEliminacionSolicitud
import cl.duoc.mastermartini.data.model.CrearCuentaSolicitud
import cl.duoc.mastermartini.data.model.DespachoSolicitud
import cl.duoc.mastermartini.data.model.LoginSolicitud
import cl.duoc.mastermartini.data.model.RegistroSolicitud
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.data.remote.UsuariosApi

// Guía 14: el repositorio es el único que habla con la API; los ViewModel solo reciben Resultado.
class CuentaRepository(private val api: UsuariosApi) {

    suspend fun registrar(datos: RegistroSolicitud) = llamarApi { api.registrar(datos) }

    suspend fun iniciarSesion(correo: String, clave: String) =
        llamarApi { api.iniciarSesion(LoginSolicitud(correo.trim(), clave)) }

    suspend fun programarMiEliminacion(correo: String) =
        llamarApi { api.programarMiEliminacion(ConfirmarEliminacionSolicitud(correo.trim())) }

    suspend fun cancelarMiEliminacion() = llamarApi { api.cancelarMiEliminacion() }

    suspend fun guardarDespacho(datos: DespachoSolicitud) = llamarApi { api.guardarDespacho(datos) }

    suspend fun listar() = llamarApi { api.listar() }

    suspend fun crear(datos: CrearCuentaSolicitud) = llamarApi { api.crear(datos) }

    suspend fun cambiarRol(id: Long, rol: Rol) = llamarApi { api.cambiarRol(id, CambiarRolSolicitud(rol)) }

    suspend fun programarEliminacion(id: Long) = llamarApi { api.programarEliminacion(id) }

    suspend fun cancelarEliminacion(id: Long) = llamarApi { api.cancelarEliminacion(id) }
}
