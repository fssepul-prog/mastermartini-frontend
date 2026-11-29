package cl.duoc.mastermartini.data.model

import cl.duoc.mastermartini.BuildConfig
import cl.duoc.mastermartini.data.remote.Microservicio
import java.text.NumberFormat
import java.util.Locale

// Producto de ms-catalogo. El precio es referencial y corresponde al formato completo (ej. la caja de 12 x 1 L).
data class Producto(
    val codigo: String,
    val nombre: String,
    val categoria: String,
    val formato: String,
    val sellos: List<String> = emptyList(),
    val lineas: List<String> = emptyList(),
    val imagen: String? = null,
    val precio: Int = 0,
    val credito: String? = null,
) {
    // Las fotos recortadas del catálogo las sirve ms-catalogo; el resto son enlaces completos.
    fun imagenUrl(servidor: String = BuildConfig.API_URL): String? =
        imagen?.let { if (it.startsWith("/")) "$servidor:${Microservicio.Catalogo.puerto}$it" else it }
}

data class Categoria(val nombre: String, val cantidad: Int)

// Lo que envía el administrador al crear o editar un producto.
data class ProductoSolicitud(
    val codigo: String,
    val nombre: String,
    val categoria: String,
    val formato: String,
    val sellos: List<String>,
    val lineas: List<String>,
    val imagen: String?,
    val precio: Int,
    val credito: String?,
)

// Producto guardado en el carro del teléfono, con el precio del momento en que se agregó.
data class ItemCarro(
    val codigo: String,
    val nombre: String,
    val formato: String,
    val precio: Int,
    val imagen: String?,
    val cantidad: Int,
) {
    val subtotal get() = precio * cantidad
}

val lineasDeNegocio = linkedMapOf("PP" to "Panadería y Pastelería", "GE" to "Gelatería", "FS" to "Food Service", "RT" to "Retail")
val sellosDisponibles = listOf("Plant Based", "Vegano", "Origen vegetal", "Nuevo")

private val pesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"))

// 54990 → "$54.990"
fun formatoPesos(valor: Int): String = "$" + pesos.format(valor)
