package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.data.model.Documento
import cl.duoc.mastermartini.data.model.Entrega
import cl.duoc.mastermartini.data.model.EstadoPedido
import cl.duoc.mastermartini.data.model.Pedido
import cl.duoc.mastermartini.data.model.ReporteVentas
import cl.duoc.mastermartini.repository.PedidoRepository
import cl.duoc.mastermartini.repository.Resultado
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class VentasViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val hoy = LocalDate.of(2026, 11, 30)
    fun pedido(id: Long, estado: EstadoPedido, entrega: Entrega = Entrega.DESPACHO) =
        Pedido(id, 2, "Ana", entrega = entrega, documento = Documento.BOLETA, estado = estado, total = 1000, fecha = "2026-11-30T10:00:00")
    val reporte = ReporteVentas("2026-11-01", "2026-11-30", 1000, 1, 1000)

    "los botones siguen las mismas reglas de estado que el servidor" {
        siguientesEstados(pedido(1, EstadoPedido.PENDIENTE)) shouldBe listOf(EstadoPedido.CONFIRMADO, EstadoPedido.CANCELADO)
        siguientesEstados(pedido(1, EstadoPedido.CONFIRMADO)) shouldBe listOf(EstadoPedido.DESPACHADO, EstadoPedido.CANCELADO)
        siguientesEstados(pedido(1, EstadoPedido.CONFIRMADO, Entrega.RETIRO)) shouldBe listOf(EstadoPedido.LISTO_RETIRO, EstadoPedido.CANCELADO)
        siguientesEstados(pedido(1, EstadoPedido.LISTO_RETIRO)) shouldBe listOf(EstadoPedido.ENTREGADO)
        siguientesEstados(pedido(1, EstadoPedido.ENTREGADO)) shouldBe emptyList()
    }

    "carga los pedidos y filtra por estado" {
        val repo = mockk<PedidoRepository> {
            coEvery { listar(null) } returns Resultado.Exito(listOf(pedido(1, EstadoPedido.PENDIENTE), pedido(2, EstadoPedido.ENTREGADO)))
            coEvery { listar(EstadoPedido.PENDIENTE) } returns Resultado.Exito(listOf(pedido(1, EstadoPedido.PENDIENTE)))
            coEvery { listar(EstadoPedido.CANCELADO) } returns Resultado.Error("Sin conexión")
        }
        val vm = VentasViewModel(repo) { hoy }

        vm.cargar()
        vm.estado.value.pedidos.size shouldBe 2

        vm.filtrar(EstadoPedido.PENDIENTE)
        vm.estado.value.pedidos.map { it.id } shouldBe listOf(1L)

        vm.filtrar(EstadoPedido.CANCELADO)
        vm.estado.value.mensaje shouldBe "Sin conexión"
        vm.ocultarMensaje()
        vm.estado.value.mensaje shouldBe null
    }

    "cambiar el estado actualiza el detalle y saca el pedido si ya no cumple el filtro" {
        val confirmado = pedido(1, EstadoPedido.CONFIRMADO)
        val repo = mockk<PedidoRepository> {
            coEvery { listar(EstadoPedido.PENDIENTE) } returns Resultado.Exito(listOf(pedido(1, EstadoPedido.PENDIENTE)))
            coEvery { cambiarEstado(1, EstadoPedido.CONFIRMADO) } returns Resultado.Exito(confirmado)
            coEvery { cambiarEstado(1, EstadoPedido.ENTREGADO) } returns Resultado.Error("Un pedido confirmado no puede pasar a entregado")
        }
        val vm = VentasViewModel(repo) { hoy }
        vm.filtrar(EstadoPedido.PENDIENTE)
        vm.seleccionar(vm.estado.value.pedidos.single())

        vm.cambiarEstado(vm.estado.value.seleccionado!!, EstadoPedido.CONFIRMADO)

        vm.estado.value.seleccionado shouldBe confirmado
        vm.estado.value.pedidos shouldBe emptyList()
        vm.estado.value.mensaje shouldBe "Pedido N° 1: confirmado"

        vm.cambiarEstado(confirmado, EstadoPedido.ENTREGADO)
        vm.estado.value.mensaje shouldBe "Un pedido confirmado no puede pasar a entregado"
    }

    "el reporte usa los últimos 30 días por defecto y 7 días con la semana" {
        val repo = mockk<PedidoRepository> {
            coEvery { reporte(LocalDate.of(2026, 11, 1), hoy) } returns Resultado.Exito(reporte)
            coEvery { reporte(LocalDate.of(2026, 11, 24), hoy) } returns Resultado.Exito(reporte.copy(totalVendido = 500))
        }
        val vm = VentasViewModel(repo) { hoy }

        vm.cargarReporte()
        vm.reportes.value.reporte shouldBe reporte
        vm.reportes.value.desde shouldBe LocalDate.of(2026, 11, 1)

        vm.elegirPeriodo(Periodo.SEMANA)
        vm.reportes.value.reporte?.totalVendido shouldBe 500
        vm.reportes.value.periodo shouldBe Periodo.SEMANA
    }

    "un rango de fechas válido pide ese período; uno invertido avisa sin llamar al servidor" {
        val repo = mockk<PedidoRepository> {
            coEvery { reporte(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)) } returns Resultado.Error("No tienes permiso", 403)
        }
        val vm = VentasViewModel(repo) { hoy }

        vm.elegirPeriodo(Periodo.RANGO)
        vm.reportes.value.periodo shouldBe Periodo.RANGO

        vm.elegirRango(LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 1))
        vm.reportes.value.error shouldBe "La fecha de inicio debe ser anterior a la de término"

        vm.elegirRango(LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31))
        vm.reportes.value.error shouldBe "No tienes permiso"
        coVerify(exactly = 1) { repo.reporte(any(), any()) }
    }
})
