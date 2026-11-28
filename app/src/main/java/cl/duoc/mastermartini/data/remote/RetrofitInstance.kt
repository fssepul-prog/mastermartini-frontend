package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Cada microservicio escucha en su propio puerto del mismo servidor.
enum class Microservicio(val puerto: Int) {
    Usuarios(8081),
    Contenidos(8082),
    Catalogo(8083),
    Pedidos(8084),
}

// Agrega "Authorization: Bearer <token>" a cada petición cuando hay sesión iniciada.
class TokenInterceptor(private val token: () -> String?) : Interceptor {
    override fun intercept(chain: Interceptor.Chain) = chain.proceed(
        token()?.let { chain.request().newBuilder().header("Authorization", "Bearer $it").build() } ?: chain.request(),
    )
}

// true si el servidor está en la red local (el computador de desarrollo): Android 17 pide permiso para conectarse.
fun esServidorLocal(servidor: String): Boolean {
    val host = servidor.substringAfter("://").substringBefore(":").substringBefore("/")
    val partes = host.split(".").mapNotNull { it.toIntOrNull() }
    return host == "localhost" || partes.size == 4 && (
        partes[0] == 10 || partes[0] == 127 || partes[0] == 192 && partes[1] == 168 || partes[0] == 172 && partes[1] in 16..31
        )
}

// Guía 14: cliente Retrofit con conversión JSON. Las interfaces de cada microservicio se crean a partir de él.
object RetrofitInstance {
    fun crear(servicio: Microservicio, servidor: String = BuildConfig.API_URL, token: () -> String? = { null }): Retrofit =
        Retrofit.Builder()
            .baseUrl("$servidor:${servicio.puerto}/")
            .client(OkHttpClient.Builder().addInterceptor(TokenInterceptor(token)).build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    // APIs externas: otra dirección y sin token, para no enviarle la sesión de Master Martini a terceros.
    fun externa(url: String): Retrofit =
        Retrofit.Builder().baseUrl(url).addConverterFactory(GsonConverterFactory.create()).build()
}
