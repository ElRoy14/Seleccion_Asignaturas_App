package academia.ui.detalle

import academia.ui.comun.textoParaCompartir
import academia.ui.comun.texto
import academia.domain.modelo.DetalleAsignatura
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.content.Intent
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.platform.LocalContext


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleAsignaturaScreen(
    detalle: DetalleAsignatura,
    mensaje: String?,                       // por qué se rechazó la última inscripción
    alInscribir: () -> Unit,
    alRetirar: () -> Unit,
    alVolver: () -> Unit                    // en AppSeleccion será popBackStack()
) {
    val (asignatura, motivos, seleccionada) = detalle
    val contexto = LocalContext.current


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(asignatura.codigo) },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { relleno ->
        Column(
            modifier = Modifier.padding(relleno).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(asignatura.nombre, style = MaterialTheme.typography.headlineSmall)
            Text("${asignatura.creditos} créditos")

            Text("Horario", style = MaterialTheme.typography.titleMedium)
            asignatura.horario.forEach { bloque -> Text(texto(bloque)) }

            Text("Prerrequisitos: ${asignatura.prerrequisitos.joinToString().ifEmpty { "ninguno" }}")
            Text("Correquisitos: ${asignatura.correquisitos.joinToString().ifEmpty { "ninguno" }}")

            if (motivos.isNotEmpty()) {
                Text(motivos.joinToString("\n") { texto(it) }, color = MaterialTheme.colorScheme.error)
            }
            if (mensaje != null) {
                Text("No se pudo inscribir:\n$mensaje", color = MaterialTheme.colorScheme.error)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = alInscribir, enabled = motivos.isEmpty()) { Text("Inscribir") }
                OutlinedButton(onClick = alRetirar, enabled = seleccionada) { Text("Retirar") }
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
