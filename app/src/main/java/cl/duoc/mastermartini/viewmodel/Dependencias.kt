package cl.duoc.mastermartini.viewmodel

import cl.duoc.mastermartini.data.remote.MealDbApi
import cl.duoc.mastermartini.data.remote.Microservicio
import cl.duoc.mastermartini.data.remote.RetrofitInstance
import cl.duoc.mastermartini.data.remote.UsuariosApi
import cl.duoc.mastermartini.repository.CuentaRepository
import cl.duoc.mastermartini.repository.PostresRepository
import cl.duoc.mastermartini.repository.SesionRepository
import kotlinx.coroutines.runBlocking

// Arma los repositorios reales para las Factory de los ViewModel. Las pruebas no lo usan: pasan repositorios simulados.
object Dependencias {
    fun cuentas(sesiones: SesionRepository) = CuentaRepository(
        // OkHttp ejecuta el interceptor en su propio hilo, por eso puede esperar a DataStore.
        RetrofitInstance.crear(Microservicio.Usuarios, token = { runBlocking { sesiones.actual()?.token } })
            .create(UsuariosApi::class.java),
    )

    fun postres() = PostresRepository(RetrofitInstance.externa(MealDbApi.URL).create(MealDbApi::class.java))
}
