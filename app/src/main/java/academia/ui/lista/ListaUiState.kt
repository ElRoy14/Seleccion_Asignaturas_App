package academia.ui.lista

import academia.domain.modelo.Asignatura
import academia.domain.modelo.Cupos
import academia.domain.modelo.MotivoDeBloqueo

/**
 * Todo lo que la pantalla de lista necesita para dibujarse, ya agrupado y filtrado por la
 * búsqueda.
 */
data class ListaUiState(
    val cargando: Boolean = true,
    val inscritas: List<Asignatura> = emptyList(),
    val disponibles: List<Asignatura> = emptyList(),
    val aprobadas: List<Asignatura> = emptyList(),
    /** Bloqueadas por otro motivo que no sea estar ya inscrita o aprobada. */
    val bloqueadas: List<Pair<Asignatura, List<MotivoDeBloqueo>>> = emptyList(),
    val cupos: Cupos = Cupos.Cargando,
    val creditosInscritos: Int = 0,
    val creditosMaximos: Int = 0,
    val verBloqueadas: Boolean = false,
    /** true si hay texto de búsqueda: cambia el mensaje cuando no hay resultados. */
    val buscando: Boolean = false
) {
    val sinResultados: Boolean
        get() = inscritas.isEmpty() && disponibles.isEmpty() &&
            (!verBloqueadas || (aprobadas.isEmpty() && bloqueadas.isEmpty()))
}
