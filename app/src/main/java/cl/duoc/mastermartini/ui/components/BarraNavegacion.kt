package cl.duoc.mastermartini.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import cl.duoc.mastermartini.navigation.Rutas

// Material 3 recomienda máximo 5 pestañas: Preferencias se abre desde el menú lateral y desde Perfil.
val pestanas = listOf(
    Pestana(Rutas.Inicio, "Inicio", Icons.Default.Home),
    Pestana(Rutas.Contenidos, "Contenidos", Icons.Default.PlayArrow),
    Pestana(Rutas.Catalogo, "Catálogo", Icons.Default.Search),
    Pestana(Rutas.Carro, "Carro", Icons.Default.ShoppingCart),
    Pestana(Rutas.Perfil, "Perfil", Icons.Default.Person),
)
val pestanaPreferencias = Pestana(Rutas.Preferencias, "Preferencias", Icons.Default.Settings)

val pestanasAdmin = listOf(
    Pestana(Rutas.AdminCuentas, "Cuentas", Icons.Default.AccountBox),
    Pestana(Rutas.AdminProductos, "Productos", Icons.AutoMirrored.Filled.List),
    Pestana(Rutas.AdminContenidos, "Contenidos", Icons.Default.Star),
    Pestana(Rutas.AdminVentas, "Ventas", Icons.Default.ShoppingCart),
)

// Guía 10: cada pantalla pone esta barra en el bottomBar de su Scaffold e indica cuál es ella.
@Composable
fun BarraInferior(actual: Rutas, onIr: (Rutas) -> Unit, lista: List<Pestana> = pestanas) {
    NavigationBar {
        lista.forEach { p ->
            NavigationBarItem(
                selected = p.ruta == actual,
                onClick = { onIr(p.ruta) },
                icon = { Icon(p.icono, contentDescription = null) },
                label = { Text(p.titulo) },
                // Verde en vez del dorado por defecto: el dorado no se lee bien sobre fondo claro.
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            )
        }
    }
}
