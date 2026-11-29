package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.Cuenta
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.BarraInferior
import cl.duoc.mastermartini.ui.components.pestanasAdmin
import cl.duoc.mastermartini.navigation.Rutas
import cl.duoc.mastermartini.viewmodel.AdminCuentasViewModel

// Capa administrador: cuentas de la plataforma con su rol y su estado.
@Composable
fun AdminCuentasScreen(
    viewModel: AdminCuentasViewModel,
    correoPropio: String,
    onIr: (Rutas) -> Unit,
    onCrear: () -> Unit,
    onCerrarSesion: () -> Unit,
) {
    val estado by viewModel.estado.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var porEliminar by remember { mutableStateOf<Cuenta?>(null) }

    LaunchedEffect(Unit) { viewModel.cargar() }
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.ocultarMensaje()
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior("Cuentas · Administrador")
        },
        bottomBar = { BarraInferior(Rutas.AdminCuentas, onIr, pestanasAdmin) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onCrear, icon = { Icon(Icons.Default.Add, null) }, text = { Text("Crear cuenta") })
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (estado.cargando && estado.cuentas.isEmpty()) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    TextButton(onClick = onCerrarSesion) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                        Text("  Cerrar sesión")
                    }
                }
                items(estado.cuentas, key = { it.id }) { cuenta ->
                    FilaCuenta(
                        cuenta = cuenta,
                        esPropia = cuenta.correo.equals(correoPropio, ignoreCase = true),
                        onRol = { viewModel.cambiarRol(cuenta, it) },
                        onEliminar = { porEliminar = cuenta },
                        onCancelar = { viewModel.cancelarEliminacion(cuenta) },
                    )
                }
            }
        }
    }

    porEliminar?.let { cuenta ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("¿Eliminar la cuenta de ${cuenta.nombre}?") },
            text = { Text("La cuenta quedará suspendida y se borrará en 12 días. Puedes cancelarlo antes de esa fecha.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.programarEliminacion(cuenta)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun FilaCuenta(cuenta: Cuenta, esPropia: Boolean, onRol: (Rol) -> Unit, onEliminar: () -> Unit, onCancelar: () -> Unit) {
    var menuRol by remember { mutableStateOf(false) }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(cuenta.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(cuenta.correo, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (cuenta.eliminacionProgramada) {
                Text("Se eliminará el ${cuenta.eliminacionProgramadaPara}", color = MaterialTheme.colorScheme.error)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box {
                    AssistChip(onClick = { if (!esPropia) menuRol = true }, label = { Text(nombreRol(cuenta.rol)) })
                    DropdownMenu(expanded = menuRol, onDismissRequest = { menuRol = false }) {
                        Rol.entries.forEach { rol ->
                            DropdownMenuItem(text = { Text(nombreRol(rol)) }, onClick = {
                                menuRol = false
                                if (rol != cuenta.rol) onRol(rol)
                            })
                        }
                    }
                }
                if (esPropia) {
                    Text("Tu cuenta", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else if (cuenta.eliminacionProgramada) {
                    TextButton(onClick = onCancelar) { Text("Cancelar eliminación") }
                } else {
                    TextButton(onClick = onEliminar) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}

fun nombreRol(rol: Rol) = when (rol) {
    Rol.CLIENTE -> "Cliente"
    Rol.VENDEDOR -> "Vendedor"
    Rol.ADMIN -> "Administrador"
}
