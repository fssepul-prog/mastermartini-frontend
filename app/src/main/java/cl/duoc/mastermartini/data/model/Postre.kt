package cl.duoc.mastermartini.data.model

import cl.duoc.mastermartini.model.Ingrediente
import java.util.Locale

// Respuestas de TheMealDB (API externa). Los nombres de los campos son los que usa la API.
data class PostresRespuesta(val meals: List<PostreResumen>?)

data class PostreResumen(val idMeal: String, val strMeal: String, val strMealThumb: String, val strCountry: String?) {
    val pais get() = paisEnEspanol(strCountry)
    val miniatura get() = "$strMealThumb/small" // TheMealDB entrega una versión liviana con este sufijo
}

// El detalle trae los ingredientes en 20 campos sueltos (strIngredient1..20), por eso se lee como mapa.
data class PostreDetalleRespuesta(val meals: List<Map<String, String?>>?)

// Postre listo para mostrar. El contenido viene en inglés, tal como lo entrega la API.
data class Postre(
    val id: String,
    val nombre: String,
    val imagen: String,
    val pais: String?,
    val pasos: List<String>,
    val ingredientes: List<Ingrediente>,
    val videoId: String?,
)

fun postreDesde(m: Map<String, String?>) = Postre(
    id = m["idMeal"].orEmpty(),
    nombre = m["strMeal"].orEmpty(),
    imagen = m["strMealThumb"].orEmpty(),
    pais = paisEnEspanol(m["strCountry"]),
    pasos = m["strInstructions"].orEmpty().lines().map(String::trim).filter(String::isNotEmpty),
    ingredientes = (1..20).mapNotNull { i ->
        m["strIngredient$i"]?.trim()?.takeIf(String::isNotEmpty)?.let { Ingrediente(it, m["strMeasure$i"].orEmpty().trim()) }
    },
    videoId = m["strYoutube"]?.substringAfter("v=", "")?.takeIf(String::isNotEmpty),
)

// "United Kingdom" → "Reino Unido", usando los nombres de países que ya trae Java. Si no lo reconoce, lo deja igual.
fun paisEnEspanol(pais: String?): String? = pais?.takeIf(String::isNotBlank)?.let { nombre ->
    Locale.getISOCountries().map { Locale("", it) }
        .firstOrNull { it.getDisplayCountry(Locale.ENGLISH).equals(nombre, ignoreCase = true) }
        ?.getDisplayCountry(Locale("es")) ?: nombre
}
