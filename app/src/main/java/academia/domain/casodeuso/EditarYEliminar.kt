package academia.domain.casodeuso

import academia.domain.modelo.Asignatura
import academia.domain.reglas.dependientesDe
import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.EstadoAcademicoRepository
import kotlinx.coroutines.flow.first

/**
 * Cambia los datos de una asignatura existente; el código no cambia. Devuelve false si no
 * existe. La validación de los datos la hace el formulario antes de llamar.
 *
 * Si los requisitos nuevos ya no se cumplen y estaba inscrita, se retira (en cadena).
 */
class EditarAsignatura(
    private val asignaturas: AsignaturaRepository,
    private val estados: EstadoAcademicoRepository
) {
    suspend operator fun invoke(asignatura: Asignatura): Boolean {
        if (!asignaturas.actualizar(asignatura)) return false
        retirarLoQueQuedoSinRequisitos(asignaturas, estados)
        return true
    }
}

/** Qué pasó al intentar eliminar una asignatura. */
sealed interface Eliminacion {
    data object Eliminada : Eliminacion

    /** Otras asignaturas la piden como requisito: borrarla las dejaría con un requisito fantasma. */
    data class EsRequisitoDe(val codigos: List<String>) : Eliminacion

    data object NoExiste : Eliminacion
}

/** Quita una asignatura del catálogo junto con lo que el estudiante tenía de ella. */
class EliminarAsignatura(
    private val asignaturas: AsignaturaRepository,
    private val estados: EstadoAcademicoRepository
) {
    suspend operator fun invoke(codigo: String): Eliminacion {
        val catalogo = asignaturas.observarCatalogo().first()
        if (catalogo.none { it.codigo == codigo }) return Eliminacion.NoExiste

        val dependientes = dependientesDe(codigo, catalogo)
        if (dependientes.isNotEmpty()) return Eliminacion.EsRequisitoDe(dependientes)

        // primero el estado: si algo falla a medias, no queda una selección apuntando a la nada
        estados.olvidar(codigo)
        asignaturas.eliminar(codigo)
        return Eliminacion.Eliminada
    }
}
