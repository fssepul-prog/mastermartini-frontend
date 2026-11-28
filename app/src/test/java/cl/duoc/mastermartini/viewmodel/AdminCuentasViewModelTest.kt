package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.data.model.CrearCuentaSolicitud
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.model.CrearCuentaUiState
import cl.duoc.mastermartini.repository.CuentaRepository
import cl.duoc.mastermartini.repository.Resultado
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AdminCuentasViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "cargar muestra las cuentas ordenadas" {
        val repo = mockk<CuentaRepository> { coEvery { listar() } returns Resultado.Exito(listOf(Datos.pedro, Datos.ana)) }
        val vm = AdminCuentasViewModel(repo)

        vm.cargar()

        vm.estado.value.cuentas shouldBe listOf(Datos.ana, Datos.pedro)
        vm.estado.value.cargando shouldBe false
    }

    "si la lista no carga se muestra el mensaje" {
        val repo = mockk<CuentaRepository> { coEvery { listar() } returns Resultado.Error("Sin conexión") }
        val vm = AdminCuentasViewModel(repo)

        vm.cargar()

        vm.estado.value.mensaje shouldBe "Sin conexión"
        vm.ocultarMensaje()
        vm.estado.value.mensaje shouldBe null
    }

    "cambiar el rol reemplaza la cuenta en la lista" {
        val vendedora = Datos.ana.copy(rol = Rol.VENDEDOR)
        val repo = mockk<CuentaRepository> {
            coEvery { listar() } returns Resultado.Exito(listOf(Datos.ana))
            coEvery { cambiarRol(2, Rol.VENDEDOR) } returns Resultado.Exito(vendedora)
        }
        val vm = AdminCuentasViewModel(repo)

        vm.cargar()
        vm.cambiarRol(Datos.ana, Rol.VENDEDOR)

        vm.estado.value.cuentas shouldBe listOf(vendedora)
        vm.estado.value.mensaje shouldBe "Rol de Ana Pérez actualizado"
    }

    "programar y cancelar la eliminación usan la respuesta del servidor" {
        val programada = Datos.ana.copy(estado = "ELIMINACION_PROGRAMADA", eliminacionPorAdmin = true)
        val repo = mockk<CuentaRepository> {
            coEvery { listar() } returns Resultado.Exito(listOf(Datos.ana))
            coEvery { programarEliminacion(2) } returns Resultado.Exito(programada)
            coEvery { cancelarEliminacion(2) } returns Resultado.Exito(Datos.ana)
        }
        val vm = AdminCuentasViewModel(repo)

        vm.cargar()
        vm.programarEliminacion(Datos.ana)
        vm.estado.value.cuentas.single().eliminacionProgramada shouldBe true

        vm.cancelarEliminacion(programada)
        vm.estado.value.cuentas.single().eliminacionProgramada shouldBe false
    }

    "una regla incumplida del servidor se muestra como mensaje" {
        val repo = mockk<CuentaRepository> {
            coEvery { programarEliminacion(any()) } returns Resultado.Error("No puedes eliminar tu propia cuenta", 422)
        }
        val vm = AdminCuentasViewModel(repo)

        vm.programarEliminacion(Datos.ana)

        vm.estado.value.mensaje shouldBe "No puedes eliminar tu propia cuenta"
    }

    "crear una cuenta válida la agrega a la lista y limpia el formulario" {
        val repo = mockk<CuentaRepository> { coEvery { crear(any()) } returns Resultado.Exito(Datos.pedro) }
        val vm = AdminCuentasViewModel(repo)
        var creada = false

        vm.onNombre("Pedro Soto")
        vm.onCorreo("pedro@mastermartini.cl")
        vm.onClave("clave-segura")
        vm.onTelefono("")
        vm.onRol(Rol.VENDEDOR)
        vm.crearCuenta { creada = true }

        coVerify { repo.crear(CrearCuentaSolicitud("Pedro Soto", "pedro@mastermartini.cl", "clave-segura", Rol.VENDEDOR, null)) }
        creada shouldBe true
        vm.estado.value.cuentas shouldBe listOf(Datos.pedro)
        vm.formulario.value shouldBe CrearCuentaUiState()
    }

    "un formulario inválido muestra los errores y no llama al servidor; se corrigen al editar" {
        val repo = mockk<CuentaRepository>()
        val vm = AdminCuentasViewModel(repo)

        vm.crearCuenta { }
        vm.formulario.value.errores.keys shouldBe setOf("nombre", "correo", "clave")
        coVerify(exactly = 0) { repo.crear(any()) }

        vm.onNombre("Pedro Soto")
        vm.formulario.value.errores.containsKey("nombre") shouldBe false
    }

    "un correo repetido se muestra en su campo y otros errores como mensaje general" {
        val repo = mockk<CuentaRepository> {
            coEvery { crear(any()) } returnsMany listOf(
                Resultado.Error("Ya existe una cuenta con ese correo", 409),
                Resultado.Error("Sin conexión"),
            )
        }
        val vm = AdminCuentasViewModel(repo)
        vm.onNombre("Pedro Soto")
        vm.onCorreo("pedro@mastermartini.cl")
        vm.onClave("clave-segura")

        vm.crearCuenta { }
        vm.formulario.value.errores["correo"] shouldBe "Ya existe una cuenta con ese correo"

        vm.crearCuenta { }
        vm.formulario.value.errores shouldContainKey "general"
    }

    "el teléfono es opcional, pero si se escribe debe tener 9 dígitos" {
        validarCuenta(CrearCuentaUiState("Pedro", "p@correo.cl", "clave-segura", telefono = "")) shouldBe emptyMap()
        validarCuenta(CrearCuentaUiState("Pedro", "p@correo.cl", "clave-segura", telefono = "123")) shouldContainKey "telefono"
    }
})
