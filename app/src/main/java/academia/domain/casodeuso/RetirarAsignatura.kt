package academia.domain.casodeuso

import academia.domain.reglas.seleccionesSinRequisitos
import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.EstadoAcademicoRepository
import kotlinx.coroutines.flow.first

/**
 * Quita una asignatura de la selección del período. Devuelve las que también se retiraron
 * porque dependían de ella.
 */
class RetirarAsignatura(
    private val asignaturas: AsignaturaRepository,
    private val estados: EstadoAcademicoRepository
) {
    suspend operator fun invoke(codigo: String): List<String> {
        estados.retirar(codigo)
        return retirarLoQueQuedoSinRequisitos(asignaturas, estados)
    }
}

/**
 * Retira, en cadena, lo seleccionado que ya no cumple sus requisitos, y devuelve esos códigos.
 * Se llama después de cualquier cambio que pueda dejar una selección sin requisitos: así lo
 * inscrito siempre los cumple.
 */
internal suspend fun retirarLoQueQuedoSinRequisitos(
    asignaturas: AsignaturaRepository,
    estados: EstadoAcademicoRepository
): List<String> {
    val catalogo = asignaturas.observarCatalogo().first()
    val estado = estados.observarEstado().first()
    return seleccionesSinRequisitos(estado, catalogo).onEach { estados.retirar(it) }
}
