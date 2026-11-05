package academia.domain.casodeuso

import academia.domain.modelo.Cupos
import academia.domain.repositorio.CuposRepository
import academia.domain.repositorio.FalloDeCupos
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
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
 * Cupos en vivo que nunca terminan con error: si la fuente falla se reintenta, y si no se
 * recupera emite [Cupos.NoDisponibles]. Así quien lo combine con Room no se corta.
 */
class ObservarCupos(
    private val cupos: CuposRepository,
    private val reintentos: Int = 3,
    private val esperaEntreReintentos: Duration = 2.seconds
) {
    operator fun invoke(): Flow<Cupos> = flow {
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
                // catch después de retry (si fuera antes, retry nunca vería el error)
                .catch { emit(Cupos.NoDisponibles) }
        )
    }.onStart { emit(Cupos.Cargando) }
}
