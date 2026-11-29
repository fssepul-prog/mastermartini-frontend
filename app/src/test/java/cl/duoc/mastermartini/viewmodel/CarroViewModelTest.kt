package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.data.model.ItemCarro
import cl.duoc.mastermartini.repository.CarroRepository
import cl.duoc.mastermartini.repository.SesionRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class CarroViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    // Carro en memoria: guardar cambia lo que entrega items, igual que DataStore.
    fun carro(inicial: List<ItemCarro> = emptyList()): CarroRepository {
        val flujo = MutableStateFlow(inicial)
        return mockk {
            every { items } returns flujo
            coEvery { guardar(any()) } answers { flujo.value = firstArg() }
        }
    }

    fun conSesion() = mockk<SesionRepository> {
        every { sesion } returns flowOf(Datos.sesionAna)
        coEvery { actual() } returns Datos.sesionAna
    }

    "sin sesión no agrega y pide iniciarla" {
        val carro = carro()
        val sesiones = mockk<SesionRepository> {
            every { sesion } returns flowOf(null)
            coEvery { actual() } returns null
        }
        val vm = CarroViewModel(carro, sesiones)

        vm.agregar(listOf(Datos.hoja))

        vm.conSesion.value shouldBe false
        vm.aviso.value shouldBe "Inicia sesión para usar el carro"
        coVerify(exactly = 0) { carro.guardar(any()) }
    }

    "agregar guarda el producto con su precio y suma si ya estaba" {
        val vm = CarroViewModel(carro(), conSesion())

        vm.agregar(listOf(Datos.hoja), 3)
        vm.aviso.value shouldBe "Gran Master Hoja en el carro"
        vm.agregar(listOf(Datos.hoja), 2)

        vm.conSesion.value shouldBe true
        vm.items.value.single().cantidad shouldBe 5
        vm.items.value.single().subtotal shouldBe 5 * 95990
    }

    "añadir todos los insumos agrega una unidad de cada uno" {
        val vm = CarroViewModel(carro(), conSesion())

        vm.agregar(listOf(Datos.hoja, Datos.horneo))

        vm.items.value.map { it.codigo to it.cantidad } shouldBe listOf("MAR-01" to 1, "MAR-03" to 1)
        vm.aviso.value shouldBe "2 productos añadidos al carro"
        totalCarro(vm.items.value) shouldBe 95990 + 83990
        vm.ocultarAviso()
        vm.aviso.value shouldBe null
    }

    "la cantidad nunca pasa de 200 ni baja de 1" {
        val vm = CarroViewModel(carro(), conSesion())

        vm.agregar(listOf(Datos.hoja), 150)
        vm.agregar(listOf(Datos.hoja), 100)
        vm.items.value.single().cantidad shouldBe CANTIDAD_MAXIMA

        vm.cambiarCantidad("MAR-01", 0)
        vm.items.value.single().cantidad shouldBe 1

        vm.cambiarCantidad("MAR-01", -5)
        vm.items.value.single().cantidad shouldBe 1

        vm.cambiarCantidad("MAR-01", 12)
        vm.items.value.single().cantidad shouldBe 12
    }

    "una lista vacía no hace nada" {
        val carro = carro()
        CarroViewModel(carro, conSesion()).agregar(emptyList())
        coVerify(exactly = 0) { carro.guardar(any()) }
    }

    "quitar saca solo ese producto y vaciar deja el carro en cero" {
        val inicial = listOf(
            ItemCarro("MAR-01", "Hoja", "20 x 1 kg", 95990, null, 1),
            ItemCarro("MAR-03", "Horneo", "20 x 1 kg", 83990, null, 2),
        )
        val vm = CarroViewModel(carro(inicial), conSesion())

        vm.quitar("MAR-01")
        vm.items.value.map { it.codigo } shouldBe listOf("MAR-03")

        vm.vaciar()
        vm.items.value shouldBe emptyList()
    }
})
