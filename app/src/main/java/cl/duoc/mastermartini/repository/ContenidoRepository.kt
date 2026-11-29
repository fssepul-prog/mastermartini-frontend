package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.R
import cl.duoc.mastermartini.data.model.ContenidoDto
import cl.duoc.mastermartini.data.model.Destacar
import cl.duoc.mastermartini.data.model.RecetaDto
import cl.duoc.mastermartini.data.remote.ContenidosApi
import cl.duoc.mastermartini.model.CategoriaPreparacion
import cl.duoc.mastermartini.model.Contenido
import cl.duoc.mastermartini.model.Ingrediente
import cl.duoc.mastermartini.model.Modulo
import cl.duoc.mastermartini.model.Receta
import cl.duoc.mastermartini.model.TipoContenido
import cl.duoc.mastermartini.model.VideoReferencia

// Recetas, videos y cursos desde ms-contenidos, convertidos al modelo que usan las pantallas.
class ContenidoRepository(private val api: ContenidosApi) {

    suspend fun contenidos() = llamarApi { api.contenidos().mapNotNull(::contenidoDesde) }

    suspend fun registrarVisita(id: Long) = llamarApi { api.registrarVisita(id).visitas }

    // Solo el administrador: el servidor responde 403 a cualquier otro rol.
    suspend fun destacar(id: Long, destacado: Boolean) = llamarApi { api.destacar(id, Destacar(destacado)).destacado }
}

// El servidor guarda el nombre de la imagen; las fotos vienen dentro de la app.
private val imagenes = mapOf(
    "receta_croissant" to R.drawable.receta_croissant,
    "video_templado" to R.drawable.video_templado,
    "curso_vitrina" to R.drawable.curso_vitrina,
    "receta_galletas" to R.drawable.receta_galletas,
    "video_helado" to R.drawable.video_helado,
    "receta_empanadas" to R.drawable.receta_empanadas,
)

// Devuelve null si el tipo o la categoría no existen en la app, para no mostrar un contenido a medias.
fun contenidoDesde(d: ContenidoDto): Contenido? {
    val tipo = TipoContenido.entries.firstOrNull { it.name.equals(d.tipo, ignoreCase = true) } ?: return null
    val categoria = CategoriaPreparacion.entries.firstOrNull { it.etiqueta.equals(d.categoria, ignoreCase = true) } ?: return null
    return Contenido(
        id = d.id, tipo = tipo, categoria = categoria, titulo = d.titulo, detalle = d.detalle, descripcion = d.descripcion,
        imagen = imagenes[d.imagen],
        video = d.video?.let { VideoReferencia(it.titulo, it.videoId) },
        receta = d.receta?.let(::recetaDesde),
        modulos = d.modulos.orEmpty().map { m ->
            Modulo(m.titulo, m.detalle, VideoReferencia(m.video.titulo, m.video.videoId), m.receta?.let(::recetaDesde), m.insumos.orEmpty())
        },
        linea = d.linea, insumos = d.insumos.orEmpty(), destacado = d.destacado, visitas = d.visitas,
    )
}

private fun recetaDesde(r: RecetaDto) = Receta(
    r.ingredientes.orEmpty().map { Ingrediente(it.nombre, it.cantidad) },
    r.implementos.orEmpty(),
    r.resumen.orEmpty(),
)
