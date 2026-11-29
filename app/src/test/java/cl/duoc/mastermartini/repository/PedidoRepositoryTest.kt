package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.data.model.CambiarEstado
import cl.duoc.mastermartini.data.model.DespachoSolicitud
import cl.duoc.mastermartini.data.model.Documento
import cl.duoc.mastermartini.data.model.Entrega
import cl.duoc.mastermartini.data.model.EstadoPedido
import cl.duoc.mastermartini.data.model.Pedido
import cl.duoc.mastermartini.data.model.PedidoSolicitud
import cl.duoc.mastermartini.data.model.ReporteVentas
import cl.duoc.mastermartini.data.remote.PedidosApi
import cl.duoc.mastermartini.data.remote.UsuariosApi
import com.google.gson.Gson
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import java.time.LocalDate

class PedidoRepositoryTest : StringSpec({

    val pedido = Pedido(7, 2, entrega = Entrega.RETIRO, documento = Documento.BOLETA, estado = EstadoPedido.PENDIENTE, total = 1000, fecha = "2026-11-30T10:00:00")
    val solicitud = PedidoSolicitud(emptyList(), Entrega.RETIRO, null, null, null, Documento.BOLETA, null)
    val reporte = ReporteVentas("2026-11-01", "2026-11-30", 1000, 1, 1000)

    "cada operación llama a su endpoint de ms-pedidos" {
        val api = mockk<PedidosApi> {
            coEvery { crear(solicitud) } returns pedido
            coEvery { mios() } returns listOf(pedido)
            coEvery { cancelar(7) } returns pedido
            coEvery { listar(EstadoPedido.PENDIENTE) } returns listOf(pedido)
            coEvery { cambiarEstado(7, CambiarEstado(EstadoPedido.CONFIRMADO)) } returns pedido
            coEvery { reporte("2026-11-01", "2026-11-30") } returns reporte
        }
        val repo = PedidoRepository(api)

        repo.crear(solicitud) shouldBe Resultado.Exito(pedido)
        repo.mios() shouldBe Resultado.Exito(listOf(pedido))
        repo.cancelar(7) shouldBe Resultado.Exito(pedido)
        repo.listar(EstadoPedido.PENDIENTE) shouldBe Resultado.Exito(listOf(pedido))
        repo.cambiarEstado(7, EstadoPedido.CONFIRMADO) shouldBe Resultado.Exito(pedido)
        repo.reporte(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30)) shouldBe Resultado.Exito(reporte)
    }

    "la dirección de despacho se guarda en ms-usuarios" {
        val datos = DespachoSolicitud("Av. Matta 123", "Santiago", "Metropolitana")
        val api = mockk<UsuariosApi> { coEvery { guardarDespacho(datos) } returns Datos.ana.copy(direccion = "Av. Matta 123") }
        (CuentaRepository(api).guardarDespacho(datos) as Resultado.Exito).valor.direccion shouldBe "Av. Matta 123"
    }

    "Gson lee el reporte con los estados como claves del mapa" {
        val json = """{"desde":"2026-11-01","hasta":"2026-11-30","totalVendido":1000,"cantidadPedidos":1,"ticketPromedio":1000,
            "porEstado":{"PENDIENTE":1,"CANCELADO":0},"topProductos":[{"codigo":"MAR-01","nombre":"Hoja","unidades":2,"monto":1000}],
            "porLinea":{"PP":1000},"porTipoNegocio":{"Pastelería":1000}}"""
        val r = Gson().fromJson(json, ReporteVentas::class.java)
        r.porEstado[EstadoPedido.PENDIENTE] shouldBe 1L
        r.topProductos.single().unidades shouldBe 2L
        r.porLinea["PP"] shouldBe 1000L
    }
})
