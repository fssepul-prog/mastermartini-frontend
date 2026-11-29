package cl.duoc.mastermartini.data.model

// Pedidos de ms-pedidos (puerto 8084). Los nombres de los enum son los mismos que usa el servidor.
enum class EstadoPedido(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    CONFIRMADO("Confirmado"),
    DESPACHADO("Despachado"),
    LISTO_RETIRO("Listo para retiro"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado"),
}

enum class Entrega(val etiqueta: String) { DESPACHO("Despacho a domicilio"), RETIRO("Retiro en sucursal") }

enum class Documento(val etiqueta: String) { BOLETA("Boleta"), FACTURA("Factura") }

data class ItemPedido(
    val codigo: String,
    val nombre: String,
    val formato: String,
    val linea: String? = null,
    val precio: Int,
    val cantidad: Int,
) {
    val subtotal get() = precio.toLong() * cantidad
}

data class Pedido(
    val id: Long,
    val usuarioId: Long,
    val clienteNombre: String? = null,
    val clienteCorreo: String? = null,
    val clienteTelefono: String? = null,
    val rutEmpresa: String? = null,
    val tipoNegocio: String? = null,
    val entrega: Entrega,
    val direccion: String? = null,
    val comuna: String? = null,
    val region: String? = null,
    val documento: Documento,
    val razonSocial: String? = null,
    val estado: EstadoPedido,
    val items: List<ItemPedido> = emptyList(),
    val total: Long,
    val fecha: String,
) {
    // "2026-11-30T13:05:00" → "30-11-2026 13:05"
    val fechaCorta get() = fecha.take(16).split("T").let { (d, h) -> d.split("-").reversed().joinToString("-") + " " + h }
}

// El teléfono solo envía códigos y cantidades: el precio lo pone el servidor desde el catálogo.
data class ItemSolicitud(val codigo: String, val cantidad: Int)

data class PedidoSolicitud(
    val items: List<ItemSolicitud>,
    val entrega: Entrega,
    val direccion: String?,
    val comuna: String?,
    val region: String?,
    val documento: Documento,
    val razonSocial: String?,
)

data class CambiarEstado(val estado: EstadoPedido)

data class ProductoVendido(val codigo: String, val nombre: String, val unidades: Long, val monto: Long)

data class ReporteVentas(
    val desde: String,
    val hasta: String,
    val totalVendido: Long,
    val cantidadPedidos: Long,
    val ticketPromedio: Long,
    val porEstado: Map<EstadoPedido, Long> = emptyMap(),
    val topProductos: List<ProductoVendido> = emptyList(),
    val porLinea: Map<String, Long> = emptyMap(),
    val porTipoNegocio: Map<String, Long> = emptyMap(),
)

val regionesDeChile = listOf(
    "Arica y Parinacota", "Tarapacá", "Antofagasta", "Atacama", "Coquimbo", "Valparaíso", "Metropolitana",
    "O'Higgins", "Maule", "Ñuble", "Biobío", "La Araucanía", "Los Ríos", "Los Lagos", "Aysén", "Magallanes",
)
