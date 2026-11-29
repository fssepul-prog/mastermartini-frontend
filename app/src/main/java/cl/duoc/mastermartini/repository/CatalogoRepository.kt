package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.data.model.ProductoSolicitud
import cl.duoc.mastermartini.data.remote.CatalogoApi
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

// Productos de ms-catalogo. Ver es público; crear, editar, eliminar y subir fotos es del administrador.
class CatalogoRepository(private val api: CatalogoApi) {

    suspend fun productos() = llamarApi { api.productos() }

    suspend fun crear(datos: ProductoSolicitud) = llamarApi { api.crear(datos) }

    suspend fun actualizar(datos: ProductoSolicitud) = llamarApi { api.actualizar(datos.codigo, datos) }

    suspend fun eliminar(codigo: String) = llamarApi { api.eliminar(codigo) }

    // La foto viaja como formulario multipart en el campo "archivo" (JPG o PNG, máximo 2 MB).
    suspend fun subirImagen(codigo: String, bytes: ByteArray, tipo: String) = llamarApi {
        val extension = if (tipo == "image/png") "png" else "jpg"
        api.subirImagen(codigo, MultipartBody.Part.createFormData("archivo", "$codigo.$extension", bytes.toRequestBody(tipo.toMediaType())))
    }
}
