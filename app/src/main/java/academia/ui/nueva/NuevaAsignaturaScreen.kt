package academia.ui.nueva

import academia.domain.modelo.Dia
import academia.ui.comun.texto
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaAsignaturaScreen(
    uiState: NuevaAsignaturaUiState,       // el borrador y su validación viven en el ViewModel
    eventos: EventosFormulario,
    alCancelar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.editando) "Editar ${uiState.codigo}" else "Nueva asignatura") },
                navigationIcon = {
                    IconButton(onClick = alCancelar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Cancelar")
                    }
                }
            )
        }
    ) { relleno ->
        Column(
            modifier = Modifier
                .padding(relleno)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = uiState.codigo, onValueChange = eventos::alCambiarCodigo,
                label = { Text("Código") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                // al editar no se cambia: la selección y los requisitos de otras lo usan como clave
                enabled = !uiState.editando,
                supportingText = if (uiState.editando) {
                    { Text("El código no se puede cambiar") }
                } else null
            )
            OutlinedTextField(
                value = uiState.nombre, onValueChange = eventos::alCambiarNombre,
                label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.creditos, onValueChange = eventos::alCambiarCreditos,
                label = { Text("Créditos") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            // toda la fila cambia el interruptor, no solo el Switch: es un blanco más fácil de tocar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = uiState.esLaboratorio,
                        role = Role.Switch,
                        onValueChange = eventos::alCambiarLaboratorio
                    )
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Es laboratorio")
                Switch(checked = uiState.esLaboratorio, onCheckedChange = null)
            }
            OutlinedTextField(
                value = uiState.prerrequisitos, onValueChange = eventos::alCambiarPrerrequisitos,
                label = { Text("Prerrequisitos (separados por coma)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.correquisitos, onValueChange = eventos::alCambiarCorrequisitos,
                label = { Text("Correquisitos (separados por coma)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            EditorDeHorario(uiState, eventos)

            if (uiState.mostrarError && uiState.error != null) {
                Text(uiState.error, color = MaterialTheme.colorScheme.error)
            }

            // siempre activo: al pulsarlo con datos incompletos se explica qué falta
            Button(
                onClick = eventos::guardar,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar") }
        }
    }
}

/** Los bloques ya agregados, cada uno con su botón para quitarlo, y la fila para agregar otro. */
@Composable
private fun EditorDeHorario(uiState: NuevaAsignaturaUiState, eventos: EventosFormulario) {
    Text("Horario", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))

    if (uiState.horario.isEmpty()) {
        Text("Sin bloques todavía (el horario es opcional)", style = MaterialTheme.typography.bodySmall)
    }
    uiState.horario.forEach { bloque ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(texto(bloque))
            IconButton(onClick = { eventos.alQuitarBloque(bloque) }) {
                Icon(Icons.Default.Close, contentDescription = "Quitar ${texto(bloque)}")
            }
        }
    }

    val bloque = uiState.bloqueNuevo
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SelectorDeDia(bloque.dia, eventos::alCambiarDiaDelBloque)
        OutlinedTextField(
            value = bloque.inicio, onValueChange = eventos::alCambiarInicioDelBloque,
            label = { Text("Inicio") }, placeholder = { Text("08:00") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = bloque.fin, onValueChange = eventos::alCambiarFinDelBloque,
            label = { Text("Fin") }, placeholder = { Text("10:00") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
        )
    }
    if (bloque.error != null) {
        Text(bloque.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
    OutlinedButton(onClick = eventos::alAgregarBloque, modifier = Modifier.fillMaxWidth()) {
        Text("Agregar bloque")
    }
}

@Composable
private fun SelectorDeDia(dia: Dia, alElegir: (Dia) -> Unit) {
    // abrir o cerrar el menú es estado de la pantalla, no del formulario: basta un remember
    var abierto by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { abierto = true }) {
            Text(texto(dia))
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            Dia.entries.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(texto(opcion)) },
                    onClick = {
                        alElegir(opcion)
                        abierto = false
                    }
                )
            }
        }
    }
}
