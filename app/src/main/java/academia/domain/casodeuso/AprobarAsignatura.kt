package academia.domain.casodeuso

import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.EstadoAcademicoRepository
import kotlinx.coroutines.flow.first

/**
 * Registra una asignatura del historial del estudiante como aprobada.
 *
 * No se validan prerrequisitos: es un dato del pasado que el estudiante anota, no una
 * inscripción. Devuelve false si el código no existe en el catálogo.
 */
class AprobarAsignatura(
    private val asignaturas: AsignaturaRepository,
    private val estados: EstadoAcademicoRepository
) {
    suspend operator fun invoke(codigo: String): Boolean {
        if (asignaturas.observarCatalogo().first().none { it.codigo == codigo }) return false
        estados.aprobar(codigo)
        return true
    }
}

/** Deshace AprobarAsignatura. */
class QuitarAprobada(private val estados: EstadoAcademicoRepository) {

    suspend operator fun invoke(codigo: String) = estados.quitarAprobada(codigo)
}
