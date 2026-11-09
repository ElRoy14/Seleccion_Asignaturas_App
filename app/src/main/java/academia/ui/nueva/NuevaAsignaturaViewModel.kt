package academia.ui.nueva

import academia.AplicacionSeleccion
import academia.domain.casodeuso.CrearAsignatura
import academia.domain.casodeuso.ObservarCatalogo
import academia.domain.modelo.Asignatura
import academia.domain.modelo.Teorica
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.launch

class NuevaAsignaturaViewModel(
    observarCatalogo: ObservarCatalogo,
    private val crearAsignatura: CrearAsignatura
) : ViewModel() {

    // se llena desde Room; hace falta para detectar códigos repetidos y prerrequisitos inexistentes
    private var catalogo: List<Asignatura> = emptyList()

    // estado de Compose y no StateFlow: un TextField alimentado de forma asíncrona salta el cursor
    var uiState by mutableStateOf(validado(NuevaAsignaturaUiState()))
        private set

    init {
        viewModelScope.launch {
            observarCatalogo().collect {
                catalogo = it
                uiState = validado(uiState)
            }
        }
    }

    fun alCambiarCodigo(texto: String) { uiState = validado(uiState.copy(codigo = texto)) }
    fun alCambiarNombre(texto: String) { uiState = validado(uiState.copy(nombre = texto)) }
    fun alCambiarCreditos(texto: String) { uiState = validado(uiState.copy(creditos = texto)) }
    fun alCambiarPrerrequisitos(texto: String) { uiState = validado(uiState.copy(prerrequisitos = texto)) }

    fun guardar() {
        val borrador = uiState
        if (borrador.error != null) {
            uiState = borrador.copy(mostrarError = true)
            return
        }
        // !! es seguro: sin error, los créditos ya se validaron como número
        val nueva = Teorica(
            codigoLimpio(borrador), borrador.nombre.trim(), borrador.creditos.toIntOrNull()!!,
            listaDePrerrequisitos(borrador)
        )
        viewModelScope.launch {
            uiState = if (crearAsignatura(nueva)) {
                uiState.copy(guardada = true)
            } else {
                // otra pantalla pudo crearla entre la validación y el guardado
                uiState.copy(error = "Ya existe la asignatura ${nueva.codigo}", mostrarError = true)
            }
        }
    }

    private fun codigoLimpio(borrador: NuevaAsignaturaUiState) = borrador.codigo.trim().uppercase()

    private fun listaDePrerrequisitos(borrador: NuevaAsignaturaUiState) =
        borrador.prerrequisitos.split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }

    /** Validación del formulario, fuera del Composable. */
    private fun validado(borrador: NuevaAsignaturaUiState): NuevaAsignaturaUiState {
        val codigo = codigoLimpio(borrador)
        val creditos = borrador.creditos.toIntOrNull()
        val error = when {
            codigo.isEmpty() -> "Escribe el código"
            "/" in codigo -> "El código no puede llevar '/'"
            catalogo.any { it.codigo == codigo } -> "Ya existe la asignatura $codigo"
            borrador.nombre.isBlank() -> "Escribe el nombre"
            creditos == null || creditos !in 1..6 -> "Los créditos deben ser un número del 1 al 6"
            listaDePrerrequisitos(borrador).any { p -> catalogo.none { it.codigo == p } } ->
                "Algún prerrequisito no existe en el catálogo"
            else -> null
        }
        return borrador.copy(error = error)
    }

    companion object {
        val Fabrica = viewModelFactory {
            initializer {
                val contenedor = (this[APPLICATION_KEY] as AplicacionSeleccion).contenedor
                NuevaAsignaturaViewModel(contenedor.observarCatalogo, contenedor.crearAsignatura)
            }
        }
    }
}
