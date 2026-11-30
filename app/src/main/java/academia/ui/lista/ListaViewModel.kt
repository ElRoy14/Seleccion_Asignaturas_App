package academia.ui.lista

import academia.AplicacionSeleccion
import academia.domain.casodeuso.ObservarDisponibilidadConCupos
import academia.domain.modelo.DisponibilidadConCupos
import academia.domain.modelo.MotivoDeBloqueo
import academia.ui.comun.coincide
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ListaViewModel(observarDisponibilidadConCupos: ObservarDisponibilidadConCupos) : ViewModel() {

    // vive aquí y no en un remember: así sobrevive a la rotación
    private val verBloqueadas = MutableStateFlow(false)

    // estado de Compose y no StateFlow: el TextField lo lee directo y el cursor no salta;
    // snapshotFlow lo convierte en Flow para filtrar la lista
    var busqueda by mutableStateOf("")
        private set

    // StateFlow y no Flow: siempre tiene un valor actual (la pantalla dibuja al instante) y lo
    // comparte entre colectores, así una rotación no reinicia la fuente de cupos.
    // WhileSubscribed(5_000) deja de escuchar si la pantalla no se ve, pero aguanta una rotación
    val uiState: StateFlow<ListaUiState> =
        combine(observarDisponibilidadConCupos(), verBloqueadas, snapshotFlow { busqueda }) { dato, ver, texto ->
            agrupar(dato, ver, texto)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListaUiState())

    fun alCambiarVerBloqueadas(ver: Boolean) {
        verBloqueadas.value = ver
    }

    fun alCambiarBusqueda(texto: String) {
        busqueda = texto
    }

    companion object {
        val Fabrica = viewModelFactory {
            initializer {
                val contenedor = (this[APPLICATION_KEY] as AplicacionSeleccion).contenedor
                ListaViewModel(contenedor.observarDisponibilidadConCupos)
            }
        }
    }
}

/**
 * Separa lo que ya es del estudiante (inscrito o aprobado) de lo bloqueado por otros motivos,
 * y deja solo lo que coincide con la búsqueda.
 */
internal fun agrupar(dato: DisponibilidadConCupos, verBloqueadas: Boolean, busqueda: String): ListaUiState {
    val (disponibles, bloqueadas) = dato.disponibilidad
    val (yaSuyas, otras) = bloqueadas.partition { (_, motivos) ->
        MotivoDeBloqueo.YaSeleccionada in motivos || MotivoDeBloqueo.YaAprobada in motivos
    }
    return ListaUiState(
        cargando = false,
        inscritas = yaSuyas.filter { MotivoDeBloqueo.YaSeleccionada in it.second }.map { it.first }
            .filter { coincide(it, busqueda) },
        disponibles = disponibles.filter { coincide(it, busqueda) },
        aprobadas = yaSuyas.filter { MotivoDeBloqueo.YaAprobada in it.second }.map { it.first }
            .filter { coincide(it, busqueda) },
        bloqueadas = otras.filter { coincide(it.first, busqueda) },
        cupos = dato.cupos,
        creditosInscritos = dato.disponibilidad.creditosInscritos,
        creditosMaximos = dato.disponibilidad.creditosMaximos,
        verBloqueadas = verBloqueadas,
        buscando = busqueda.isNotBlank()
    )
}
