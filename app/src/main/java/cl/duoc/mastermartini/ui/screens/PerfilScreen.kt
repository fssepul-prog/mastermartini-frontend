package cl.duoc.mastermartini.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cl.duoc.mastermartini.navigation.Rutas
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.ui.components.BarraInferior
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.ImagenInteligente
import cl.duoc.mastermartini.viewmodel.PreferenciasViewModel
import cl.duoc.mastermartini.viewmodel.SesionViewModel
import cl.duoc.mastermartini.viewmodel.UsuarioViewModel
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.delay

// Guía 13: TakePicture() y GetContent() con rememberLauncherForActivityResult; el resultado va al ViewModel.
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerfilScreen(
    usuarioViewModel: UsuarioViewModel,
    sesionViewModel: SesionViewModel,
    preferenciasViewModel: PreferenciasViewModel,
    onIr: (Rutas) -> Unit,
    onIniciarSesion: () -> Unit,
    onCrearCuenta: () -> Unit,
    onEliminarCuenta: () -> Unit,
    onMisPedidos: () -> Unit,
) {
    val sesion by sesionViewModel.sesion.collectAsState()
    val avisoSesion by sesionViewModel.aviso.collectAsState()
    val foto by usuarioViewModel.fotoUri.collectAsState()
    val preferencias by preferenciasViewModel.estado.collectAsState()
    val context = LocalContext.current

    // Uri donde la cámara escribe; se guarda para sobrevivir a la rotación mientras la cámara está abierta.
    var uriPendiente by rememberSaveable { mutableStateOf<Uri?>(null) }
    var aviso by rememberSaveable { mutableStateOf<String?>(null) }

    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        usuarioViewModel.fotoDeGaleria(uri)
    }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        uriPendiente?.let { usuarioViewModel.fotoTomada(it, exito) }
        uriPendiente = null
    }
    val abrirCamara = {
        val uri = usuarioViewModel.nuevaUriParaCamara()
        uriPendiente = uri
        camara.launch(uri)
    }
    val permisoCamara = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) abrirCamara() else aviso = "Sin permiso de cámara no podemos tomar la foto. Puedes elegir una de la galería."
    }

    Scaffold(
        topBar = { BarraSuperior("Mi perfil") },
        bottomBar = { BarraInferior(Rutas.Perfil, onIr) },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val cuenta = sesion?.cuenta
            if (cuenta == null) {
                // Invitado: puede ver todo el contenido; la cuenta solo se pide para comprar.
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Inicia sesión o crea tu cuenta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Las recetas y los videos son libres. Con una cuenta puedes comprar y ver tus pedidos.")
                        Button(onClick = onIniciarSesion, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Iniciar sesión") }
                        OutlinedButton(onClick = onCrearCuenta, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Crear cuenta") }
                    }
                }
                SeccionIntereses(preferencias.preferencias.intereses, onIr)
                return@Column
            }
            if (cuenta.eliminacionProgramada) {
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Tu cuenta se eliminará el ${cuenta.eliminacionProgramadaPara}", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        Text("Mientras tanto no puedes comprar.")
                        Button(onClick = sesionViewModel::cancelarEliminacion) { Text("Cancelar eliminación") }
                    }
                }
            }
            avisoSesion?.let {
                Text(it, color = MaterialTheme.colorScheme.primary)
                LaunchedEffect(it) {
                    delay(3000)
                    sesionViewModel.ocultarAviso()
                }
            }
            ImagenInteligente(foto)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { galeria.launch("image/*") }, modifier = Modifier.weight(1f).height(52.dp)) {
                    Text("Galería")
                }
                Button(
                    onClick = {
                        aviso = null
                        val concedido = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                        if (concedido) abrirCamara() else permisoCamara.launch(Manifest.permission.CAMERA)
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                ) {
                    Text("Cámara")
                }
            }
            aviso?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            // Datos de la cuenta que devolvió ms-usuarios al iniciar sesión.
            OutlinedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Mis datos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Dato("Nombre", cuenta.nombre)
                    Dato("Correo", cuenta.correo)
                    Dato("Teléfono", cuenta.telefono?.let { "+56 $it" }.orEmpty())
                    Dato("RUT empresa", cuenta.rutEmpresa.orEmpty())
                    Dato("Negocio", cuenta.tipoNegocio.orEmpty())
                    Dato("Dirección", cuenta.direccion?.let { "$it, ${cuenta.comuna}, ${cuenta.region}" } ?: "Se pide en tu primera compra")
                }
            }
            if (cuenta.rol == Rol.CLIENTE) {
                Button(onClick = onMisPedidos, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Mis pedidos") }
            }

            SeccionIntereses(preferencias.preferencias.intereses, onIr)

            OutlinedButton(onClick = sesionViewModel::cerrarSesion, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Cerrar sesión")
            }
            if (!cuenta.eliminacionProgramada) {
                TextButton(onClick = onEliminarCuenta) { Text("Eliminar mi cuenta", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SeccionIntereses(intereses: Set<String>, onIr: (Rutas) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Mis intereses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            intereses.forEach { AssistChip(onClick = { onIr(Rutas.Preferencias) }, label = { Text(it) }) }
        }
        TextButton(onClick = { onIr(Rutas.Preferencias) }) {
            Text(if (intereses.isEmpty()) "Elegir intereses" else "Editar intereses")
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Row {
        Text(etiqueta, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(120.dp))
        Text(valor.ifBlank { "—" }, fontWeight = FontWeight.Bold)
    }
}
