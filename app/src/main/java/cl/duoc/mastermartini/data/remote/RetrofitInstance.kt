package cl.duoc.mastermartini.data.remote

import cl.duoc.mastermartini.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Cada microservicio escucha en su propio puerto del mismo servidor.
enum class Microservicio(val puerto: Int) {
    Usuarios(8081),
    Contenidos(8082),
    Catalogo(8083),
    Pedidos(8084),
}

// Guía 14: cliente Retrofit con conversión JSON. Las interfaces de cada microservicio se crean a partir de él.
object RetrofitInstance {
    fun crear(servicio: Microservicio, servidor: String = BuildConfig.API_URL): Retrofit =
        Retrofit.Builder()
            .baseUrl("$servidor:${servicio.puerto}/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}
