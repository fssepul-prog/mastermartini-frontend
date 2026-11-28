package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.data.model.ErrorRespuesta
import com.google.gson.Gson
import java.io.IOException
import retrofit2.HttpException

// Resultado de una llamada a la API: el valor, o un mensaje listo para mostrar en pantalla.
sealed interface Resultado<out T> {
    data class Exito<T>(val valor: T) : Resultado<T>
    data class Error(val mensaje: String, val codigo: Int? = null, val campos: Map<String, String> = emptyMap()) :
        Resultado<Nothing>
}

const val SIN_CONEXION = "No pudimos conectar con el servidor. Revisa tu conexión e intenta de nuevo."

suspend fun <T> llamarApi(llamada: suspend () -> T): Resultado<T> = try {
    Resultado.Exito(llamada())
} catch (e: HttpException) {
    val cuerpo = runCatching {
        Gson().fromJson(e.response()?.errorBody()?.string(), ErrorRespuesta::class.java)
    }.getOrNull()
    Resultado.Error(cuerpo?.error ?: "Ocurrió un error (código ${e.code()})", e.code(), cuerpo?.campos.orEmpty())
} catch (e: IOException) {
    Resultado.Error(SIN_CONEXION)
}
