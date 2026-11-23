package academia.ui.lista

import academia.domain.modelo.Asignatura
import academia.domain.modelo.Cupos
import academia.domain.modelo.MotivoDeBloqueo

/** Todo lo que la pantalla de lista necesita para dibujarse. */
data class ListaUiState(
    val cargando: Boolean = true,
    val disponibles: List<Asignatura> = emptyList(),
    val bloqueadas: List<Pair<Asignatura, List<MotivoDeBloqueo>>> = emptyList(),
    val cupos: Cupos = Cupos.Cargando,
    val creditosInscritos: Int = 0,
    val creditosMaximos: Int = 0,
    val verBloqueadas: Boolean = false
)
