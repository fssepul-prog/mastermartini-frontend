package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.model.Preferencias
import cl.duoc.mastermartini.repository.PreferenciasRepository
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
class PreferenciasViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    fun repoCon(guardadas: Preferencias) = mockk<PreferenciasRepository>(relaxUnitFun = true) {
        every { preferencias } returns flowOf(guardadas)
        coEvery { guardar(any()) } returns Unit
    }

    "al iniciar carga las preferencias guardadas y la letra grande del tema" {
        val vm = PreferenciasViewModel(repoCon(Preferencias(letraGrande = true, intereses = setOf("Heladería"))))

        vm.estado.value.cargando shouldBe false
        vm.estado.value.preferencias.intereses shouldBe setOf("Heladería")
        vm.letraGrande.value shouldBe true
    }

    "los cambios quedan en memoria y la letra grande del tema no cambia hasta guardar" {
        val vm = PreferenciasViewModel(repoCon(Preferencias()))

        vm.cambiarLetraGrande(true)
        vm.cambiarAvisos(true)
        vm.alternarInteres("Bollería")

        vm.estado.value.preferencias shouldBe Preferencias(letraGrande = true, avisos = true, intereses = setOf("Bollería"))
        vm.letraGrande.value shouldBe false
    }

    "tocar dos veces un interés lo quita" {
        val vm = PreferenciasViewModel(repoCon(Preferencias()))

        vm.alternarInteres("Galletas")
        vm.alternarInteres("Galletas")

        vm.estado.value.preferencias.intereses shouldBe emptySet()
    }

    "guardar persiste, aplica la letra grande y muestra el mensaje hasta ocultarlo" {
        val repo = repoCon(Preferencias())
        val vm = PreferenciasViewModel(repo)

        vm.cambiarLetraGrande(true)
        vm.guardar()

        coVerify { repo.guardar(Preferencias(letraGrande = true)) }
        vm.letraGrande.value shouldBe true
        vm.estado.value.guardado shouldBe true

        vm.ocultarMensaje()
        vm.estado.value.guardado shouldBe false
    }

    "editar después de guardar oculta el mensaje de confirmación" {
        val vm = PreferenciasViewModel(repoCon(Preferencias()))

        vm.guardar()
        vm.cambiarAvisos(true)

        vm.estado.value.guardado shouldBe false
    }
})
