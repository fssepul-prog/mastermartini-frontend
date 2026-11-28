package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.Datos
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class SesionRepositoryTest : StringSpec({

    "sin sesión guardada no hay sesión" {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        SesionRepository(dataStoreDePrueba(scope)).actual() shouldBe null
        scope.cancel()
    }

    "guarda la sesión, actualiza la cuenta y la borra al cerrar" {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val repo = SesionRepository(dataStoreDePrueba(scope))

        repo.guardar(Datos.sesionAna)
        repo.actual() shouldBe Datos.sesionAna

        val programada = Datos.ana.copy(estado = "ELIMINACION_PROGRAMADA")
        repo.actualizarCuenta(programada)
        repo.actual()?.cuenta shouldBe programada
        repo.actual()?.token shouldBe "token-ana"

        repo.cerrar()
        repo.actual() shouldBe null
        scope.cancel()
    }

    "actualizar la cuenta sin sesión no crea una sesión" {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val repo = SesionRepository(dataStoreDePrueba(scope))

        repo.actualizarCuenta(Datos.ana)

        repo.actual() shouldBe null
        scope.cancel()
    }
})
