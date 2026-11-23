package academia.ui.lista

import academia.AplicacionSeleccion
import academia.domain.casodeuso.ObservarDisponibilidadConCupos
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

    // StateFlow y no Flow: siempre tiene un valor actual (la pantalla dibuja al instante) y lo
    // comparte entre colectores, así una rotación no reinicia la fuente de cupos.
    // WhileSubscribed(5_000) deja de escuchar si la pantalla no se ve, pero aguanta una rotación
    val uiState: StateFlow<ListaUiState> =
        combine(observarDisponibilidadConCupos(), verBloqueadas) { dato, ver ->
            ListaUiState(
                cargando = false,
                disponibles = dato.disponibilidad.disponibles,
                bloqueadas = dato.disponibilidad.bloqueadas,
                cupos = dato.cupos,
                creditosInscritos = dato.disponibilidad.creditosInscritos,
                creditosMaximos = dato.disponibilidad.creditosMaximos,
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
                ListaViewModel(contenedor.observarDisponibilidadConCupos)
            }
        }
    }
}
