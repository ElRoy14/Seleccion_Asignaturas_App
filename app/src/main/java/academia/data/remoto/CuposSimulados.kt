package academia.data.remoto

import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.CuposRepository
import academia.domain.repositorio.FalloDeCupos
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Simula un servidor de cupos: cada [intervalo] otros estudiantes ocupan algunos cupos,
 * y de vez en cuando la conexión se cae con [FalloDeCupos].
 *
 * No hay servidor real: es una segunda fuente de datos que cambia sola.
 */
class CuposSimulados(
    private val asignaturas: AsignaturaRepository,
    private val intervalo: Duration = 3.seconds,
    private val probabilidadDeFallo: Double = 0.1,
    private val azar: Random = Random.Default
) : CuposRepository {

    // fuera del flow: si la conexión se cae y se reintenta, los cupos siguen donde iban
    private val cupos = ConcurrentHashMap<String, Int>()

    override fun observarCupos(): Flow<Map<String, Int>> = flow {
        while (true) {
            val codigos = asignaturas.observarCatalogo().first().map { it.codigo }
            codigos.forEach { codigo -> cupos.putIfAbsent(codigo, cupoInicial(codigo)) }

            // en cada vuelta alguien inscribe (1 de 5) o retira (1 de 8); nunca pasa del cupo inicial
            codigos.forEach { codigo ->
                val cambio = when {
                    azar.nextInt(5) == 0 -> -1
                    azar.nextInt(8) == 0 -> +1
                    else -> 0
                }
                cupos.computeIfPresent(codigo) { _, libres -> (libres + cambio).coerceIn(0, cupoInicial(codigo)) }
            }

            // si el catálogo todavía no se sembró, esto emite un mapa vacío
            emit(codigos.associateWith { cupos.getValue(it) })

            delay(intervalo)
            if (azar.nextDouble() < probabilidadDeFallo) {
                throw FalloDeCupos("se perdió la conexión con el servidor de cupos")
            }
        }
    }

    override fun cuposActuales(): Map<String, Int> = cupos.toMap()

    // entre 5 y 30, siempre el mismo para el mismo código
    private fun cupoInicial(codigo: String) = 5 + abs(codigo.hashCode() % 26)
}
