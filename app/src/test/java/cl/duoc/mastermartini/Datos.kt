package cl.duoc.mastermartini

import cl.duoc.mastermartini.data.model.Cuenta
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.data.model.Sesion
import cl.duoc.mastermartini.model.CategoriaPreparacion
import cl.duoc.mastermartini.model.Contenido
import cl.duoc.mastermartini.model.TipoContenido

// Datos de prueba comunes.
object Datos {
    val ana = Cuenta(2, "Ana Pérez", "ana@correo.cl", "912345678", "76.123.456-0", "Pastelería", Rol.CLIENTE)
    val pedro = Cuenta(3, "Pedro Soto", "pedro@mastermartini.cl", rol = Rol.VENDEDOR)
    val sesionAna = Sesion("token-ana", ana)

    val hoja = Producto("MAR-01", "Gran Master Hoja", "Margarinas y mantecas", "20 x 1 kg", listOf("Origen vegetal"), listOf("PP", "FS", "RT"), "/imagenes/MAR-01.jpg", 95990)
    val horneo = Producto("MAR-03", "Gran Master Horneo", "Margarinas y mantecas", "20 x 1 kg", emptyList(), listOf("PP"), null, 83990)
    val oraSi = Producto("CRE-01", "OraSì Crema Vegetal", "Cremas", "12 x 1 L", listOf("Plant Based", "Vegano"), listOf("PP", "GE"), "https://img/cre.jpg", 54990)

    val croissant = Contenido(1, TipoContenido.Receta, CategoriaPreparacion.Bolleria, "Croissant casero", "19 min", "Masa de hojaldre", insumos = listOf("MAR-01", "MAR-03"), visitas = 5)
    val templado = Contenido(2, TipoContenido.Video, CategoriaPreparacion.Chocolateria, "Templado", "4 min", "Chocolate", visitas = 20)
    val vitrina = Contenido(3, TipoContenido.Curso, CategoriaPreparacion.Pasteleria, "Pastelería de vitrina", "6 módulos", "Bases", destacado = true)
    val galletas = Contenido(4, TipoContenido.Receta, CategoriaPreparacion.Galleteria, "Galletas", "10 min", "Galletas", visitas = 20)
    val contenidos = listOf(croissant, templado, vitrina, galletas)
}
