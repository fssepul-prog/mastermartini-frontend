package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.data.model.PostreDetalleRespuesta
import cl.duoc.mastermartini.data.model.PostreResumen
import cl.duoc.mastermartini.data.model.PostresRespuesta
import cl.duoc.mastermartini.data.model.paisEnEspanol
import cl.duoc.mastermartini.data.model.postreDesde
import cl.duoc.mastermartini.data.remote.MealDbApi
import cl.duoc.mastermartini.model.Ingrediente
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import java.io.IOException

class PostresRepositoryTest : StringSpec({

    val tarta = PostreResumen("52768", "Apple Frangipan Tart", "https://img/tarta.jpg", "United Kingdom")
    val alfajores = PostreResumen("53121", "Alfajores", "https://img/alfajores.jpg", "Argentina")
    val detalle = mapOf(
        "idMeal" to "52768",
        "strMeal" to "Apple Frangipan Tart",
        "strMealThumb" to "https://img/tarta.jpg",
        "strCountry" to "United Kingdom",
        "strInstructions" to "Preheat the oven.\r\n\r\nBake for 20 minutes.",
        "strYoutube" to "https://www.youtube.com/watch?v=rp8Slv4INLk",
        "strIngredient1" to "butter", "strMeasure1" to "75g",
        "strIngredient2" to " eggs ", "strMeasure2" to "2",
        "strIngredient3" to "", "strMeasure3" to " ",
        "strIngredient4" to null,
    )

    "trae los postres ordenados por nombre" {
        val api = mockk<MealDbApi> { coEvery { porCategoria("Dessert") } returns PostresRespuesta(listOf(tarta, alfajores)) }
        PostresRepository(api).postres() shouldBe Resultado.Exito(listOf(alfajores, tarta))
    }

    "si la API no trae postres devuelve una lista vacía" {
        val api = mockk<MealDbApi> { coEvery { porCategoria("Dessert") } returns PostresRespuesta(null) }
        PostresRepository(api).postres() shouldBe Resultado.Exito(emptyList())
    }

    "sin internet devuelve el mensaje de conexión" {
        val api = mockk<MealDbApi> { coEvery { porCategoria(any()) } throws IOException() }
        PostresRepository(api).postres() shouldBe Resultado.Error(SIN_CONEXION)
    }

    "el detalle junta los ingredientes, los pasos y el video" {
        val api = mockk<MealDbApi> { coEvery { detalle("52768") } returns PostreDetalleRespuesta(listOf(detalle)) }
        val postre = (PostresRepository(api).detalle("52768") as Resultado.Exito).valor

        postre.nombre shouldBe "Apple Frangipan Tart"
        postre.pais shouldBe "Reino Unido"
        postre.ingredientes shouldBe listOf(Ingrediente("butter", "75g"), Ingrediente("eggs", "2"))
        postre.pasos shouldBe listOf("Preheat the oven.", "Bake for 20 minutes.")
        postre.videoId shouldBe "rp8Slv4INLk"
    }

    "un postre que no existe muestra un aviso" {
        val api = mockk<MealDbApi> { coEvery { detalle("0") } returns PostreDetalleRespuesta(null) }
        PostresRepository(api).detalle("0") shouldBe Resultado.Error("No encontramos ese postre.")
    }

    "un error de la API en el detalle se devuelve tal cual" {
        val api = mockk<MealDbApi> { coEvery { detalle(any()) } throws IOException() }
        PostresRepository(api).detalle("1") shouldBe Resultado.Error(SIN_CONEXION)
    }

    "sin video ni datos opcionales el postre igual se arma" {
        val postre = postreDesde(mapOf("idMeal" to "1", "strMeal" to "Pavlova", "strYoutube" to ""))
        postre.videoId shouldBe null
        postre.pais shouldBe null
        postre.ingredientes shouldBe emptyList()
    }

    "traduce el país al español y deja igual el que no reconoce" {
        paisEnEspanol("Norway") shouldBe "Noruega"
        paisEnEspanol("Narnia") shouldBe "Narnia"
        paisEnEspanol(" ") shouldBe null
        tarta.pais shouldBe "Reino Unido"
        tarta.miniatura shouldBe "https://img/tarta.jpg/small"
    }
})
