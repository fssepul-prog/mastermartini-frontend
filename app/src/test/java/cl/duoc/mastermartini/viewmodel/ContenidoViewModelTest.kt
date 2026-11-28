package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.model.CategoriaPreparacion
import cl.duoc.mastermartini.model.TipoContenido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContenidoViewModelTest {
    @Test
    fun filtrarMuestraSoloElTipoElegidoYTodosLoRestaura() {
        val vm = ContenidoViewModel()
        val total = vm.estado.value.lista.size

        vm.filtrar(TipoContenido.Video)
        assertTrue(vm.estado.value.lista.all { it.tipo == TipoContenido.Video })
        assertEquals(2, vm.estado.value.lista.size)

        vm.filtrar(null)
        assertEquals(total, vm.estado.value.lista.size)
    }

    @Test
    fun losFiltrosDeTipoYPreparacionSeCombinan() {
        val vm = ContenidoViewModel()

        vm.filtrarCategoria(CategoriaPreparacion.Bolleria)
        assertEquals(listOf(1), vm.estado.value.lista.map { it.id })

        vm.filtrar(TipoContenido.Curso)
        assertTrue(vm.estado.value.lista.isEmpty())

        vm.filtrarCategoria(null)
        assertEquals(listOf(3), vm.estado.value.lista.map { it.id })
    }
}
