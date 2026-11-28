package cl.duoc.mastermartini.viewmodel

import android.net.Uri
import cl.duoc.mastermartini.model.UsuarioErrores
import cl.duoc.mastermartini.model.UsuarioUiState
import cl.duoc.mastermartini.repository.FotoRepository
import cl.duoc.mastermartini.repository.UsuarioRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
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
class UsuarioViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    fun usuariosCon(guardado: UsuarioUiState?) = mockk<UsuarioRepository> {
        every { usuario } returns flowOf(guardado)
        coEvery { guardar(any()) } returns Unit
    }

    fun completarFormularioValido(vm: UsuarioViewModel) {
        vm.onNombre("Ana Pérez")
        vm.onCorreo("ana@correo.cl")
        vm.onTelefono("912345678")
        vm.onRut("76.123.456-0")
        vm.onTipoNegocio("Pastelería")
        vm.onClave("secreta123")
        vm.onTerminos(true)
    }

    "si ya se registró, el perfil muestra sus datos guardados" {
        val guardado = UsuarioUiState(nombre = "Ana Pérez", correo = "ana@correo.cl")
        val vm = UsuarioViewModel(usuariosCon(guardado), mockk())

        vm.estado.value shouldBe guardado
        vm.estaRegistrado() shouldBe true
    }

    "sin registro previo el formulario parte vacío" {
        val vm = UsuarioViewModel(usuariosCon(null), mockk())

        vm.estado.value shouldBe UsuarioUiState()
        vm.estaRegistrado() shouldBe false
    }

    "antes del primer envío no se muestran errores mientras se escribe" {
        val vm = UsuarioViewModel(usuariosCon(null), mockk())

        vm.onCorreo("correo-malo")

        vm.estado.value.errores shouldBe UsuarioErrores()
    }

    "después de un envío fallido, el error desaparece al corregir el campo" {
        val vm = UsuarioViewModel(usuariosCon(null), mockk())

        vm.validarFormulario() shouldBe false
        vm.estado.value.errores.correo shouldNotBe null

        vm.onCorreo("ana@correo.cl")
        vm.estado.value.errores.correo shouldBe null
    }

    "registrar con datos válidos guarda y avisa para navegar" {
        val usuarios = usuariosCon(null)
        val vm = UsuarioViewModel(usuarios, mockk())
        var navego = false

        completarFormularioValido(vm)
        vm.registrar { navego = true }

        coVerify { usuarios.guardar(any()) }
        navego shouldBe true
    }

    "registrar con datos inválidos no guarda ni navega" {
        val usuarios = usuariosCon(null)
        val vm = UsuarioViewModel(usuarios, mockk())
        var navego = false

        vm.registrar { navego = true }

        coVerify(exactly = 0) { usuarios.guardar(any()) }
        navego shouldBe false
    }

    "la foto de la cámara solo se usa si la captura resultó" {
        val uri = mockk<Uri>()
        val fotos = mockk<FotoRepository> { every { nuevaUriParaCamara() } returns uri }
        val vm = UsuarioViewModel(usuariosCon(null), fotos)

        vm.nuevaUriParaCamara() shouldBe uri
        vm.fotoTomada(uri, exito = false)
        vm.fotoUri.value shouldBe null

        vm.fotoTomada(uri, exito = true)
        vm.fotoUri.value shouldBe uri
    }

    "cancelar la galería no cambia la foto actual" {
        val vm = UsuarioViewModel(usuariosCon(null), mockk())
        val uri = mockk<Uri>()

        vm.fotoDeGaleria(uri)
        vm.fotoDeGaleria(null)

        vm.fotoUri.value shouldBe uri
    }
})
