package academia.ui.lista

import academia.ui.comun.texto
import academia.domain.modelo.Asignatura
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalMaterial3Api::class)   // TopAppBar todavía es experimental en material3
@Composable
fun ListaAsignaturasScreen(
    uiState: ListaUiState,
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
    // el contenido recibe el PaddingValues del Scaffold para no quedar debajo de la topBar
            LazyColumn(contentPadding = relleno) {

                        // la primera lectura de Room es asíncrona: mientras llega, una barra de progreso
                        if (uiState.cargando) {
                            item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Ver bloqueadas")
                                Switch(checked = uiState.verBloqueadas, onCheckedChange = alCambiarVerBloqueadas)
                            }
                        }

                        items(uiState.disponibles) { asignatura ->
                            ListItem(
                                headlineContent = { Text("${asignatura.codigo} · ${asignatura.nombre}") },
                                supportingContent = { Text("${asignatura.creditos} créditos") },
                                modifier = Modifier.clickable { alAbrir(asignatura) }
                            )
                        }

                        if (uiState.verBloqueadas) {
                            items(uiState.bloqueadas) { (asignatura, motivos) ->
                                ListItem(
                                    headlineContent = { Text("${asignatura.codigo} · ${asignatura.nombre}") },
                                    supportingContent = { Text(motivos.joinToString { texto(it) }) },
                                    modifier = Modifier.clickable { alAbrir(asignatura) }
                                )
                            }
                        }
                    }
        }
    }
