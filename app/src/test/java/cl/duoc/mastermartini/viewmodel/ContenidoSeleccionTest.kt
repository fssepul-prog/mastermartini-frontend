package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.model.TipoContenido
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe

class ContenidoSeleccionTest : StringSpec({

    "seleccionar guarda el contenido abierto y null lo cierra" {
        val vm = ContenidoViewModel()
        val primero = vm.estado.value.lista.first()

        vm.seleccionar(primero)
        vm.estado.value.seleccionado shouldBe primero

        vm.seleccionar(null)
        vm.estado.value.seleccionado shouldBe null
    }

    "el destacado de Inicio es un curso y las recetas recientes son solo recetas" {
        val vm = ContenidoViewModel()

        vm.destacado.tipo shouldBe TipoContenido.Curso
        vm.recetasRecientes.shouldNotBeEmpty()
        vm.recetasRecientes.all { it.tipo == TipoContenido.Receta } shouldBe true
        vm.lineasDeNegocio.shouldNotBeEmpty()
    }
})
