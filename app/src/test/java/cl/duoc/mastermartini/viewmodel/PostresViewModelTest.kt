package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.data.model.Postre
import cl.duoc.mastermartini.data.model.PostreResumen
import cl.duoc.mastermartini.repository.PostresRepository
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
class PostresViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val pavlova = PostreResumen("1", "Pavlova", "https://img/1.jpg", "Australia")
    val pie = PostreResumen("2", "Key Lime Pie", "https://img/2.jpg", "United States")
    val detalle = Postre("1", "Pavlova", "https://img/1.jpg", "Australia", listOf("Bake."), emptyList(), null)

    "cargar muestra los postres y no los vuelve a pedir" {
        val repo = mockk<PostresRepository> { coEvery { postres() } returns Resultado.Exito(listOf(pavlova, pie)) }
        val vm = PostresViewModel(repo)

        vm.cargar()
        vm.cargar()

        vm.estado.value.postres shouldBe listOf(pavlova, pie)
        vm.estado.value.cargando shouldBe false
        coVerify(exactly = 1) { repo.postres() }
    }

    "si falla muestra el error y se puede reintentar" {
        val repo = mockk<PostresRepository> { coEvery { postres() } returnsMany listOf(Resultado.Error("Sin conexión"), Resultado.Exito(listOf(pie))) }
        val vm = PostresViewModel(repo)

        vm.cargar()
        vm.estado.value.error shouldBe "Sin conexión"

        vm.cargar()
        vm.estado.value.error shouldBe null
        vm.estado.value.postres shouldBe listOf(pie)
    }

    "la búsqueda filtra por nombre sin importar mayúsculas" {
        val repo = mockk<PostresRepository> { coEvery { postres() } returns Resultado.Exito(listOf(pavlova, pie)) }
        val vm = PostresViewModel(repo)
        vm.cargar()

        vm.onBusqueda(" lime ")

        vm.estado.value.filtrados shouldBe listOf(pie)
    }

    "abrir carga el detalle del postre" {
        val repo = mockk<PostresRepository> { coEvery { detalle("1") } returns Resultado.Exito(detalle) }
        val vm = PostresViewModel(repo)

        vm.abrir("1")

        vm.estado.value.detalle shouldBe detalle
        vm.estado.value.cargandoDetalle shouldBe false
    }

    "si el detalle falla muestra el mensaje" {
        val repo = mockk<PostresRepository> { coEvery { detalle("9") } returns Resultado.Error("No encontramos ese postre.") }
        val vm = PostresViewModel(repo)

        vm.abrir("9")

        vm.estado.value.detalle shouldBe null
        vm.estado.value.errorDetalle shouldBe "No encontramos ese postre."
    }
})
