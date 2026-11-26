package academia.ui.detalle

import academia.AplicacionSeleccion
import academia.domain.casodeuso.AprobarAsignatura
import academia.domain.casodeuso.Eliminacion
import academia.domain.casodeuso.EliminarAsignatura
import academia.domain.casodeuso.InscribirAsignatura
import academia.domain.casodeuso.ObservarDetalle
import academia.domain.casodeuso.QuitarAprobada
import academia.domain.casodeuso.RetirarAsignatura
import academia.domain.modelo.Resultado
import academia.ui.comun.texto
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DetalleViewModel(
    estadoGuardado: SavedStateHandle,
    observarDetalle: ObservarDetalle,
    private val inscribirAsignatura: InscribirAsignatura,
    private val retirarAsignatura: RetirarAsignatura,
    private val aprobarAsignatura: AprobarAsignatura,
    private val quitarAprobadaCasoDeUso: QuitarAprobada,
    private val eliminarAsignatura: EliminarAsignatura
) : ViewModel() {

    // Navigation copia los argumentos de la ruta en el SavedStateHandle; la pantalla no pasa el código
    val codigo: String = checkNotNull(estadoGuardado["codigo"])

    private val mensaje = MutableStateFlow<String?>(null)
    private val aviso = MutableStateFlow<String?>(null)
    private val eliminada = MutableStateFlow(false)

    val uiState: StateFlow<DetalleUiState> =
        combine(observarDetalle(codigo), mensaje, aviso, eliminada) { detalle, mensaje, aviso, eliminada ->
            DetalleUiState(cargando = false, detalle = detalle, mensaje = mensaje, aviso = aviso, eliminada = eliminada)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetalleUiState())

    fun inscribir() {
        viewModelScope.launch {
            aviso.value = null
            mensaje.value = when (val resultado = inscribirAsignatura(codigo)) {
                is Resultado.Exito -> null
                is Resultado.Fallo -> "No se pudo inscribir:\n" +
                    resultado.motivos.joinToString("\n") { texto(it) }.ifEmpty { "no existe la asignatura $codigo" }
            }
        }
    }

    fun eliminar() {
        viewModelScope.launch {
            when (val resultado = eliminarAsignatura(codigo)) {
                Eliminacion.Eliminada, Eliminacion.NoExiste -> eliminada.value = true
                is Eliminacion.EsRequisitoDe -> mensaje.value =
                    "No se puede eliminar: es requisito de ${resultado.codigos.joinToString()}"
            }
        }
    }

    fun retirar() {
        viewModelScope.launch {
            mensaje.value = null
            aviso.value = avisoDeRetiradas(retirarAsignatura(codigo))
        }
    }

    fun aprobar() {
        viewModelScope.launch {
            aprobarAsignatura(codigo)
            mensaje.value = null
            aviso.value = null
        }
    }

    fun quitarAprobada() {
        viewModelScope.launch {
            mensaje.value = null
            aviso.value = avisoDeRetiradas(quitarAprobadaCasoDeUso(codigo))
        }
    }

    private fun avisoDeRetiradas(codigos: List<String>): String? = when (codigos.size) {
        0 -> null
        1 -> "También se retiró ${codigos.single()}, que dependía de $codigo"
        else -> "También se retiraron ${codigos.joinToString()}, que dependían de $codigo"
    }

    companion object {
        val Fabrica = viewModelFactory {
            initializer {
                val contenedor = (this[APPLICATION_KEY] as AplicacionSeleccion).contenedor
                DetalleViewModel(
                    createSavedStateHandle(),
                    contenedor.observarDetalle,
                    contenedor.inscribirAsignatura,
                    contenedor.retirarAsignatura,
                    contenedor.aprobarAsignatura,
                    contenedor.quitarAprobada,
                    contenedor.eliminarAsignatura
                )
            }
        }
    }
}
