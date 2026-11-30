package academia.ui

import academia.ui.detalle.DetalleAsignaturaScreen
import academia.ui.detalle.DetalleViewModel
import academia.ui.lista.ListaAsignaturasScreen
import academia.ui.lista.ListaViewModel
import academia.ui.nueva.NuevaAsignaturaScreen
import academia.ui.nueva.NuevaAsignaturaViewModel
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

/**
 * Raíz de la app: solo navegación. El estado ya no vive aquí sino en un ViewModel por
 * pantalla, que lo lee de Room.
 */
@Composable
fun AppSeleccion() {
    // un solo NavController; las pantallas no lo reciben, solo avisan con eventos
    val navegador = rememberNavController()

    NavHost(navController = navegador, startDestination = "lista") {

        composable("lista") {
            // viewModel() dentro de composable(): el ViewModel vive lo que viva esta entrada de la pila
            val vm: ListaViewModel = viewModel(factory = ListaViewModel.Fabrica)
            val uiState by vm.uiState.collectAsStateWithLifecycle()

            ListaAsignaturasScreen(
                uiState = uiState,
                busqueda = vm.busqueda,
                alCambiarBusqueda = vm::alCambiarBusqueda,
                alCambiarVerBloqueadas = vm::alCambiarVerBloqueadas,
                alAgregar = { navegador.navigate("nueva") },
                alAbrir = { asignatura -> navegador.navigate("detalle/${asignatura.codigo}") }
            )
        }

        // la misma pantalla sirve para crear y para editar; el ViewModel sabe cuál por la ruta
        composable("nueva") { Formulario(navegador) }
        composable(
            route = "editar/{codigo}",
            arguments = listOf(navArgument("codigo") { type = NavType.StringType })
        ) { Formulario(navegador) }

        // el código viaja como argumento real de la ruta; DetalleViewModel lo lee del SavedStateHandle
        composable(
            route = "detalle/{codigo}",
            arguments = listOf(navArgument("codigo") { type = NavType.StringType })
        ) {
            val vm: DetalleViewModel = viewModel(factory = DetalleViewModel.Fabrica)
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            val detalle = uiState.detalle

            // eliminar termina en una corrutina; al confirmarse, se regresa a la lista
            LaunchedEffect(uiState.eliminada) {
                if (uiState.eliminada) navegador.popBackStack()
            }

            when {
                uiState.cargando || uiState.eliminada -> Unit
                detalle == null -> Text("No existe la asignatura ${vm.codigo}")
                else -> DetalleAsignaturaScreen(
                    detalle = detalle,
                    mensaje = uiState.mensaje,
                    aviso = uiState.aviso,
                    alInscribir = vm::inscribir,
                    alRetirar = vm::retirar,
                    alAprobar = vm::aprobar,
                    alQuitarAprobada = vm::quitarAprobada,
                    alEditar = { navegador.navigate("editar/${vm.codigo}") },
                    alEliminar = vm::eliminar,
                    alVolver = { navegador.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun Formulario(navegador: NavController) {
    val vm: NuevaAsignaturaViewModel = viewModel(factory = NuevaAsignaturaViewModel.Fabrica)
    val uiState = vm.uiState

    // el guardado termina en una corrutina; al confirmarse, se regresa a la pantalla anterior
    LaunchedEffect(uiState.guardada) {
        if (uiState.guardada) navegador.popBackStack()
    }

    NuevaAsignaturaScreen(
        uiState = uiState,
        eventos = vm,
        alCancelar = { navegador.popBackStack() }
    )
}
