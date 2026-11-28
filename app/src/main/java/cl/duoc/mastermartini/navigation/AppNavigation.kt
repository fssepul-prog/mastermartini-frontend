package cl.duoc.mastermartini.navigation

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import cl.duoc.mastermartini.ui.screens.PostreDetalleScreen
import cl.duoc.mastermartini.ui.screens.PostresScreen
import cl.duoc.mastermartini.viewmodel.PostresViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.model.Contenido
import cl.duoc.mastermartini.ui.screens.AdminCuentasScreen
import cl.duoc.mastermartini.ui.screens.CargaScreen
import cl.duoc.mastermartini.ui.screens.ContenidosScreen
import cl.duoc.mastermartini.ui.screens.CrearCuentaScreen
import cl.duoc.mastermartini.ui.screens.DetalleScreen
import cl.duoc.mastermartini.ui.screens.EliminarCuentaScreen
import cl.duoc.mastermartini.ui.screens.InicioScreen
import cl.duoc.mastermartini.ui.screens.LoginScreen
import cl.duoc.mastermartini.ui.screens.PerfilScreen
import cl.duoc.mastermartini.ui.screens.PreferenciasScreen
import cl.duoc.mastermartini.ui.screens.RegistroScreen
import cl.duoc.mastermartini.ui.screens.VendedorScreen
import cl.duoc.mastermartini.viewmodel.AdminCuentasViewModel
import cl.duoc.mastermartini.viewmodel.ContenidoViewModel
import cl.duoc.mastermartini.viewmodel.PreferenciasViewModel
import cl.duoc.mastermartini.viewmodel.SesionViewModel
import cl.duoc.mastermartini.viewmodel.UsuarioViewModel

// Cada rol tiene su propia capa: cliente o invitado, vendedor y administrador.
fun rutaInicial(rol: Rol?): Rutas = when (rol) {
    Rol.ADMIN -> Rutas.AdminCuentas
    Rol.VENDEDOR -> Rutas.Vendedor
    Rol.CLIENTE, null -> Rutas.Inicio
}

