package cl.duoc.mastermartini

import cl.duoc.mastermartini.data.model.Cuenta
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.data.model.Sesion

// Datos de prueba comunes.
object Datos {
    val ana = Cuenta(2, "Ana Pérez", "ana@correo.cl", "912345678", "76.123.456-0", "Pastelería", Rol.CLIENTE)
    val pedro = Cuenta(3, "Pedro Soto", "pedro@mastermartini.cl", rol = Rol.VENDEDOR)
    val sesionAna = Sesion("token-ana", ana)
}
