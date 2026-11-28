package cl.duoc.mastermartini.viewmodel

import android.net.Uri
import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.model.UsuarioErrores
import cl.duoc.mastermartini.repository.CuentaRepository
import cl.duoc.mastermartini.repository.FotoRepository
import cl.duoc.mastermartini.repository.Resultado
import cl.duoc.mastermartini.repository.SesionRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    fun sesiones() = mockk<SesionRepository>(relaxed = true)

    fun completarFormularioValido(vm: UsuarioViewModel) {
        vm.onNombre("Ana Pérez")
        vm.onCorreo("ana@correo.cl")
        vm.onTelefono("912345678")
        vm.onRut("76.123.456-0")
        vm.onTipoNegocio("Pastelería")
        vm.onClave("secreta123")
        vm.onTerminos(true)
    }

    "antes del primer envío no se muestran errores mientras se escribe" {
        val vm = UsuarioViewModel(mockk(), sesiones(), mockk())

        vm.onCorreo("correo-malo")

        vm.estado.value.errores shouldBe UsuarioErrores()
    }

    "después de un envío fallido, el error desaparece al corregir el campo" {
        val vm = UsuarioViewModel(mockk(), sesiones(), mockk())

        vm.validarFormulario() shouldBe false
        vm.estado.value.errores.correo shouldNotBe null

        vm.onCorreo("ana@correo.cl")
        vm.estado.value.errores.correo shouldBe null
    }

    "registrar con datos válidos crea la cuenta en el servidor, guarda la sesión y navega" {
        val cuentas = mockk<CuentaRepository> { coEvery { registrar(any()) } returns Resultado.Exito(Datos.sesionAna) }
        val sesiones = sesiones()
        val vm = UsuarioViewModel(cuentas, sesiones, mockk())
        var navego = false

        completarFormularioValido(vm)
        vm.registrar { navego = true }

        coVerify { sesiones.guardar(Datos.sesionAna) }
        navego shouldBe true
        vm.estado.value.nombre shouldBe ""
    }

    "registrar con datos inválidos no llama al servidor" {
        val cuentas = mockk<CuentaRepository>()
        val vm = UsuarioViewModel(cuentas, sesiones(), mockk())

        vm.registrar { }

        coVerify(exactly = 0) { cuentas.registrar(any()) }
    }

    "un correo ya registrado se muestra en el campo correo" {
        val cuentas = mockk<CuentaRepository> {
            coEvery { registrar(any()) } returns Resultado.Error("Ya existe una cuenta con ese correo", 409)
        }
        val vm = UsuarioViewModel(cuentas, sesiones(), mockk())

        completarFormularioValido(vm)
        vm.registrar { }

        vm.estado.value.errores.correo shouldBe "Ya existe una cuenta con ese correo"
        vm.estado.value.enviando shouldBe false
    }

    "los errores de campo del servidor se muestran en cada campo" {
        val cuentas = mockk<CuentaRepository> {
            coEvery { registrar(any()) } returns Resultado.Error(
                "Revisa los datos ingresados", 400, mapOf("rutEmpresa" to "RUT inválido", "aceptaTerminos" to "Acepta"),
            )
        }
        val vm = UsuarioViewModel(cuentas, sesiones(), mockk())

        completarFormularioValido(vm)
        vm.registrar { }

        vm.estado.value.errores.rutEmpresa shouldBe "RUT inválido"
        vm.estado.value.errores.terminos shouldBe "Acepta"
    }

    "sin conexión se muestra un error general que desaparece al editar" {
        val cuentas = mockk<CuentaRepository> { coEvery { registrar(any()) } returns Resultado.Error("Sin conexión") }
        val vm = UsuarioViewModel(cuentas, sesiones(), mockk())

        completarFormularioValido(vm)
        vm.registrar { }
        vm.estado.value.errorGeneral shouldBe "Sin conexión"

        vm.onNombre("Ana María Pérez")
        vm.estado.value.errorGeneral shouldBe null
    }

    "la foto de la cámara solo se usa si la captura resultó" {
        val uri = mockk<Uri>()
        val fotos = mockk<FotoRepository> { every { nuevaUriParaCamara() } returns uri }
        val vm = UsuarioViewModel(mockk(), sesiones(), fotos)

        vm.nuevaUriParaCamara() shouldBe uri
        vm.fotoTomada(uri, exito = false)
        vm.fotoUri.value shouldBe null

        vm.fotoTomada(uri, exito = true)
        vm.fotoUri.value shouldBe uri
    }

    "cancelar la galería no cambia la foto actual" {
        val vm = UsuarioViewModel(mockk(), sesiones(), mockk())
        val uri = mockk<Uri>()

        vm.fotoDeGaleria(uri)
        vm.fotoDeGaleria(null)

        vm.fotoUri.value shouldBe uri
    }
})
