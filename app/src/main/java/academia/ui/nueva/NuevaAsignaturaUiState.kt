package academia.ui.nueva

import academia.domain.modelo.Bloque
import academia.domain.modelo.Dia

/**
 * Borrador del formulario tal como lo escribe el usuario (todo texto), el primer error de
 * validación si lo hay, y si ya se guardó (la pantalla entonces regresa).
 *
 * El error se calcula siempre, pero solo se muestra desde el primer intento de guardar:
 * un formulario recién abierto no debe aparecer en rojo.
 */
data class NuevaAsignaturaUiState(
    /** true si se está editando una asignatura existente: el código no se puede cambiar. */
    val editando: Boolean = false,
    val codigo: String = "",
    val nombre: String = "",
    val creditos: String = "",
    val esLaboratorio: Boolean = false,
    val prerrequisitos: String = "",
    val correquisitos: String = "",
    val horario: List<Bloque> = emptyList(),
    val bloqueNuevo: BloqueEnEdicion = BloqueEnEdicion(),
    val error: String? = null,
    val mostrarError: Boolean = false,
    val guardada: Boolean = false
)

/** El bloque de horario que se está armando antes de pulsar "Agregar". */
data class BloqueEnEdicion(
    val dia: Dia = Dia.LUNES,
    val inicio: String = "",
    val fin: String = "",
    val error: String? = null
)

/** Lo que la pantalla del formulario puede pedir. Lo implementa el ViewModel. */
interface EventosFormulario {
    fun alCambiarCodigo(texto: String)
    fun alCambiarNombre(texto: String)
    fun alCambiarCreditos(texto: String)
    fun alCambiarLaboratorio(esLaboratorio: Boolean)
    fun alCambiarPrerrequisitos(texto: String)
    fun alCambiarCorrequisitos(texto: String)
    fun alCambiarDiaDelBloque(dia: Dia)
    fun alCambiarInicioDelBloque(texto: String)
    fun alCambiarFinDelBloque(texto: String)
    fun alAgregarBloque()
    fun alQuitarBloque(bloque: Bloque)
    fun guardar()
}
