package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.data.model.CambiarRolSolicitud
import cl.duoc.mastermartini.data.model.ConfirmarEliminacionSolicitud
import cl.duoc.mastermartini.data.model.CrearCuentaSolicitud
import cl.duoc.mastermartini.data.model.LoginSolicitud
import cl.duoc.mastermartini.data.model.RegistroSolicitud
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.data.remote.UsuariosApi
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

class CuentaRepositoryTest : StringSpec({

    fun errorHttp(codigo: Int, json: String) = HttpException(Response.error<Any>(codigo, json.toResponseBody()))

    "cada operación devuelve el resultado de la API" {
        val api = mockk<UsuariosApi> {
            coEvery { registrar(any()) } returns Datos.sesionAna
            coEvery { iniciarSesion(LoginSolicitud("ana@correo.cl", "secreta123")) } returns Datos.sesionAna
            coEvery { programarMiEliminacion(ConfirmarEliminacionSolicitud("ana@correo.cl")) } returns Datos.ana
            coEvery { cancelarMiEliminacion() } returns Datos.ana
            coEvery { listar() } returns listOf(Datos.ana)
            coEvery { crear(any()) } returns Datos.pedro
            coEvery { cambiarRol(2, CambiarRolSolicitud(Rol.ADMIN)) } returns Datos.ana
            coEvery { programarEliminacion(2) } returns Datos.ana
            coEvery { cancelarEliminacion(2) } returns Datos.ana
        }
        val repo = CuentaRepository(api)
        val registro = RegistroSolicitud("Ana", "ana@correo.cl", "912345678", "76.123.456-0", "Pastelería", "secreta123", true)

        repo.registrar(registro) shouldBe Resultado.Exito(Datos.sesionAna)
        repo.iniciarSesion(" ana@correo.cl ", "secreta123") shouldBe Resultado.Exito(Datos.sesionAna)
        repo.programarMiEliminacion(" ana@correo.cl") shouldBe Resultado.Exito(Datos.ana)
        repo.cancelarMiEliminacion() shouldBe Resultado.Exito(Datos.ana)
        repo.listar() shouldBe Resultado.Exito(listOf(Datos.ana))
        repo.crear(CrearCuentaSolicitud("Pedro", "p@correo.cl", "clave-segura", Rol.VENDEDOR)) shouldBe Resultado.Exito(Datos.pedro)
        repo.cambiarRol(2, Rol.ADMIN) shouldBe Resultado.Exito(Datos.ana)
        repo.programarEliminacion(2) shouldBe Resultado.Exito(Datos.ana)
        repo.cancelarEliminacion(2) shouldBe Resultado.Exito(Datos.ana)
    }

    "un error de la API trae su mensaje, su código y los errores por campo" {
        val r = llamarApi<Unit> {
            throw errorHttp(400, """{"error":"Revisa los datos ingresados","campos":{"correo":"Correo inválido"}}""")
        }

        r shouldBe Resultado.Error("Revisa los datos ingresados", 400, mapOf("correo" to "Correo inválido"))
    }

    "un error sin cuerpo JSON muestra el código" {
        llamarApi<Unit> { throw errorHttp(500, "fallo interno") } shouldBe Resultado.Error("Ocurrió un error (código 500)", 500)
    }

    "sin conexión con el servidor muestra un mensaje claro" {
        llamarApi<Unit> { throw IOException("sin red") } shouldBe Resultado.Error(SIN_CONEXION)
    }
})
