package academia.domain.casodeuso

import academia.domain.modelo.Cupos
import academia.domain.modelo.DisponibilidadConCupos
import academia.domain.repositorio.CuposRepository
import academia.domain.repositorio.FalloDeCupos
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.retryWhen
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Disponibilidad (catálogo + estado, de Room) combinada con los cupos en vivo.
 *
 * Los cupos son un dato secundario: si su fuente falla, se reintenta, y si no se recupera,
 * la lista sigue funcionando sin ellos.
 */
class ObservarDisponibilidadConCupos(
    private val observarDisponibilidad: ObservarDisponibilidad,
    private val cupos: CuposRepository,
    private val reintentos: Int = 3,
    private val esperaEntreReintentos: Duration = 2.seconds
) {
    operator fun invoke(): Flow<DisponibilidadConCupos> =
        // combine y no zip: zip empareja emisiones 1 a 1 y esperaría a que cambien ambas;
        // combine emite con el último valor de cada fuente cuando cualquiera cambia
        combine(observarDisponibilidad(), cuposEnVivo()) { disponibilidad, cupos ->
            DisponibilidadConCupos(disponibilidad, cupos)
        }

    private fun cuposEnVivo(): Flow<Cupos> = flow {
        // fallos seguidos: se reinicia con cada dato bueno, así una caída aislada no gasta los reintentos de toda la sesión
        var fallosSeguidos = 0
        emitAll(
            cupos.observarCupos()
                // mientras el catálogo no se ha sembrado la fuente manda un mapa vacío: no es "0 cupos"
                .filter { it.isNotEmpty() }
                .onEach { fallosSeguidos = 0 }
                .map<Map<String, Int>, Cupos> { Cupos.EnVivo(it) }
                .retryWhen { causa, _ ->
                    val reintentar = causa is FalloDeCupos && fallosSeguidos < reintentos
                    if (reintentar) {
                        fallosSeguidos++
                        delay(esperaEntreReintentos)
                    }
                    reintentar
                }
                // catch después de retry (si fuera antes, retry nunca vería el error) y solo sobre los
                // cupos, antes del combine: un fallo aquí no corta el flujo de Room
                .catch { emit(Cupos.NoDisponibles) }
        )
    }.onStart { emit(Cupos.Cargando) }
}
