package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.R
import cl.duoc.mastermartini.data.model.ContenidoDto
import cl.duoc.mastermartini.data.model.Destacar
import cl.duoc.mastermartini.data.model.IngredienteDto
import cl.duoc.mastermartini.data.model.ModuloDto
import cl.duoc.mastermartini.data.model.RecetaDto
import cl.duoc.mastermartini.data.model.VideoDto
import cl.duoc.mastermartini.data.model.Visitas
import cl.duoc.mastermartini.data.remote.ContenidosApi
import cl.duoc.mastermartini.model.CategoriaPreparacion
import cl.duoc.mastermartini.model.Ingrediente
import cl.duoc.mastermartini.model.TipoContenido
import cl.duoc.mastermartini.model.VideoReferencia
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException

class ContenidoRepositoryTest : StringSpec({

    val receta = ContenidoDto(
        1, "RECETA", "Bollería", "PP", "Croissant casero", "19 min", "Masa de hojaldre", "receta_croissant",
        VideoDto("Croissant paso a paso", "abc"),
        RecetaDto(listOf(IngredienteDto("Harina", "285 g")), listOf("Rodillo"), null),
        listOf("MAR-01", "MAR-03"), destacado = true, visitas = 7,
    )
    val curso = ContenidoDto(
        3, "CURSO", "Pastelería", "PP", "Vitrina", "6 módulos", "Bases", "sin_foto",
        modulos = listOf(ModuloDto("Bizcochuelo", "13 min", VideoDto("Bizcochuelo", "xyz"), null, listOf("PRE-01"))),
    )

    "convierte el contenido del servidor al modelo de la app" {
        val c = contenidoDesde(receta)!!

        c.tipo shouldBe TipoContenido.Receta
        c.categoria shouldBe CategoriaPreparacion.Bolleria
        c.imagen shouldBe R.drawable.receta_croissant
        c.video shouldBe VideoReferencia("Croissant paso a paso", "abc")
        c.receta?.ingredientes shouldBe listOf(Ingrediente("Harina", "285 g"))
        c.receta?.implementos shouldBe listOf("Rodillo")
        c.receta?.resumen shouldBe emptyList()
        c.insumos shouldBe listOf("MAR-01", "MAR-03")
        c.destacado shouldBe true
        c.visitas shouldBe 7
    }

    "un curso trae sus módulos con los insumos de cada uno; una imagen desconocida queda sin foto" {
        val c = contenidoDesde(curso)!!

        c.imagen shouldBe null
        c.receta shouldBe null
        c.insumos shouldBe emptyList()
        c.modulos.single().insumos shouldBe listOf("PRE-01")
        c.modulos.single().video shouldBe VideoReferencia("Bizcochuelo", "xyz")
    }

    "un tipo o una categoría que la app no conoce se omite" {
        contenidoDesde(receta.copy(tipo = "PODCAST")) shouldBe null
        contenidoDesde(receta.copy(categoria = "Cocteles")) shouldBe null
    }

    "lista los contenidos válidos, registra visitas y destaca" {
        val api = mockk<ContenidosApi> {
            coEvery { contenidos() } returns listOf(receta, receta.copy(id = 9, tipo = "PODCAST"))
            coEvery { registrarVisita(1) } returns Visitas(8)
            coEvery { destacar(1, Destacar(false)) } returns receta.copy(destacado = false)
        }
        val repo = ContenidoRepository(api)

        (repo.contenidos() as Resultado.Exito).valor.map { it.id } shouldBe listOf(1L)
        repo.registrarVisita(1) shouldBe Resultado.Exito(8L)
        repo.destacar(1, false) shouldBe Resultado.Exito(false)
    }

    "sin conexión devuelve el mensaje para la pantalla" {
        val api = mockk<ContenidosApi> { coEvery { contenidos() } throws IOException() }
        ContenidoRepository(api).contenidos() shouldBe Resultado.Error(SIN_CONEXION)
    }
})
