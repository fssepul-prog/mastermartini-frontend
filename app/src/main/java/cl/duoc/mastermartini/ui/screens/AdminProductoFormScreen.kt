package cl.duoc.mastermartini.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.mastermartini.data.model.lineasDeNegocio
import cl.duoc.mastermartini.data.model.sellosDisponibles
import cl.duoc.mastermartini.ui.components.BarraSuperior
import cl.duoc.mastermartini.ui.components.ImagenRemota
import cl.duoc.mastermartini.viewmodel.AdminProductosViewModel
import cl.duoc.mastermartini.viewmodel.FotoElegida

// Formulario para crear o editar un producto. Las reglas son las mismas que valida ms-catalogo.
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AdminProductoFormScreen(viewModel: AdminProductosViewModel, onGuardado: () -> Unit, onVolver: () -> Unit) {
    val f by viewModel.formulario.collectAsState()
    val categorias = viewModel.estado.collectAsState().value.categorias
    val contexto = LocalContext.current
    val editando = f.original != null

    // Selector de fotos de Android: no pide permisos de almacenamiento.
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        val bytes = contexto.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@rememberLauncherForActivityResult
        viewModel.onFoto(FotoElegida(bytes, contexto.contentResolver.getType(uri).orEmpty()))
    }

    Scaffold(
        topBar = {
            BarraSuperior(if (editando) "Editar ${f.codigo}" else "Nuevo producto") {
                IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
            }
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // El código identifica al producto: no se cambia al editar.
            Campo("Código (ej: CRE-17)", f.codigo, viewModel::onCodigo, f.errores["codigo"], habilitado = !editando)
            Campo("Nombre", f.nombre, viewModel::onNombre, f.errores["nombre"])
            var abierto by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = abierto, onExpandedChange = { abierto = it }) {
                OutlinedTextField(
                    value = f.categoria,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(abierto) },
                    isError = f.errores["categoria"] != null,
                    supportingText = f.errores["categoria"]?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                )
                ExposedDropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                    categorias.forEach { c ->
                        DropdownMenuItem(text = { Text(c) }, onClick = {
                            viewModel.onCategoria(c)
                            abierto = false
                        })
                    }
                }
            }
            Campo("Formato de venta (ej: 12 x 1 L)", f.formato, viewModel::onFormato, f.errores["formato"])
            Campo("Precio referencial en pesos", f.precio, viewModel::onPrecio, f.errores["precio"], KeyboardType.Number)

            Text("Líneas de negocio", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                lineasDeNegocio.forEach { (codigo, nombre) ->
                    FilterChip(selected = codigo in f.lineas, onClick = { viewModel.onLinea(codigo) }, label = { Text(nombre) })
                }
            }
            f.errores["lineas"]?.let { MensajeError(it) }

            Text("Sellos (opcional)", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                sellosDisponibles.forEach { s -> FilterChip(selected = s in f.sellos, onClick = { viewModel.onSello(s) }, label = { Text(s) }) }
            }

            Text("Foto (opcional, JPG o PNG hasta 2 MB)", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                val nueva = remember(f.foto) { f.foto?.let { BitmapFactory.decodeByteArray(it.bytes, 0, it.bytes.size)?.asImageBitmap() } }
                val miniatura = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp))
                if (nueva != null) Image(nueva, contentDescription = "Foto elegida", contentScale = ContentScale.Crop, modifier = miniatura)
                else ImagenRemota(f.original?.imagenUrl(), "Foto actual", miniatura)
                OutlinedButton(onClick = { elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    Text(if (f.foto == null) "Elegir foto" else "Cambiar foto")
                }
            }
            f.errores["foto"]?.let { MensajeError(it) }
            f.errores["general"]?.let { MensajeError(it) }

            Button(
                onClick = { viewModel.guardar(onGuardado) },
                enabled = !f.enviando,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) { Text(if (editando) "Guardar cambios" else "Crear producto") }
        }
    }
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text,
    habilitado: Boolean = true,
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        enabled = habilitado,
        trailingIcon = error?.let { { Icon(Icons.Default.Warning, contentDescription = "Error", tint = MaterialTheme.colorScheme.error) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        modifier = Modifier.fillMaxWidth().padding(0.dp),
    )
}
