package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.viewmodel.SesionViewModel

// El cliente confirma escribiendo su correo; la cuenta se borra 12 días después y puede cancelarlo antes.
@Composable
fun EliminarCuentaScreen(viewModel: SesionViewModel, onProgramada: () -> Unit, onVolver: () -> Unit) {
    val estado by viewModel.eliminar.collectAsState()
    Scaffold(
        topBar = {
            BarraSuperior("Eliminar mi cuenta") {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Text("¿Eliminar tu cuenta?", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Tus datos y los de tu negocio se borrarán 12 días después de confirmar. " +
                    "Si cambias de opinión, inicia sesión antes de esa fecha y cancela la eliminación.",
            )
            Text("No se puede eliminar una cuenta con pedidos pendientes.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = estado.correo,
                onValueChange = viewModel::onCorreoConfirmacion,
                label = { Text("Escribe el correo con el que te registraste") },
                isError = estado.error != null,
                supportingText = estado.error?.let { { Text(it) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = { viewModel.programarEliminacion(onProgramada) },
                enabled = !estado.enviando,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) { Text("Programar eliminación") }
            OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
        }
    }
}