@Composable
fun AppNavigation(anchoVentana: WindowWidthSizeClass, preferenciasViewModel: PreferenciasViewModel) {
    val navController = rememberNavController()
    // Creados una sola vez para que las pantallas compartan la misma instancia (Guía 11).
    val contenidoViewModel: ContenidoViewModel = viewModel()
    val usuarioViewModel: UsuarioViewModel = viewModel(factory = UsuarioViewModel.Factory)
    val sesionViewModel: SesionViewModel = viewModel(factory = SesionViewModel.Factory)
    val adminViewModel: AdminCuentasViewModel = viewModel(factory = AdminCuentasViewModel.Factory)
    val postresViewModel: PostresViewModel = viewModel(factory = PostresViewModel.Factory)
    val sesion by sesionViewModel.sesion.collectAsState()

    val abrirPostre: (String) -> Unit = { id ->
        postresViewModel.abrir(id)
        navController.navigate(Rutas.PostreDetalle.ruta)
    }

    // Pestañas de la barra inferior: sin copias repetidas en la pila (Guía 10).
    val irA: (Rutas) -> Unit = { destino ->
        navController.navigate(destino.ruta) {
            popUpTo(Rutas.Inicio.ruta)
            launchSingleTop = true
        }
    }

    // En tablet el detalle se ve junto a la lista; en teléfono es otra pantalla (Guía 9).
    val abrirDetalle: (Contenido) -> Unit = { contenido ->
        contenidoViewModel.seleccionar(contenido)
        if (anchoVentana == WindowWidthSizeClass.Expanded) irA(Rutas.Contenidos) else navController.navigate(Rutas.Detalle.ruta)
    }

    // Al iniciar o cerrar sesión se reemplaza toda la pila por la capa del rol.
    val entrarComo: (Rol?) -> Unit = { rol -> navController.reemplazarPor(rutaInicial(rol)) }
    val cerrarSesion = {
        sesionViewModel.cerrarSesion()
        navController.reemplazarPor(Rutas.Inicio)
    }

    NavHost(navController = navController, startDestination = Rutas.Carga.ruta) {
        composable(Rutas.Carga.ruta) {
            CargaScreen(rolGuardado = sesionViewModel::rolGuardado, onListo = entrarComo)
        }
        composable(Rutas.Login.ruta) {
            LoginScreen(
                sesionViewModel,
                onIngreso = { rol -> if (rol == Rol.CLIENTE) navController.popBackStack() else entrarComo(rol) },
                onCrearCuenta = { navController.navigate(Rutas.Registro.ruta) { popUpTo(Rutas.Login.ruta) { inclusive = true } } },
                onVolver = { navController.popBackStack() },
            )
        }
        composable(Rutas.Registro.ruta) {
            RegistroScreen(
                usuarioViewModel,
                onRegistrado = { entrarComo(Rol.CLIENTE) },
                onIniciarSesion = { navController.navigate(Rutas.Login.ruta) { popUpTo(Rutas.Registro.ruta) { inclusive = true } } },
                onVolver = { navController.popBackStack() },
            )
        }
        composable(Rutas.Inicio.ruta) {
            val postres by postresViewModel.estado.collectAsState()
            LaunchedEffect(Unit) { postresViewModel.cargar() }
            InicioScreen(
                contenidoViewModel, postres, nombre = sesion?.cuenta?.nombre.orEmpty(), onIr = irA, onAbrir = abrirDetalle,
                onVerPostres = { navController.navigate(Rutas.Postres.ruta) },
                onAbrirPostre = abrirPostre,
            )
        }
        composable(Rutas.Postres.ruta) {
            PostresScreen(postresViewModel, onAbrir = abrirPostre, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.PostreDetalle.ruta) {
            PostreDetalleScreen(postresViewModel, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.Contenidos.ruta) { ContenidosScreen(contenidoViewModel, anchoVentana, onIr = irA, onAbrir = abrirDetalle) }
        composable(Rutas.Detalle.ruta) { DetalleScreen(contenidoViewModel, onVolver = { navController.popBackStack() }) }
        composable(Rutas.Perfil.ruta) {
            PerfilScreen(
                usuarioViewModel, sesionViewModel, preferenciasViewModel, onIr = irA,
                onIniciarSesion = { navController.navigate(Rutas.Login.ruta) },
                onCrearCuenta = { navController.navigate(Rutas.Registro.ruta) },
                onEliminarCuenta = { navController.navigate(Rutas.EliminarCuenta.ruta) },
            )
        }
        composable(Rutas.EliminarCuenta.ruta) {
            EliminarCuentaScreen(
                sesionViewModel,
                onProgramada = { navController.popBackStack() },
                onVolver = { navController.popBackStack() },
            )
        }
        composable(Rutas.Preferencias.ruta) { PreferenciasScreen(preferenciasViewModel, onIr = irA) }
        composable(Rutas.AdminCuentas.ruta) {
            AdminCuentasScreen(
                adminViewModel,
                correoPropio = sesion?.cuenta?.correo.orEmpty(),
                onCrear = { navController.navigate(Rutas.AdminCrearCuenta.ruta) },
                onCerrarSesion = cerrarSesion,
            )
        }
        composable(Rutas.AdminCrearCuenta.ruta) {
            CrearCuentaScreen(
                adminViewModel,
                onCreada = { navController.popBackStack() },
                onVolver = { navController.popBackStack() },
            )
        }
        composable(Rutas.Vendedor.ruta) {
            VendedorScreen(nombre = sesion?.cuenta?.nombre.orEmpty(), onCerrarSesion = cerrarSesion)
        }
    }
}

private fun NavHostController.reemplazarPor(destino: Rutas) = navigate(destino.ruta) {
    popUpTo(0) { inclusive = true }
    launchSingleTop = true
}
