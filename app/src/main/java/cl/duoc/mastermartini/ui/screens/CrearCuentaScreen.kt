package cl.duoc.mastermartini.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.Rol
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.viewmodel.AdminCuentasViewModel

// Formulario del administrador para crear cuentas de cualquier rol; mismo estilo de errores que el registro.
@Composable
fun CrearCuentaScreen(viewModel: AdminCuentasViewModel, onCreada: () -> Unit, onVolver: () -> Unit) {
    val f by viewModel.formulario.collectAsState()
    Scaffold(
        topBar = {
            BarraSuperior("Crear cuenta") {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CampoCuenta("Nombre completo", f.nombre, viewModel::onNombre, f.errores["nombre"])
            CampoCuenta("Correo electrónico", f.correo, viewModel::onCorreo, f.errores["correo"], KeyboardType.Email)
            CampoCuenta("Teléfono (opcional)", f.telefono, viewModel::onTelefono, f.errores["telefono"], KeyboardType.Phone)
            CampoCuenta("Contraseña inicial", f.clave, viewModel::onClave, f.errores["clave"], KeyboardType.Password, oculto = true)
            Text("Rol", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Rol.entries.forEach { rol ->
                    FilterChip(selected = f.rol == rol, onClick = { viewModel.onRol(rol) }, label = { Text(nombreRol(rol)) })
                }
            }
            f.errores["general"]?.let { MensajeError(it) }
            Button(
                onClick = { viewModel.crearCuenta(onCreada) },
                enabled = !f.enviando,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) { Text("Crear cuenta") }
        }
    }
}

@Composable
private fun CampoCuenta(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text,
    oculto: Boolean = false,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        trailingIcon = error?.let { { Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        visualTransformation = if (oculto) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth(),
    )
}
