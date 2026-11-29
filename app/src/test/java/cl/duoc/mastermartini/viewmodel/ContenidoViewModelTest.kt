package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.model.CategoriaPreparacion
import cl.duoc.mastermartini.model.TipoContenido
import cl.duoc.mastermartini.repository.ContenidoRepository
import cl.duoc.mastermartini.repository.Resultado
import io.kotest.core.spec.style.StringSpec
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
class ContenidoViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    fun repo() = mockk<ContenidoRepository> { coEvery { contenidos() } returns Resultado.Exito(Datos.contenidos) }

    "al crearse carga los contenidos del servidor" {
        val vm = ContenidoViewModel(repo())

        vm.estado.value.todos shouldBe Datos.contenidos
        vm.estado.value.cargando shouldBe false
    }

    "si el servidor no responde muestra el error y se puede reintentar" {
        val repo = mockk<ContenidoRepository> {
            coEvery { contenidos() } returnsMany listOf(Resultado.Error("Sin conexión"), Resultado.Exito(Datos.contenidos))
        }
        val vm = ContenidoViewModel(repo)
        vm.estado.value.error shouldBe "Sin conexión"

        vm.cargar()

        vm.estado.value.error shouldBe null
        vm.estado.value.todos.size shouldBe 4
    }

    "los filtros de tipo y preparación se combinan" {
        val vm = ContenidoViewModel(repo())

        vm.filtrar(TipoContenido.Receta)
        vm.estado.value.lista.map { it.id } shouldBe listOf(1L, 4L)

        vm.filtrarCategoria(CategoriaPreparacion.Bolleria)
        vm.estado.value.lista.map { it.id } shouldBe listOf(1L)

        vm.filtrar(TipoContenido.Curso)
        vm.estado.value.lista shouldBe emptyList()

        vm.filtrar(null)
        vm.filtrarCategoria(null)
        vm.estado.value.lista.size shouldBe 4
    }

    "Inicio muestra el curso destacado, las recetas y los populares con los destacados primero" {
        val e = ContenidoViewModel(repo()).estado.value

        e.destacado shouldBe Datos.vitrina
        e.recetasRecientes shouldBe listOf(Datos.croissant, Datos.galletas)
        // destacado primero; luego más visitas; con empate, el id menor
        e.populares.map { it.id } shouldBe listOf(3L, 2L, 4L, 1L)
    }

    "sin cursos destacados la portada usa el primer curso" {
        val otro = Datos.vitrina.copy(destacado = false)
        val repo = mockk<ContenidoRepository> { coEvery { contenidos() } returns Resultado.Exito(listOf(Datos.croissant, otro)) }
        ContenidoViewModel(repo).estado.value.destacado shouldBe otro
    }

    "abrir un contenido suma la visita que devuelve el servidor" {
        val repo = repo().apply { coEvery { registrarVisita(1) } returns Resultado.Exito(6L) }
        val vm = ContenidoViewModel(repo)

        vm.seleccionar(Datos.croissant)

        vm.estado.value.seleccionado?.visitas shouldBe 6
        vm.estado.value.todos.first { it.id == 1L }.visitas shouldBe 6
    }

    "cerrar el detalle no registra visitas y una visita fallida no cambia nada" {
        val repo = repo().apply { coEvery { registrarVisita(2) } returns Resultado.Error("Sin conexión") }
        val vm = ContenidoViewModel(repo)

        vm.seleccionar(null)
        vm.estado.value.seleccionado shouldBe null

        vm.seleccionar(Datos.templado)
        vm.estado.value.seleccionado?.visitas shouldBe 20
        coVerify(exactly = 1) { repo.registrarVisita(any()) }
    }

    "el administrador destaca un contenido y ve el aviso" {
        val repo = repo().apply { coEvery { destacar(1, true) } returns Resultado.Exito(true) }
        val vm = ContenidoViewModel(repo)

        vm.destacar(Datos.croissant, true)

        vm.estado.value.todos.first { it.id == 1L }.destacado shouldBe true
        vm.estado.value.mensaje shouldBe "Croissant casero ahora es destacado"
        vm.ocultarMensaje()
        vm.estado.value.mensaje shouldBe null
    }

    "quitar el destacado y los errores del servidor también se avisan" {
        val repo = repo().apply {
            coEvery { destacar(3, false) } returns Resultado.Exito(false)
            coEvery { destacar(1, true) } returns Resultado.Error("No tienes permiso")
        }
        val vm = ContenidoViewModel(repo)

        vm.destacar(Datos.vitrina, false)
        vm.estado.value.mensaje shouldBe "Pastelería de vitrina ya no es destacado"

        vm.destacar(Datos.croissant, true)
        vm.estado.value.mensaje shouldBe "No tienes permiso"
        vm.estado.value.todos.first { it.id == 1L }.destacado shouldBe false
    }
})
