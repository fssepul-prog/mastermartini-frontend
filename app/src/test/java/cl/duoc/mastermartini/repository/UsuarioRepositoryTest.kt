package cl.duoc.mastermartini.repository

import cl.duoc.mastermartini.model.UsuarioUiState
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first

class UsuarioRepositoryTest : StringSpec({

    "sin registro previo no hay usuario guardado" {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        UsuarioRepository(dataStoreDePrueba(scope)).usuario.first() shouldBe null
        scope.cancel()
    }

    "guarda el usuario sin espacios sobrantes y sin la contraseña" {
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val repo = UsuarioRepository(dataStoreDePrueba(scope))

        repo.guardar(
            UsuarioUiState(
                nombre = " Ana Pérez ", correo = " ana@correo.cl ", telefono = "912345678",
                rutEmpresa = "76.123.456-0", tipoNegocio = "Pastelería", clave = "secreta123", aceptaTerminos = true,
            ),
        )

        repo.usuario.first() shouldBe UsuarioUiState(
            nombre = "Ana Pérez", correo = "ana@correo.cl", telefono = "912345678",
            rutEmpresa = "76.123.456-0", tipoNegocio = "Pastelería", aceptaTerminos = true,
        )
        scope.cancel()
    }
})
