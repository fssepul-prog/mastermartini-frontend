package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.repository.CuentaRepository
import cl.duoc.mastermartini.repository.Resultado
import cl.duoc.mastermartini.repository.SesionRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class SesionViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    fun sesiones() = mockk<SesionRepository>(relaxed = true) {
        every { sesion } returns flowOf(Datos.sesionAna)
        coEvery { actual() } returns Datos.sesionAna
    }

    "expone la sesión guardada y el rol para la pantalla de carga" {
        val vm = SesionViewModel(sesiones(), mockk())

        vm.sesion.value shouldBe Datos.sesionAna
        vm.rolGuardado() shouldBe Rol.CLIENTE
    }

    "iniciar sesión sin correo o contraseña muestra un error sin llamar al servidor" {
        val cuentas = mockk<CuentaRepository>()
        val vm = SesionViewModel(sesiones(), cuentas)

        vm.iniciarSesion { }

        vm.login.value.error shouldBe "Ingresa tu correo y tu contraseña"
        coVerify(exactly = 0) { cuentas.iniciarSesion(any(), any()) }
    }

    "iniciar sesión correctamente guarda la sesión y entrega el rol" {
        val cuentas = mockk<CuentaRepository> {
            coEvery { iniciarSesion("ana@correo.cl", "secreta123") } returns Resultado.Exito(Datos.sesionAna)
        }
        val sesiones = sesiones()
        val vm = SesionViewModel(sesiones, cuentas)
        var rol: Rol? = null

        vm.onCorreo("ana@correo.cl")
        vm.onClave("secreta123")
        vm.iniciarSesion { rol = it }

        coVerify { sesiones.guardar(Datos.sesionAna) }
        rol shouldBe Rol.CLIENTE
        vm.login.value.clave shouldBe ""
    }

    "credenciales incorrectas muestran el mensaje del servidor" {
        val cuentas = mockk<CuentaRepository> {
            coEvery { iniciarSesion(any(), any()) } returns Resultado.Error("Correo o contraseña incorrectos", 401)
        }
        val vm = SesionViewModel(sesiones(), cuentas)

        vm.onCorreo("ana@correo.cl")
        vm.onClave("mala")
        vm.iniciarSesion { }

        vm.login.value.error shouldBe "Correo o contraseña incorrectos"
        vm.login.value.enviando shouldBe false
    }

    "cerrar sesión borra la sesión guardada" {
        val sesiones = sesiones()
        SesionViewModel(sesiones, mockk()).cerrarSesion()

        coVerify { sesiones.cerrar() }
    }

    "programar la eliminación exige un correo válido" {
        val cuentas = mockk<CuentaRepository>()
        val vm = SesionViewModel(sesiones(), cuentas)

        vm.onCorreoConfirmacion("no-es-correo")
        vm.programarEliminacion { }

        vm.eliminar.value.error shouldBe "Escribe el correo con el que te registraste"
        coVerify(exactly = 0) { cuentas.programarMiEliminacion(any()) }
    }

    "programar la eliminación actualiza la cuenta con la fecha y vuelve" {
        val programada = Datos.ana.copy(estado = "ELIMINACION_PROGRAMADA", eliminacionProgramadaPara = "2026-12-13")
        val cuentas = mockk<CuentaRepository> { coEvery { programarMiEliminacion("ana@correo.cl") } returns Resultado.Exito(programada) }
        val sesiones = sesiones()
        val vm = SesionViewModel(sesiones, cuentas)
        var volvio = false

        vm.onCorreoConfirmacion("ana@correo.cl")
        vm.programarEliminacion { volvio = true }

        coVerify { sesiones.actualizarCuenta(programada) }
        volvio shouldBe true
        programada.eliminacionProgramada shouldBe true
    }

    "con pedidos pendientes se muestra el bloqueo del servidor" {
        val cuentas = mockk<CuentaRepository> {
            coEvery { programarMiEliminacion(any()) } returns Resultado.Error("Tiene 1 pedido(s) pendiente(s).", 409)
        }
        val vm = SesionViewModel(sesiones(), cuentas)

        vm.onCorreoConfirmacion("ana@correo.cl")
        vm.programarEliminacion { }

        vm.eliminar.value.error shouldBe "Tiene 1 pedido(s) pendiente(s)."
    }

    "si el token venció, el servidor responde 401 y se cierra la sesión" {
        val cuentas = mockk<CuentaRepository> { coEvery { programarMiEliminacion(any()) } returns Resultado.Error("No autorizado", 401) }
        val sesiones = sesiones()
        val vm = SesionViewModel(sesiones, cuentas)

        vm.onCorreoConfirmacion("ana@correo.cl")
        vm.programarEliminacion { }

        coVerify { sesiones.cerrar() }
    }

    "cancelar la eliminación actualiza la cuenta y muestra un aviso" {
        val cuentas = mockk<CuentaRepository> { coEvery { cancelarMiEliminacion() } returns Resultado.Exito(Datos.ana) }
        val sesiones = sesiones()
        val vm = SesionViewModel(sesiones, cuentas)

        vm.cancelarEliminacion()

        coVerify { sesiones.actualizarCuenta(Datos.ana) }
        vm.aviso.value shouldBe "Cancelaste la eliminación de tu cuenta"
        vm.ocultarAviso()
        vm.aviso.value shouldBe null
    }

    "si cancelar falla se muestra el error" {
        val cuentas = mockk<CuentaRepository> { coEvery { cancelarMiEliminacion() } returns Resultado.Error("Sin conexión") }
        val vm = SesionViewModel(sesiones(), cuentas)

        vm.cancelarEliminacion()

        vm.aviso.value shouldBe "Sin conexión"
    }
})
