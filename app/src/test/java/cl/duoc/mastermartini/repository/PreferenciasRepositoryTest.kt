package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.model.Preferencias
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first

class PreferenciasRepositoryTest : StringSpec({

    "sin preferencias guardadas usa los valores por defecto" {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        PreferenciasRepository(dataStoreDePrueba(scope)).preferencias.first() shouldBe Preferencias()
        scope.cancel()
    }

    "guarda y vuelve a leer las preferencias" {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val repo = PreferenciasRepository(dataStoreDePrueba(scope))
        val elegidas = Preferencias(letraGrande = true, avisos = true, intereses = setOf("Heladería", "Bollería"))

        repo.guardar(elegidas)

        repo.preferencias.first() shouldBe elegidas
        scope.cancel()
    }

    "ofrece los temas de interés del caso" {
        PreferenciasRepository.temasDeInteres.size shouldBe 8
    }
})
