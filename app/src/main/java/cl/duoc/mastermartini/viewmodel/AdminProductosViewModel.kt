package cl.duoc.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.data.model.ProductoSolicitud
import cl.duoc.mastermartini.repository.CatalogoRepository
import cl.duoc.mastermartini.repository.Resultado
import cl.duoc.mastermartini.repository.SesionRepository
import cl.duoc.mastermartini.repository.dataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminProductosUiState(
    val productos: List<Producto> = emptyList(),
    val texto: String = "",
    val cargando: Boolean = false,
    val mensaje: String? = null,
) {
    val filtrados get() = productos.filter { sinTildes("${it.nombre} ${it.codigo}").contains(sinTildes(texto.trim())) }
    val categorias get() = productos.map { it.categoria }.distinct()
}

// Foto elegida en el teléfono: se sube después de guardar el producto.
class FotoElegida(val bytes: ByteArray, val tipo: String)

data class ProductoFormUiState(
    val original: Producto? = null, // null = producto nuevo
    val codigo: String = "",
    val nombre: String = "",
    val categoria: String = "",
    val formato: String = "",
    val precio: String = "",
    val sellos: Set<String> = emptySet(),
    val lineas: Set<String> = emptySet(),
    val foto: FotoElegida? = null,
    val errores: Map<String, String> = emptyMap(),
    val enviando: Boolean = false,
)

// Capa administrador: crear, editar y eliminar productos, y subir su foto.
class AdminProductosViewModel(private val repo: CatalogoRepository) : ViewModel() {

    private val _estado = MutableStateFlow(AdminProductosUiState())
    val estado: StateFlow<AdminProductosUiState> = _estado

    private val _formulario = MutableStateFlow(ProductoFormUiState())
    val formulario: StateFlow<ProductoFormUiState> = _formulario

    fun cargar() {
        _estado.update { it.copy(cargando = true) }
        viewModelScope.launch {
            when (val r = repo.productos()) {
                is Resultado.Exito -> _estado.update { it.copy(productos = r.valor, cargando = false) }
                is Resultado.Error -> _estado.update { it.copy(cargando = false, mensaje = r.mensaje) }
            }
        }
    }

    fun onTexto(v: String) = _estado.update { it.copy(texto = v) }
    fun ocultarMensaje() = _estado.update { it.copy(mensaje = null) }

    fun nuevo() {
        _formulario.value = ProductoFormUiState()
    }

    fun editar(p: Producto) {
        _formulario.value = ProductoFormUiState(
            original = p, codigo = p.codigo, nombre = p.nombre, categoria = p.categoria, formato = p.formato,
            precio = p.precio.toString(), sellos = p.sellos.toSet(), lineas = p.lineas.toSet(),
        )
    }

    fun onCodigo(v: String) = cambiar { it.copy(codigo = v.uppercase()) }
    fun onNombre(v: String) = cambiar { it.copy(nombre = v) }
    fun onCategoria(v: String) = cambiar { it.copy(categoria = v) }
    fun onFormato(v: String) = cambiar { it.copy(formato = v) }
    fun onPrecio(v: String) = cambiar { it.copy(precio = v.filter(Char::isDigit).take(7)) }
    fun onSello(sello: String) = cambiar { it.copy(sellos = it.sellos.alternar(sello)) }
    fun onLinea(linea: String) = cambiar { it.copy(lineas = it.lineas.alternar(linea)) }
    // La foto se revisa apenas se elige, sin esperar a "Guardar".
    fun onFoto(foto: FotoElegida?) = _formulario.update { it.copy(foto = foto, errores = it.errores - "foto" + errorFoto(foto)) }

    // Después del primer intento, los errores se recalculan mientras se escribe.
    private fun cambiar(cambio: (ProductoFormUiState) -> ProductoFormUiState) = _formulario.update {
        val nuevo = cambio(it)
        if (it.errores.isNotEmpty()) nuevo.copy(errores = validarProducto(nuevo)) else nuevo
    }

