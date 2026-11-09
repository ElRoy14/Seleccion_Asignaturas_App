package academia.ui.nueva

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaAsignaturaScreen(
    uiState: NuevaAsignaturaUiState,       // el borrador y su validación viven en NuevaAsignaturaViewModel
    alCambiarCodigo: (String) -> Unit,
    alCambiarNombre: (String) -> Unit,
    alCambiarCreditos: (String) -> Unit,
    alCambiarPrerrequisitos: (String) -> Unit,
    alGuardar: () -> Unit,
    alCancelar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nueva asignatura") },
                navigationIcon = {
                    IconButton(onClick = alCancelar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cancelar")
                    }
                }
            )
        }
    ) { relleno ->
        Column(
            modifier = Modifier.padding(relleno).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = uiState.codigo, onValueChange = alCambiarCodigo,
                label = { Text("Código") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.nombre, onValueChange = alCambiarNombre,
                label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.creditos, onValueChange = alCambiarCreditos,
                label = { Text("Créditos") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = uiState.prerrequisitos, onValueChange = alCambiarPrerrequisitos,
                label = { Text("Prerrequisitos (separados por coma)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.mostrarError && uiState.error != null) {
                Text(uiState.error, color = MaterialTheme.colorScheme.error)
            }

            // siempre activo: al pulsarlo con datos incompletos se explica qué falta
            Button(
                onClick = alGuardar,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar") }
        }
    }
}
