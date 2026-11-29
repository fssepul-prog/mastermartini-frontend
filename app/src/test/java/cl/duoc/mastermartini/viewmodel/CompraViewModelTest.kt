package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.data.model.Cuenta
import cl.duoc.mastermartini.data.model.DespachoSolicitud
import cl.duoc.mastermartini.data.model.Documento
import cl.duoc.mastermartini.data.model.Entrega
import cl.duoc.mastermartini.data.model.EstadoPedido
import cl.duoc.mastermartini.data.model.ItemCarro
import cl.duoc.mastermartini.data.model.ItemSolicitud
import cl.duoc.mastermartini.data.model.Pedido
import cl.duoc.mastermartini.data.model.PedidoSolicitud
import cl.duoc.mastermartini.repository.CarroRepository
import cl.duoc.mastermartini.repository.CuentaRepository
import cl.duoc.mastermartini.repository.PedidoRepository
import cl.duoc.mastermartini.repository.Resultado
import cl.duoc.mastermartini.repository.SesionRepository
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
class CompraViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val items = listOf(ItemCarro("MAR-01", "Gran Master Hoja", "20 x 1 kg", 95990, null, 2))
    val pedido = Pedido(7, 2, entrega = Entrega.RETIRO, documento = Documento.BOLETA, estado = EstadoPedido.PENDIENTE, total = 191980, fecha = "2026-11-30T13:05:00")
    val conDireccion = Datos.ana.copy(direccion = "Av. Matta 123", comuna = "Santiago", region = "Metropolitana")

    fun sesiones(cuenta: Cuenta = Datos.ana) = mockk<SesionRepository>(relaxed = true) {
        coEvery { actual() } returns Datos.sesionAna.copy(cuenta = cuenta)
    }

    "valida la dirección solo para despacho y la razón social solo para factura" {
        validarCompra(CompraUiState(direccion = "Av", region = "Narnia")) shouldBe mapOf(
            "direccion" to "Ingresa la calle y el número, ej: Av. Matta 123",
            "comuna" to "Ingresa la comuna",
            "region" to "Elige la región",
        )
        validarCompra(CompraUiState(entrega = Entrega.RETIRO, documento = Documento.FACTURA)) shouldBe
            mapOf("razonSocial" to "Ingresa la razón social de tu empresa")
        validarCompra(CompraUiState(entrega = Entrega.RETIRO)) shouldBe emptyMap()
    }

    "al abrir completa la dirección guardada en la cuenta" {
        val vm = CompraViewModel(mockk(), mockk(), sesiones(conDireccion), mockk())

        vm.iniciar()

        vm.formulario.value.direccion shouldBe "Av. Matta 123"
        vm.formulario.value.region shouldBe "Metropolitana"
    }

    "un formulario incompleto o un carro vacío no llama al servidor; los errores se corrigen al escribir" {
        val pedidos = mockk<PedidoRepository>()
        val vm = CompraViewModel(pedidos, mockk(), sesiones(), mockk())

        vm.onEntrega(Entrega.RETIRO)
        vm.confirmar(emptyList()) { }
        vm.formulario.value.errores shouldBe mapOf("general" to "Tu carro está vacío")

        vm.onEntrega(Entrega.DESPACHO)
        vm.confirmar(items) { }
        vm.onDireccion("Av. Matta 123")
        vm.formulario.value.errores.containsKey("direccion") shouldBe false
        coVerify(exactly = 0) { pedidos.crear(any()) }
    }

    "con despacho guarda la dirección nueva, crea el pedido y vacía el carro" {
        val cuentas = mockk<CuentaRepository> { coEvery { guardarDespacho(DespachoSolicitud("Av. Matta 123", "Santiago", "Metropolitana")) } returns Resultado.Exito(conDireccion) }
        val pedidos = mockk<PedidoRepository> {
            coEvery { crear(PedidoSolicitud(listOf(ItemSolicitud("MAR-01", 2)), Entrega.DESPACHO, "Av. Matta 123", "Santiago", "Metropolitana", Documento.FACTURA, "Ana SpA")) } returns Resultado.Exito(pedido)
        }
        val carro = mockk<CarroRepository>(relaxed = true)
        val sesiones = sesiones()
        val vm = CompraViewModel(pedidos, cuentas, sesiones, carro)
        var listo: Pedido? = null

        vm.onDireccion(" Av. Matta 123 ")
        vm.onComuna("Santiago")
        vm.onRegion("Metropolitana")
        vm.onDocumento(Documento.FACTURA)
        vm.onRazonSocial("Ana SpA")
        vm.confirmar(items) { listo = it }

        listo shouldBe pedido
        coVerify { sesiones.actualizarCuenta(conDireccion) }
        coVerify { carro.guardar(emptyList()) }
        vm.misPedidos.value.pedidos shouldBe listOf(pedido)
        vm.formulario.value.enviando shouldBe false
    }

    "con retiro y la misma dirección no vuelve a guardarla; un error del servidor se muestra" {
        val cuentas = mockk<CuentaRepository>()
        val pedidos = mockk<PedidoRepository> {
            coEvery { crear(match { it.entrega == Entrega.RETIRO && it.direccion == null && it.razonSocial == null }) } returns
                Resultado.Error("El producto MAR-01 ya no está en el catálogo. Quítalo del carro.", 422)
        }
        val vm = CompraViewModel(pedidos, cuentas, sesiones(conDireccion), mockk())

        vm.onEntrega(Entrega.RETIRO)
        vm.confirmar(items) { }

        vm.formulario.value.errores shouldBe mapOf("general" to "El producto MAR-01 ya no está en el catálogo. Quítalo del carro.")
        coVerify(exactly = 0) { cuentas.guardarDespacho(any()) }
    }

    "si no se puede guardar la dirección muestra el error por campo y no crea el pedido" {
        val cuentas = mockk<CuentaRepository> { coEvery { guardarDespacho(any()) } returns Resultado.Error("Revisa los datos", 400, mapOf("comuna" to "Máximo 60 caracteres")) }
        val pedidos = mockk<PedidoRepository>()
        val vm = CompraViewModel(pedidos, cuentas, sesiones(), mockk())

        vm.onDireccion("Av. Matta 123")
        vm.onComuna("Santiago")
        vm.onRegion("Metropolitana")
        vm.confirmar(items) { }

        vm.formulario.value.errores shouldBe mapOf("comuna" to "Máximo 60 caracteres")
        coVerify(exactly = 0) { pedidos.crear(any()) }
    }

    "carga los pedidos del cliente y cancela uno pendiente" {
        val cancelado = pedido.copy(estado = EstadoPedido.CANCELADO)
        val pedidos = mockk<PedidoRepository> {
            coEvery { mios() } returnsMany listOf(Resultado.Exito(listOf(pedido)), Resultado.Error("Sin conexión"))
            coEvery { cancelar(7) } returnsMany listOf(Resultado.Exito(cancelado), Resultado.Error("Solo puedes cancelar un pedido pendiente"))
        }
        val vm = CompraViewModel(pedidos, mockk(), sesiones(), mockk())

        vm.cargarMisPedidos()
        vm.misPedidos.value.pedidos shouldBe listOf(pedido)

        vm.cancelar(pedido)
        vm.misPedidos.value.pedidos.single().estado shouldBe EstadoPedido.CANCELADO
        vm.misPedidos.value.mensaje shouldBe "Pedido N° 7 cancelado"

        vm.cancelar(pedido)
        vm.misPedidos.value.mensaje shouldBe "Solo puedes cancelar un pedido pendiente"

        vm.cargarMisPedidos()
        vm.misPedidos.value.mensaje shouldBe "Sin conexión"
        vm.ocultarMensaje()
        vm.misPedidos.value.mensaje shouldBe null
        pedido.fechaCorta shouldBe "30-11-2026 13:05"
    }
})
