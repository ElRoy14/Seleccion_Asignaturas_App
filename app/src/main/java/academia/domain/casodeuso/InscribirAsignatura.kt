package academia.domain.casodeuso

import academia.domain.modelo.Resultado
import academia.domain.reglas.motivosDeBloqueo
import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.CuposRepository
import academia.domain.repositorio.EstadoAcademicoRepository
import kotlinx.coroutines.flow.first

/** Selecciona una asignatura solo si ninguna regla la bloquea. */
// la regla se valida aquí, no solo deshabilitando el botón: toda pantalla pasa por el mismo control
class InscribirAsignatura(
    private val asignaturas: AsignaturaRepository,
    private val estados: EstadoAcademicoRepository,
    private val cupos: CuposRepository
) {
    suspend operator fun invoke(codigo: String): Resultado<Unit> {
        val catalogo = asignaturas.observarCatalogo().first()
        val estado = estados.observarEstado().first()
        val asignatura = catalogo.find { it.codigo == codigo }
            ?: return Resultado.Fallo(emptyList())

        val motivos = motivosDeBloqueo(asignatura, estado, catalogo, cupos.cuposActuales())
        if (motivos.isNotEmpty()) return Resultado.Fallo(motivos)

        estados.seleccionar(codigo)
        return Resultado.Exito(Unit)
    }
}
