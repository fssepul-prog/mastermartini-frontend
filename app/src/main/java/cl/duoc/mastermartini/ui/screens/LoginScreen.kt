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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.viewmodel.SesionViewModel

// Inicio de sesión opcional: se llega desde el Perfil o al intentar comprar.
@Composable
fun LoginScreen(viewModel: SesionViewModel, onIngreso: (Rol) -> Unit, onCrearCuenta: () -> Unit, onVolver: () -> Unit) {
    val estado by viewModel.login.collectAsState()
    Scaffold(
        topBar = {
            BarraSuperior("Iniciar sesión") {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Inicia sesión para comprar y ver tus pedidos.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = estado.correo,
                onValueChange = viewModel::onCorreo,
                label = { Text("Correo electrónico") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = estado.clave,
                onValueChange = viewModel::onClave,
                label = { Text("Contraseña") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )
            estado.error?.let { MensajeError(it) }
            Button(
                onClick = { viewModel.iniciarSesion(onIngreso) },
                enabled = !estado.enviando,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) {
                if (estado.enviando) CircularProgressIndicator(modifier = Modifier.height(24.dp)) else Text("Iniciar sesión")
            }
            TextButton(onClick = onCrearCuenta, modifier = Modifier.fillMaxWidth()) { Text("¿No tienes cuenta? Crea una") }
        }
    }
}

// Mensaje de error con ícono, para no depender solo del color.
@Composable
fun MensajeError(texto: String) {
    androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
        Text(texto, color = MaterialTheme.colorScheme.error)
    }
}
