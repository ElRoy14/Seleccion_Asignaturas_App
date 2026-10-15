package academia.ui.lista

import academia.AplicacionSeleccion
import academia.domain.casodeuso.ObservarDisponibilidad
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

class ListaViewModel(observarDisponibilidad: ObservarDisponibilidad) : ViewModel() {

    // vive aquí y no en un remember: así sobrevive a la rotación
    private val verBloqueadas = MutableStateFlow(false)

    // WhileSubscribed(5_000) deja de escuchar a Room si la pantalla no se ve, pero aguanta una rotación
    val uiState: StateFlow<ListaUiState> =
        combine(observarDisponibilidad(), verBloqueadas) { disponibilidad, ver ->
            ListaUiState(
                cargando = false,
                disponibles = disponibilidad.disponibles,
                bloqueadas = disponibilidad.bloqueadas,
                verBloqueadas = ver
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListaUiState())

    fun alCambiarVerBloqueadas(ver: Boolean) {
        verBloqueadas.value = ver
    }

    companion object {
        val Fabrica = viewModelFactory {
            initializer {
                val contenedor = (this[APPLICATION_KEY] as AplicacionSeleccion).contenedor
                ListaViewModel(contenedor.observarDisponibilidad)
            }
        }
    }
}
