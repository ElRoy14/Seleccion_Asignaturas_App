package academia.ui.nueva

import academia.AplicacionSeleccion
import academia.domain.casodeuso.CrearAsignatura
import academia.domain.casodeuso.ObservarCatalogo
import academia.domain.modelo.Asignatura
import academia.domain.modelo.Bloque
import academia.domain.modelo.Dia
import academia.domain.modelo.Laboratorio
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
import java.time.LocalTime

class NuevaAsignaturaViewModel(
    observarCatalogo: ObservarCatalogo,
    private val crearAsignatura: CrearAsignatura
) : ViewModel(), EventosFormulario {

    // se llena desde Room; hace falta para detectar códigos repetidos y requisitos inexistentes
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

    override fun alCambiarCodigo(texto: String) { uiState = validado(uiState.copy(codigo = texto)) }
    override fun alCambiarNombre(texto: String) { uiState = validado(uiState.copy(nombre = texto)) }
    override fun alCambiarCreditos(texto: String) { uiState = validado(uiState.copy(creditos = texto)) }
    override fun alCambiarLaboratorio(esLaboratorio: Boolean) { uiState = uiState.copy(esLaboratorio = esLaboratorio) }
    override fun alCambiarPrerrequisitos(texto: String) { uiState = validado(uiState.copy(prerrequisitos = texto)) }
    override fun alCambiarCorrequisitos(texto: String) { uiState = validado(uiState.copy(correquisitos = texto)) }

    override fun alCambiarDiaDelBloque(dia: Dia) { editarBloque { copy(dia = dia, error = null) } }
    override fun alCambiarInicioDelBloque(texto: String) { editarBloque { copy(inicio = texto, error = null) } }
    override fun alCambiarFinDelBloque(texto: String) { editarBloque { copy(fin = texto, error = null) } }

    override fun alAgregarBloque() {
        val enEdicion = uiState.bloqueNuevo
        val inicio = leerHora(enEdicion.inicio)
        val fin = leerHora(enEdicion.fin)
        val error = when {
            inicio == null || fin == null -> "Escribe las horas como 08:00 o 0800"
            inicio >= fin -> "La hora de fin debe ser después de la de inicio"
            else -> null
        }
        if (error != null) {
            editarBloque { copy(error = error) }
            return
        }
        val bloque = Bloque(enEdicion.dia, inicio!!, fin!!)
        if (uiState.horario.any { it.chocaCon(bloque) }) {
            editarBloque { copy(error = "Ese bloque se cruza con otro del mismo horario") }
            return
        }
        // el día se conserva: lo habitual es agregar varios bloques seguidos con horas distintas
        uiState = uiState.copy(
            horario = (uiState.horario + bloque).sortedWith(compareBy({ it.dia }, { it.inicio })),
            bloqueNuevo = BloqueEnEdicion(dia = enEdicion.dia)
        )
    }

    override fun alQuitarBloque(bloque: Bloque) {
        uiState = uiState.copy(horario = uiState.horario - bloque)
    }

    override fun guardar() {
        val borrador = uiState
        if (borrador.error != null) {
            uiState = borrador.copy(mostrarError = true)
            return
        }
        val nueva = construir(borrador)
        viewModelScope.launch {
            uiState = if (crearAsignatura(nueva)) {
                uiState.copy(guardada = true)
            } else {
                // otra pantalla pudo crearla entre la validación y el guardado
                uiState.copy(error = "Ya existe la asignatura ${nueva.codigo}", mostrarError = true)
            }
        }
    }

    private fun editarBloque(cambio: BloqueEnEdicion.() -> BloqueEnEdicion) {
        uiState = uiState.copy(bloqueNuevo = uiState.bloqueNuevo.cambio())
    }

    private fun construir(borrador: NuevaAsignaturaUiState): Asignatura {
        val codigo = codigoLimpio(borrador)
        val nombre = borrador.nombre.trim()
        // !! es seguro: sin error, los créditos ya se validaron como número
        val creditos = borrador.creditos.toIntOrNull()!!
        val prerrequisitos = listaDeCodigos(borrador.prerrequisitos)
        val correquisitos = listaDeCodigos(borrador.correquisitos)
        return if (borrador.esLaboratorio) {
            Laboratorio(codigo, nombre, creditos, prerrequisitos, correquisitos, borrador.horario)
        } else {
            Teorica(codigo, nombre, creditos, prerrequisitos, correquisitos, borrador.horario)
        }
    }

    private fun codigoLimpio(borrador: NuevaAsignaturaUiState) = borrador.codigo.trim().uppercase()

    private fun listaDeCodigos(texto: String) =
        texto.split(",")
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }
            .distinct()

    /** Validación del formulario, fuera del Composable. */
    private fun validado(borrador: NuevaAsignaturaUiState): NuevaAsignaturaUiState {
        val codigo = codigoLimpio(borrador)
        val creditos = borrador.creditos.toIntOrNull()
        val prerrequisitos = listaDeCodigos(borrador.prerrequisitos)
        val correquisitos = listaDeCodigos(borrador.correquisitos)
        val error = when {
            codigo.isEmpty() -> "Escribe el código"
            "/" in codigo -> "El código no puede llevar '/'"
            catalogo.any { it.codigo == codigo } -> "Ya existe la asignatura $codigo"
            borrador.nombre.isBlank() -> "Escribe el nombre"
            creditos == null || creditos !in 1..6 -> "Los créditos deben ser un número del 1 al 6"
            codigo in prerrequisitos || codigo in correquisitos -> "Una asignatura no puede ser requisito de sí misma"
            prerrequisitos.any { p -> catalogo.none { it.codigo == p } } -> "Algún prerrequisito no existe en el catálogo"
            correquisitos.any { c -> catalogo.none { it.codigo == c } } -> "Algún correquisito no existe en el catálogo"
            prerrequisitos.any { it in correquisitos } -> "Un código no puede ser prerrequisito y correquisito a la vez"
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

/**
 * Lee una hora escrita a mano: "8", "08", "8:30", "08:30", "830" o "0830".
 * Devuelve null si no es una hora válida.
 */
internal fun leerHora(texto: String): LocalTime? {
    // con "830" la regex prueba "83" como hora, no le alcanzan los minutos y retrocede a 8 y 30
    val partes = Regex("""^(\d{1,2}):?(\d{2})?$""").matchEntire(texto.trim())?.groupValues ?: return null
    val horas = partes[1].toInt()
    val minutos = partes[2].ifEmpty { "0" }.toInt()
    return if (horas in 0..23 && minutos in 0..59) LocalTime.of(horas, minutos) else null
}
