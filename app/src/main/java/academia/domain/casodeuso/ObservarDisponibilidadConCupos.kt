package academia.domain.casodeuso

import academia.domain.modelo.Cupos
import academia.domain.modelo.Disponibilidad
import academia.domain.modelo.DisponibilidadConCupos
import academia.domain.reglas.CREDITOS_MAXIMOS_POR_PERIODO
import academia.domain.reglas.bloqueadas
import academia.domain.reglas.creditosInscritos
import academia.domain.reglas.disponibles
import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.EstadoAcademicoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Disponibles y bloqueadas, recalculadas cada vez que cambia el catálogo, el estado o los
 * cupos. Una asignatura sin cupos libres queda bloqueada con SinCupos.
 */
class ObservarDisponibilidadConCupos(
    private val asignaturas: AsignaturaRepository,
    private val estados: EstadoAcademicoRepository,
    private val observarCupos: ObservarCupos
) {
    operator fun invoke(): Flow<DisponibilidadConCupos> =
        // combine y no zip: zip empareja emisiones 1 a 1 y esperaría a que cambien todas;
        // combine emite con el último valor de cada fuente cuando cualquiera cambia
        combine(asignaturas.observarCatalogo(), estados.observarEstado(), observarCupos()) { catalogo, estado, cupos ->
            // sin dato de cupos (cargando o caídos) la regla no bloquea a nadie
            val libres = (cupos as? Cupos.EnVivo)?.libresPorCodigo.orEmpty()
            DisponibilidadConCupos(
                Disponibilidad(
                    disponibles = disponibles(catalogo, estado, libres),
                    bloqueadas = bloqueadas(catalogo, estado, libres),
                    creditosInscritos = creditosInscritos(estado, catalogo),
                    creditosMaximos = CREDITOS_MAXIMOS_POR_PERIODO
                ),
                cupos
            )
        }
}
