package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.data.model.formatoPesos
import cl.duoc.mastermartini.repository.CatalogoRepository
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
class CatalogoViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val productos = listOf(Datos.oraSi, Datos.hoja, Datos.horneo)
    fun cargado(): CatalogoViewModel {
        val repo = mockk<CatalogoRepository> { coEvery { productos() } returns Resultado.Exito(productos) }
        return CatalogoViewModel(repo).apply { cargar() }
    }

    "cargar trae los productos una sola vez" {
        val repo = mockk<CatalogoRepository> { coEvery { productos() } returns Resultado.Exito(productos) }
        val vm = CatalogoViewModel(repo)

        vm.cargar()
        vm.cargar()

        vm.estado.value.productos shouldBe productos
        vm.estado.value.categorias shouldBe listOf("Cremas", "Margarinas y mantecas")
        coVerify(exactly = 1) { repo.productos() }
    }

    "si falla muestra el error y se puede reintentar" {
        val repo = mockk<CatalogoRepository> {
            coEvery { productos() } returnsMany listOf(Resultado.Error("Sin conexión"), Resultado.Exito(productos))
        }
        val vm = CatalogoViewModel(repo)

        vm.cargar()
        vm.estado.value.error shouldBe "Sin conexión"

        vm.cargar()
        vm.estado.value.error shouldBe null
        vm.estado.value.productos.size shouldBe 3
    }

    "la búsqueda no distingue mayúsculas ni tildes y también busca por código" {
        val vm = cargado()

        vm.onTexto(" orasi ")
        vm.estado.value.filtrados shouldBe listOf(Datos.oraSi)

        vm.onTexto("mar-03")
        vm.estado.value.filtrados shouldBe listOf(Datos.horneo)
    }

    "los filtros de categoría y línea de negocio se combinan" {
        val vm = cargado()

        vm.filtrarCategoria("Margarinas y mantecas")
        vm.estado.value.filtrados shouldBe listOf(Datos.hoja, Datos.horneo)

        vm.filtrarLinea("FS")
        vm.estado.value.filtrados shouldBe listOf(Datos.hoja)

        vm.filtrarCategoria(null)
        vm.filtrarLinea("GE")
        vm.estado.value.filtrados shouldBe listOf(Datos.oraSi)
    }

    "los insumos de una receta siguen su orden y omiten códigos que no existen" {
        val vm = cargado()
        vm.estado.value.insumos(listOf("MAR-03", "XXX-99", "MAR-01")) shouldBe listOf(Datos.horneo, Datos.hoja)
    }

    "seleccionar guarda el producto de la ficha" {
        val vm = cargado()
        vm.seleccionar(Datos.hoja)
        vm.estado.value.seleccionado shouldBe Datos.hoja
    }

    "la foto propia se pide a ms-catalogo y el precio se muestra en pesos chilenos" {
        Datos.hoja.imagenUrl("http://10.0.2.2") shouldBe "http://10.0.2.2:8083/imagenes/MAR-01.jpg"
        Datos.oraSi.imagenUrl("http://10.0.2.2") shouldBe "https://img/cre.jpg"
        Datos.horneo.imagenUrl() shouldBe null
        formatoPesos(54990) shouldBe "$54.990"
    }
})
