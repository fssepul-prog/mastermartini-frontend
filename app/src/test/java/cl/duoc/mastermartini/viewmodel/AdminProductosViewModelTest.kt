package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.data.model.ProductoSolicitud
import cl.duoc.mastermartini.repository.CatalogoRepository
import cl.duoc.mastermartini.repository.Resultado
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.maps.shouldNotContainKey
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
class AdminProductosViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val nuevo = Datos.oraSi.copy(codigo = "CRE-17", imagen = null)

    fun llenar(vm: AdminProductosViewModel) = vm.apply {
        onCodigo("cre-17")
        onNombre("OraSì Crema Vegetal")
        onCategoria("Cremas")
        onFormato("12 x 1 L")
        onPrecio("54.990")
        onLinea("PP")
        onSello("Vegano")
    }

    "valida el formulario con las mismas reglas del servidor" {
        val errores = validarProducto(ProductoFormUiState(codigo = "CRE17", nombre = "Or", formato = "1 caja", precio = "50"))

        errores["codigo"] shouldBe "Usa 3 letras, guion y número, ej: CRE-17"
        errores["nombre"] shouldBe "Ingresa el nombre del producto"
        errores["categoria"] shouldBe "Elige la categoría"
        errores["formato"] shouldBe "Usa cantidad x medida, ej: 12 x 1 L"
        errores["precio"] shouldBe "El precio mínimo es $100"
        errores["lineas"] shouldBe "Elige al menos una línea de negocio"
        validarProducto(ProductoFormUiState(nombre = "x".repeat(101)))["nombre"] shouldBe "Máximo 100 caracteres"
    }

    "la foto debe ser JPG o PNG y pesar hasta 2 MB" {
        errorFoto(null) shouldBe emptyMap()
        errorFoto(FotoElegida(ByteArray(10), "image/png")) shouldBe emptyMap()
        errorFoto(FotoElegida(ByteArray(10), "image/gif")) shouldBe mapOf("foto" to "Sube una imagen JPG o PNG")
        errorFoto(FotoElegida(ByteArray(PESO_MAXIMO_FOTO + 1), "image/jpeg")) shouldBe mapOf("foto" to "La imagen debe pesar menos de 2 MB")
    }

    "un formulario con errores no llama al servidor y los errores se corrigen al escribir" {
        val repo = mockk<CatalogoRepository>()
        val vm = AdminProductosViewModel(repo)

        vm.guardar { }
        vm.formulario.value.errores shouldContainKey "codigo"

        vm.onCodigo("cre-17")
        vm.formulario.value.codigo shouldBe "CRE-17"
        vm.formulario.value.errores shouldNotContainKey "codigo"
        coVerify(exactly = 0) { repo.crear(any()) }
    }

    "crear un producto con foto lo guarda, sube la foto y lo agrega a la lista" {
        val solicitud = ProductoSolicitud("CRE-17", "OraSì Crema Vegetal", "Cremas", "12 x 1 L", listOf("Vegano"), listOf("PP"), null, 54990, null)
        val conFoto = nuevo.copy(imagen = "/imagenes/CRE-17.png")
        val repo = mockk<CatalogoRepository> {
            coEvery { productos() } returns Resultado.Exito(listOf(Datos.hoja))
            coEvery { crear(solicitud) } returns Resultado.Exito(nuevo)
            coEvery { subirImagen("CRE-17", any(), "image/png") } returns Resultado.Exito(conFoto)
        }
        val vm = AdminProductosViewModel(repo).apply { cargar() }
        var guardado = false

        llenar(vm).onFoto(FotoElegida(ByteArray(5), "image/png"))
        vm.guardar { guardado = true }

        guardado shouldBe true
        vm.estado.value.productos shouldBe listOf(conFoto, Datos.hoja)
        vm.estado.value.mensaje shouldBe "Producto CRE-17 creado"
        vm.formulario.value shouldBe ProductoFormUiState()
    }

    "un código repetido se muestra en el campo código" {
        val repo = mockk<CatalogoRepository> { coEvery { crear(any()) } returns Resultado.Error("Ya existe un producto con el código CRE-17", 409) }
        val vm = llenar(AdminProductosViewModel(repo))

        vm.guardar { }

        vm.formulario.value.errores shouldBe mapOf("codigo" to "Ya existe un producto con el código CRE-17")
        vm.formulario.value.enviando shouldBe false
    }

    "otros errores del servidor se muestran por campo o como mensaje general" {
        val repo = mockk<CatalogoRepository> {
            coEvery { crear(any()) } returnsMany listOf(
                Resultado.Error("Datos inválidos", 400, mapOf("formato" to "Usa cantidad x medida")),
                Resultado.Error("No tienes permiso", 403),
            )
        }
        val vm = llenar(AdminProductosViewModel(repo))

        vm.guardar { }
        vm.formulario.value.errores shouldBe mapOf("formato" to "Usa cantidad x medida")

        vm.guardar { }
        vm.formulario.value.errores shouldBe mapOf("general" to "No tienes permiso")
    }

    "si el producto se guarda pero la foto no, sigue en el formulario como edición" {
        val repo = mockk<CatalogoRepository> {
            coEvery { crear(any()) } returns Resultado.Exito(nuevo)
            coEvery { subirImagen(any(), any(), any()) } returns Resultado.Error("No pudimos guardar la imagen. Intenta de nuevo.")
        }
        val vm = llenar(AdminProductosViewModel(repo)).apply { onFoto(FotoElegida(ByteArray(5), "image/jpeg")) }
        var guardado = false

        vm.guardar { guardado = true }

        guardado shouldBe false
        vm.formulario.value.original shouldBe nuevo
        vm.formulario.value.errores shouldBe mapOf("foto" to "No pudimos guardar la imagen. Intenta de nuevo.")
        vm.estado.value.productos shouldBe listOf(nuevo)
    }

    "editar carga los datos del producto y guarda los cambios sin perder su foto" {
        val editado = Datos.hoja.copy(precio = 99990)
        val repo = mockk<CatalogoRepository> {
            coEvery { productos() } returns Resultado.Exito(listOf(Datos.hoja, Datos.horneo))
            coEvery { actualizar(match { it.imagen == "/imagenes/MAR-01.jpg" && it.precio == 99990 }) } returns Resultado.Exito(editado)
        }
        val vm = AdminProductosViewModel(repo).apply { cargar() }

        vm.editar(Datos.hoja)
        vm.formulario.value.precio shouldBe "95990"
        vm.formulario.value.lineas shouldBe setOf("PP", "FS", "RT")
        vm.onSello("Origen vegetal")
        vm.formulario.value.sellos shouldBe emptySet()
        vm.onPrecio("99990")
        vm.guardar { }

        vm.estado.value.productos shouldBe listOf(editado, Datos.horneo)
        vm.estado.value.mensaje shouldBe "Producto MAR-01 actualizado"
    }

    "eliminar saca el producto; si falla muestra el mensaje" {
        val repo = mockk<CatalogoRepository> {
            coEvery { productos() } returns Resultado.Exito(listOf(Datos.hoja, Datos.horneo))
            coEvery { eliminar("MAR-01") } returns Resultado.Exito(Unit)
            coEvery { eliminar("MAR-03") } returns Resultado.Error("No tienes permiso")
        }
        val vm = AdminProductosViewModel(repo).apply { cargar() }

        vm.eliminar(Datos.hoja)
        vm.estado.value.productos shouldBe listOf(Datos.horneo)
        vm.estado.value.mensaje shouldBe "Producto MAR-01 eliminado"

        vm.eliminar(Datos.horneo)
        vm.estado.value.mensaje shouldBe "No tienes permiso"
        vm.ocultarMensaje()
        vm.estado.value.mensaje shouldBe null
    }

    "la búsqueda y las categorías salen de la lista cargada; un error de carga se avisa" {
        val repo = mockk<CatalogoRepository> {
            coEvery { productos() } returnsMany listOf(Resultado.Exito(listOf(Datos.oraSi, Datos.hoja)), Resultado.Error("Sin conexión"))
        }
        val vm = AdminProductosViewModel(repo).apply { cargar() }

        vm.onTexto("crema")
        vm.estado.value.filtrados shouldBe listOf(Datos.oraSi)
        vm.estado.value.categorias shouldBe listOf("Cremas", "Margarinas y mantecas")

        vm.cargar()
        vm.estado.value.mensaje shouldBe "Sin conexión"
        vm.nuevo()
        vm.formulario.value shouldBe ProductoFormUiState()
    }
})
