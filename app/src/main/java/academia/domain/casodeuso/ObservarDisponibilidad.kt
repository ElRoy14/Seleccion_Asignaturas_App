package academia.domain.casodeuso

import academia.domain.modelo.Disponibilidad
import academia.domain.reglas.bloqueadas
import academia.domain.reglas.disponibles
import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.EstadoAcademicoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Disponibles y bloqueadas, recalculadas cada vez que cambia el catálogo o el estado. */
class ObservarDisponibilidad(
    private val asignaturas: AsignaturaRepository,
    private val estados: EstadoAcademicoRepository
) {
    operator fun invoke(): Flow<Disponibilidad> =
        combine(asignaturas.observarCatalogo(), estados.observarEstado()) { catalogo, estado ->
            Disponibilidad(
                disponibles = disponibles(catalogo, estado),
                bloqueadas = bloqueadas(catalogo, estado)
            )
        }
}
