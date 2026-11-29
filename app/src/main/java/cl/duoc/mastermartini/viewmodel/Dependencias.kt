package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.data.remote.CatalogoApi
import cl.duoc.mastermartini.data.remote.ContenidosApi
import cl.duoc.mastermartini.data.remote.MealDbApi
import cl.duoc.mastermartini.data.remote.PedidosApi
import cl.duoc.mastermartini.repository.PedidoRepository
import cl.duoc.mastermartini.data.remote.Microservicio
import cl.duoc.mastermartini.data.remote.RetrofitInstance
import cl.duoc.mastermartini.data.remote.UsuariosApi
import cl.duoc.mastermartini.repository.CatalogoRepository
import cl.duoc.mastermartini.repository.ContenidoRepository
import cl.duoc.mastermartini.repository.CuentaRepository
import cl.duoc.mastermartini.repository.PostresRepository
import cl.duoc.mastermartini.repository.SesionRepository
import kotlinx.coroutines.runBlocking

// Arma los repositorios reales para las Factory de los ViewModel. Las pruebas no lo usan: pasan repositorios simulados.
object Dependencias {
    // OkHttp ejecuta el interceptor en su propio hilo, por eso puede esperar a DataStore.
    private fun token(sesiones: SesionRepository): () -> String? = { runBlocking { sesiones.actual()?.token } }

    fun cuentas(sesiones: SesionRepository) = CuentaRepository(
        RetrofitInstance.crear(Microservicio.Usuarios, token = token(sesiones)).create(UsuariosApi::class.java),
    )

    fun contenidos(sesiones: SesionRepository) = ContenidoRepository(
        RetrofitInstance.crear(Microservicio.Contenidos, token = token(sesiones)).create(ContenidosApi::class.java),
    )

    fun catalogo(sesiones: SesionRepository? = null) = CatalogoRepository(
        RetrofitInstance.crear(Microservicio.Catalogo, token = sesiones?.let(::token) ?: { null }).create(CatalogoApi::class.java),
    )

    fun pedidos(sesiones: SesionRepository) = PedidoRepository(
        RetrofitInstance.crear(Microservicio.Pedidos, token = token(sesiones)).create(PedidosApi::class.java),
    )

    fun postres() = PostresRepository(RetrofitInstance.externa(MealDbApi.URL).create(MealDbApi::class.java))
}
