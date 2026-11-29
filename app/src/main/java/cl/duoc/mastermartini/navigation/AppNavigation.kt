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
import cl.duoc.mastermartini.ui.screens.CompraScreen
import cl.duoc.mastermartini.ui.screens.MisPedidosScreen
import cl.duoc.mastermartini.ui.screens.PedidoGestionScreen
import cl.duoc.mastermartini.ui.screens.ReportesScreen
import cl.duoc.mastermartini.ui.screens.VentasScreen
import cl.duoc.mastermartini.viewmodel.CompraViewModel
import cl.duoc.mastermartini.viewmodel.VentasViewModel
import cl.duoc.mastermartini.viewmodel.AdminCuentasViewModel
import cl.duoc.mastermartini.viewmodel.AdminProductosViewModel
import cl.duoc.mastermartini.viewmodel.CarroViewModel
import cl.duoc.mastermartini.viewmodel.CatalogoViewModel
import cl.duoc.mastermartini.data.model.Producto
import cl.duoc.mastermartini.ui.screens.AdminContenidosScreen
import cl.duoc.mastermartini.ui.screens.AdminProductoFormScreen
import cl.duoc.mastermartini.ui.screens.AdminProductosScreen
import cl.duoc.mastermartini.ui.screens.CarroScreen
import cl.duoc.mastermartini.ui.screens.CatalogoScreen
import cl.duoc.mastermartini.ui.screens.ProductoScreen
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
    val contenidoViewModel: ContenidoViewModel = viewModel(factory = ContenidoViewModel.Factory)
    val catalogoViewModel: CatalogoViewModel = viewModel(factory = CatalogoViewModel.Factory)
    val carroViewModel: CarroViewModel = viewModel(factory = CarroViewModel.Factory)
    val adminProductosViewModel: AdminProductosViewModel = viewModel(factory = AdminProductosViewModel.Factory)
    val compraViewModel: CompraViewModel = viewModel(factory = CompraViewModel.Factory)
    val ventasViewModel: VentasViewModel = viewModel(factory = VentasViewModel.Factory)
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
    // Las pestañas del administrador vuelven a Cuentas, que es la base de su capa.
    val irAdmin: (Rutas) -> Unit = { destino ->
        navController.navigate(destino.ruta) {
            popUpTo(Rutas.AdminCuentas.ruta)
            launchSingleTop = true
        }
    }
    val abrirProducto: (Producto) -> Unit = { p ->
        catalogoViewModel.seleccionar(p)
        navController.navigate(Rutas.Producto.ruta)
    }
    val iniciarSesion = { navController.navigate(Rutas.Login.ruta) }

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
                onLinea = { linea ->
                    catalogoViewModel.filtrarLinea(linea)
                    irA(Rutas.Catalogo)
                },
            )
        }
        composable(Rutas.Postres.ruta) {
            PostresScreen(postresViewModel, onAbrir = abrirPostre, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.PostreDetalle.ruta) {
            PostreDetalleScreen(postresViewModel, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.Contenidos.ruta) {
            ContenidosScreen(
                contenidoViewModel, catalogoViewModel, carroViewModel, anchoVentana,
                onIr = irA, onAbrir = abrirDetalle, onProducto = abrirProducto, onIniciarSesion = iniciarSesion,
            )
        }
        composable(Rutas.Detalle.ruta) {
            DetalleScreen(
                contenidoViewModel, catalogoViewModel, carroViewModel,
                onProducto = abrirProducto, onIniciarSesion = iniciarSesion, onVolver = { navController.popBackStack() },
            )
        }
        composable(Rutas.Catalogo.ruta) { CatalogoScreen(catalogoViewModel, onIr = irA, onAbrir = abrirProducto) }
        composable(Rutas.Producto.ruta) {
            ProductoScreen(catalogoViewModel, carroViewModel, onIniciarSesion = iniciarSesion, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.Carro.ruta) {
            CarroScreen(carroViewModel, onIr = irA, onIniciarSesion = iniciarSesion, onComprar = { navController.navigate(Rutas.Compra.ruta) })
        }
        composable(Rutas.Compra.ruta) {
            CompraScreen(
                compraViewModel, carroViewModel,
                // Tras enviar, el cliente ve sus pedidos; atrás vuelve al carro (ya vacío), no a la compra.
                onListo = { navController.navigate(Rutas.MisPedidos.ruta) { popUpTo(Rutas.Compra.ruta) { inclusive = true } } },
                onVolver = { navController.popBackStack() },
            )
        }
        composable(Rutas.MisPedidos.ruta) { MisPedidosScreen(compraViewModel, onVolver = { navController.popBackStack() }) }
        composable(Rutas.Perfil.ruta) {
            PerfilScreen(
                usuarioViewModel, sesionViewModel, preferenciasViewModel, onIr = irA,
                onIniciarSesion = { navController.navigate(Rutas.Login.ruta) },
                onCrearCuenta = { navController.navigate(Rutas.Registro.ruta) },
                onEliminarCuenta = { navController.navigate(Rutas.EliminarCuenta.ruta) },
                onMisPedidos = { navController.navigate(Rutas.MisPedidos.ruta) },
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
                onIr = irAdmin,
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
        composable(Rutas.AdminProductos.ruta) {
            AdminProductosScreen(adminProductosViewModel, onIr = irAdmin, onFormulario = { navController.navigate(Rutas.AdminProductoForm.ruta) })
        }
        composable(Rutas.AdminProductoForm.ruta) {
            AdminProductoFormScreen(adminProductosViewModel, onGuardado = { navController.popBackStack() }, onVolver = { navController.popBackStack() })
        }
        composable(Rutas.AdminContenidos.ruta) { AdminContenidosScreen(contenidoViewModel, onIr = irAdmin) }
        composable(Rutas.AdminVentas.ruta) {
            VentasScreen(
                ventasViewModel, "Ventas · Administrador", onAbrir = { navController.navigate(Rutas.PedidoGestion.ruta) },
                onIr = irAdmin, onReportes = { navController.navigate(Rutas.AdminReportes.ruta) },
            )
        }
        composable(Rutas.AdminReportes.ruta) { ReportesScreen(ventasViewModel, onVolver = { navController.popBackStack() }) }
        composable(Rutas.PedidoGestion.ruta) { PedidoGestionScreen(ventasViewModel, onVolver = { navController.popBackStack() }) }
        composable(Rutas.Vendedor.ruta) {
            VentasScreen(
                ventasViewModel, "Pedidos · Vendedor", onAbrir = { navController.navigate(Rutas.PedidoGestion.ruta) },
                onCerrarSesion = cerrarSesion,
            )
        }
    }
}

private fun NavHostController.reemplazarPor(destino: Rutas) = navigate(destino.ruta) {
    popUpTo(0) { inclusive = true }
    launchSingleTop = true
}
