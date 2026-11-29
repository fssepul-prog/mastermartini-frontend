package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.Datos
import cl.duoc.mastermartini.data.model.ItemCarro
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first

class CarroRepositoryTest : StringSpec({

    val item = ItemCarro("MAR-01", "Gran Master Hoja", "20 x 1 kg", 95990, null, 3)

    "el carro empieza vacío y guarda los productos en el teléfono" {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val repo = CarroRepository(dataStoreDePrueba(scope))

        repo.items.first() shouldBe emptyList()
        repo.guardar(listOf(item))
        repo.items.first() shouldBe listOf(item)
        scope.cancel()
    }

    "cerrar sesión también vacía el carro" {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val dataStore = dataStoreDePrueba(scope)
        val carro = CarroRepository(dataStore)
        val sesiones = SesionRepository(dataStore)
        sesiones.guardar(Datos.sesionAna)
        carro.guardar(listOf(item))

        sesiones.cerrar()

        carro.items.first() shouldBe emptyList()
        scope.cancel()
    }
})
