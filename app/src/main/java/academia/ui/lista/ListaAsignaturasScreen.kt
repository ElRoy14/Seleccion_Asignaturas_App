package academia.ui.lista

import academia.domain.modelo.Asignatura
import academia.domain.modelo.Cupos
import academia.ui.comun.texto
import academia.ui.comun.textoCreditos
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)   // TopAppBar todavía es experimental en material3
@Composable
fun ListaAsignaturasScreen(
    uiState: ListaUiState,
    busqueda: String,
    alCambiarBusqueda: (String) -> Unit,
    alCambiarVerBloqueadas: (Boolean) -> Unit,
    alAgregar: () -> Unit,
    alAbrir: (Asignatura) -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Asignaturas") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = alAgregar) {
                Icon(Icons.Default.Add, contentDescription = "Agregar asignatura")
            }
        }
    ) { relleno ->
        // el contenido recibe el PaddingValues del Scaffold para no quedar debajo de la topBar;
        // abajo se suma el alto del botón + para que no tape la última fila
        LazyColumn(
            contentPadding = PaddingValues(
                top = relleno.calculateTopPadding(),
                bottom = relleno.calculateBottomPadding() + 88.dp
            )
        ) {

            // la primera lectura de Room es asíncrona: mientras llega, una barra de progreso
            if (uiState.cargando) {
                item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                return@LazyColumn
            }

            item { ResumenDeCreditos(uiState) }
            item { CampoDeBusqueda(busqueda, alCambiarBusqueda) }
            item { InterruptorVerBloqueadas(uiState.verBloqueadas, alCambiarVerBloqueadas) }

            if (uiState.cupos == Cupos.NoDisponibles) {
                item {
                    Text(
                        "No se pudieron cargar los cupos. Vuelve a abrir la lista para reintentar.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }

            seccion("Inscritas en este período", uiState.inscritas) { asignatura ->
                FilaDeAsignatura(asignatura, textoCreditos(asignatura.creditos), alAbrir)
            }
            seccion("Disponibles", uiState.disponibles) { asignatura ->
                val detalle = listOfNotNull(textoCreditos(asignatura.creditos), textoDeCupos(uiState.cupos, asignatura.codigo))
                FilaDeAsignatura(asignatura, detalle.joinToString(" · "), alAbrir)
            }
            if (uiState.verBloqueadas) {
                seccion("Aprobadas", uiState.aprobadas) { asignatura ->
                    FilaDeAsignatura(asignatura, textoCreditos(asignatura.creditos), alAbrir)
                }
                seccion("Bloqueadas", uiState.bloqueadas) { (asignatura, motivos) ->
                    FilaDeAsignatura(asignatura, motivos.joinToString { texto(it) }, alAbrir, esBloqueo = true)
                }
            }

            item { MensajeSiNoHayNada(uiState) }
        }
    }
}

/** Un título y sus filas; si la lista está vacía no se dibuja nada, ni el título. */
private fun <T> LazyListScope.seccion(titulo: String, filas: List<T>, fila: @Composable (T) -> Unit) {
    if (filas.isEmpty()) return
    item {
        Text(
            titulo,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
        )
    }
    items(filas) { fila(it) }
}

@Composable
private fun FilaDeAsignatura(
    asignatura: Asignatura,
    detalle: String,
    alAbrir: (Asignatura) -> Unit,
    esBloqueo: Boolean = false
) {
    ListItem(
        headlineContent = { Text("${asignatura.codigo} · ${asignatura.nombre}") },
        supportingContent = {
            Text(detalle, color = if (esBloqueo) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
        },
        modifier = Modifier.clickable { alAbrir(asignatura) }
    )
    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
}

@Composable
private fun ResumenDeCreditos(uiState: ListaUiState) {
    if (uiState.creditosMaximos <= 0) return
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            "Créditos inscritos: ${uiState.creditosInscritos} de ${uiState.creditosMaximos}",
            style = MaterialTheme.typography.titleSmall
        )
        LinearProgressIndicator(
            progress = { uiState.creditosInscritos.toFloat() / uiState.creditosMaximos },
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            trackColor = MaterialTheme.colorScheme.primaryContainer
        )
    }
}

@Composable
private fun CampoDeBusqueda(busqueda: String, alCambiar: (String) -> Unit) {
    OutlinedTextField(
        value = busqueda,
        onValueChange = alCambiar,
        placeholder = { Text("Buscar por código o nombre") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = {
            if (busqueda.isNotEmpty()) {
                IconButton(onClick = { alCambiar("") }) {
                    Icon(Icons.Default.Close, contentDescription = "Borrar búsqueda")
                }
            }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
    )
}

@Composable
private fun InterruptorVerBloqueadas(ver: Boolean, alCambiar: (Boolean) -> Unit) {
    // toda la fila cambia el interruptor, no solo el Switch: es un blanco más fácil de tocar
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = ver, role = Role.Switch, onValueChange = alCambiar)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Ver aprobadas y bloqueadas")
        Switch(checked = ver, onCheckedChange = null)
    }
}

@Composable
private fun MensajeSiNoHayNada(uiState: ListaUiState) {
    val mensaje = when {
        !uiState.sinResultados -> return
        uiState.buscando -> "Ninguna asignatura coincide con la búsqueda."
        uiState.verBloqueadas -> "El catálogo está vacío. Agrega una asignatura con el botón +."
        else -> "No hay asignaturas disponibles por ahora. Activa «Ver aprobadas y bloqueadas» para ver por qué."
    }
    Text(
        mensaje,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
    )
}

/** null mientras no hay dato de cupos para esa asignatura: la fila muestra solo los créditos. */
private fun textoDeCupos(cupos: Cupos, codigo: String): String? = when (cupos) {
    Cupos.Cargando, Cupos.NoDisponibles -> null
    is Cupos.EnVivo -> when (val libres = cupos.de(codigo)) {
        null -> null
        0 -> "Sin cupos"
        1 -> "1 cupo"
        else -> "$libres cupos"
    }
}
