package academia.domain.casodeuso

import academia.domain.modelo.Cupos
import academia.domain.modelo.DetalleAsignatura
import academia.domain.reglas.motivosDeBloqueo
import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.EstadoAcademicoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** Detalle de una asignatura con sus motivos de bloqueo y cupos. Emite null si el código no existe. */
class ObservarDetalle(
    private val asignaturas: AsignaturaRepository,
    private val estados: EstadoAcademicoRepository,
    private val observarCupos: ObservarCupos
) {
    operator fun invoke(codigo: String): Flow<DetalleAsignatura?> =
        combine(asignaturas.observarCatalogo(), estados.observarEstado(), observarCupos()) { catalogo, estado, cupos ->
            val libres = (cupos as? Cupos.EnVivo)?.libresPorCodigo.orEmpty()
            catalogo.find { it.codigo == codigo }?.let { asignatura ->
                DetalleAsignatura(
                    asignatura = asignatura,
                    motivos = motivosDeBloqueo(asignatura, estado, catalogo, libres),
                    seleccionada = asignatura.codigo in estado.seleccionadas,
                    aprobada = asignatura.codigo in estado.aprobadas,
                    cuposLibres = libres[asignatura.codigo]
                )
            }
        }
}