    fun guardar(onGuardado: () -> Unit) {
        val f = _formulario.value
        val errores = validarProducto(f)
        _formulario.update { it.copy(errores = errores) }
        if (errores.isNotEmpty() || f.enviando) return
        _formulario.update { it.copy(enviando = true) }
        val solicitud = ProductoSolicitud(
            f.codigo.trim(), f.nombre.trim(), f.categoria.trim(), f.formato.trim(), f.sellos.toList(), f.lineas.toList(),
            f.original?.imagen, f.precio.toInt(), f.original?.credito,
        )
        viewModelScope.launch {
            val r = if (f.original == null) repo.crear(solicitud) else repo.actualizar(solicitud)
            val final = if (r is Resultado.Exito && f.foto != null) repo.subirImagen(solicitud.codigo, f.foto.bytes, f.foto.tipo) else r
            when {
                final is Resultado.Exito -> {
                    reemplazar(final.valor, if (f.original == null) "Producto ${final.valor.codigo} creado" else "Producto ${final.valor.codigo} actualizado")
                    _formulario.value = ProductoFormUiState()
                    onGuardado()
                }
                // El producto se guardó pero la foto no: se avisa y se sigue editando.
                r is Resultado.Exito -> {
                    reemplazar(r.valor, null)
                    _formulario.update { it.copy(original = r.valor, enviando = false, errores = mapOf("foto" to (final as Resultado.Error).mensaje)) }
                }
                else -> _formulario.update {
                    val e = r as Resultado.Error
                    val campo = if (e.codigo == 409) mapOf("codigo" to e.mensaje) else e.campos.ifEmpty { mapOf("general" to e.mensaje) }
                    it.copy(enviando = false, errores = campo)
                }
            }
        }
    }

    fun eliminar(p: Producto) {
        viewModelScope.launch {
            when (val r = repo.eliminar(p.codigo)) {
                is Resultado.Exito -> _estado.update { e -> e.copy(productos = e.productos - p, mensaje = "Producto ${p.codigo} eliminado") }
                is Resultado.Error -> _estado.update { it.copy(mensaje = r.mensaje) }
            }
        }
    }

    private fun reemplazar(p: Producto, mensaje: String?) = _estado.update { e ->
        val lista = if (e.productos.any { it.codigo == p.codigo }) e.productos.map { if (it.codigo == p.codigo) p else it } else e.productos + p
        e.copy(productos = lista.sortedBy { it.codigo }, mensaje = mensaje ?: e.mensaje)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val sesiones = SesionRepository(this[APPLICATION_KEY]!!.dataStore)
                AdminProductosViewModel(Dependencias.catalogo(sesiones))
            }
        }
    }
}

private fun Set<String>.alternar(valor: String) = if (valor in this) this - valor else this + valor

// Mismas reglas que valida ms-catalogo.
fun validarProducto(f: ProductoFormUiState): Map<String, String> = buildMap {
    if (!Regex("[A-Z]{3}-\\d{2,3}").matches(f.codigo.trim())) put("codigo", "Usa 3 letras, guion y número, ej: CRE-17")
    when {
        f.nombre.trim().length < 3 -> put("nombre", "Ingresa el nombre del producto")
        f.nombre.trim().length > 100 -> put("nombre", "Máximo 100 caracteres")
    }
    if (f.categoria.isBlank()) put("categoria", "Elige la categoría")
    if (!Regex("\\d{1,3} x \\d{1,4}(,\\d)? (kg|g|L|ml|unid)").matches(f.formato.trim())) put("formato", "Usa cantidad x medida, ej: 12 x 1 L")
    val precio = f.precio.toIntOrNull()
    if (precio == null || precio < 100) put("precio", "El precio mínimo es $100")
    if (f.lineas.isEmpty()) put("lineas", "Elige al menos una línea de negocio")
    putAll(errorFoto(f.foto))
}

const val PESO_MAXIMO_FOTO = 2 * 1024 * 1024 // el mismo límite que acepta ms-catalogo

fun errorFoto(foto: FotoElegida?): Map<String, String> = when {
    foto == null -> emptyMap()
    foto.tipo != "image/jpeg" && foto.tipo != "image/png" -> mapOf("foto" to "Sube una imagen JPG o PNG")
    foto.bytes.size > PESO_MAXIMO_FOTO -> mapOf("foto" to "La imagen debe pesar menos de 2 MB")
    else -> emptyMap()
}
