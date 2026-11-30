package academia.ui.detalle

import academia.ui.comun.textoParaCompartir
import academia.ui.comun.texto
import academia.ui.comun.textoCreditos
import academia.ui.comun.textoTipo
import academia.domain.modelo.DetalleAsignatura
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import academia.domain.modelo.MotivoDeBloqueo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.content.Intent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.platform.LocalContext


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleAsignaturaScreen(
    detalle: DetalleAsignatura,
    mensaje: String?,                       // por qué se rechazó la última acción
    aviso: String?,                         // lo que pasó además de lo pedido
    alInscribir: () -> Unit,
    alRetirar: () -> Unit,
    alAprobar: () -> Unit,
    alQuitarAprobada: () -> Unit,
    alEditar: () -> Unit,
    alEliminar: () -> Unit,
    alVolver: () -> Unit                    // en AppSeleccion será popBackStack()
) {
    val (asignatura, motivos, seleccionada, aprobada, cuposLibres) = detalle
    val contexto = LocalContext.current
    // si el diálogo está abierto es estado de esta pantalla, no del ViewModel
    var confirmandoEliminar by remember { mutableStateOf(false) }

    if (confirmandoEliminar) {
        AlertDialog(
            onDismissRequest = { confirmandoEliminar = false },
            title = { Text("¿Eliminar ${asignatura.codigo}?") },
            text = { Text("Se quita del catálogo junto con lo que tengas registrado de ella. No se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmandoEliminar = false
                    alEliminar()
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmandoEliminar = false }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(asignatura.codigo) },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = alEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = { confirmandoEliminar = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar")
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
            Text(asignatura.nombre, style = MaterialTheme.typography.headlineSmall)
            Text("${textoTipo(asignatura)} · ${textoCreditos(asignatura.creditos)}")
            if (cuposLibres != null) {
                Text(if (cuposLibres == 1) "1 cupo libre" else "$cuposLibres cupos libres")
            }

            Text("Horario", style = MaterialTheme.typography.titleMedium)
            if (asignatura.horario.isEmpty()) {
                Text("Sin definir", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            asignatura.horario.forEach { bloque -> Text(texto(bloque)) }

            Text("Prerrequisitos: ${asignatura.prerrequisitos.joinToString().ifEmpty { "ninguno" }}")
            Text("Correquisitos: ${asignatura.correquisitos.joinToString().ifEmpty { "ninguno" }}")

            // aprobada o inscrita es el estado de la asignatura, no un error: va aparte y sin rojo
            when {
                aprobada -> Text("Aprobada", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
                seleccionada -> Text("Inscrita en este período", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
            }
            val bloqueos = motivos.filterNot { it == MotivoDeBloqueo.YaAprobada || it == MotivoDeBloqueo.YaSeleccionada }
            if (bloqueos.isNotEmpty()) {
                Text(bloqueos.joinToString("\n") { texto(it) }, color = MaterialTheme.colorScheme.error)
            }
            if (mensaje != null) {
                Text(mensaje, color = MaterialTheme.colorScheme.error)
            }
            if (aviso != null) {
                Text(aviso, color = MaterialTheme.colorScheme.primary)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = alInscribir, enabled = motivos.isEmpty()) { Text("Inscribir") }
                OutlinedButton(onClick = alRetirar, enabled = seleccionada) { Text("Retirar") }
            }
            if (aprobada) {
                TextButton(onClick = alQuitarAprobada) { Text("Quitar de aprobadas") }
            } else {
                TextButton(onClick = alAprobar) { Text("Marcar como aprobada") }
            }
            OutlinedButton(
                onClick = {
                    /* Un intent explicito sabe exactamente que componente de la aplicación va a abrir.
                       Un intent implicito solo declara lo que se hará y deja que android que aplicación 
                       puede resolver esa acción.*/
                    val enviar = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, textoParaCompartir(asignatura))
                    }
                    contexto.startActivity(Intent.createChooser(enviar, "Compartir asignatura"))
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Compartir") }
            
        }
    }
}
