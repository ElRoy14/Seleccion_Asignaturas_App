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

/**
 * Deshace AprobarAsignatura. Devuelve lo que se retiró de la selección porque la necesitaba
 * aprobada (por ejemplo, Cálculo I inscrita al quitar Matemática Básica).
 */
class QuitarAprobada(
    private val asignaturas: AsignaturaRepository,
    private val estados: EstadoAcademicoRepository
) {
    suspend operator fun invoke(codigo: String): List<String> {
        estados.quitarAprobada(codigo)
        return retirarLoQueQuedoSinRequisitos(asignaturas, estados)
    }
}
