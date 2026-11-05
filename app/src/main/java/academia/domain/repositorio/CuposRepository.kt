package academia.domain.repositorio

import kotlinx.coroutines.flow.Flow

/** Cupos libres por asignatura. Vienen de "afuera" (otros estudiantes también inscriben). */
interface CuposRepository {

    /**
     * Emite los cupos libres por código cada vez que cambian.
     * El flujo puede terminar con [FalloDeCupos] si se pierde la conexión.
     */
    fun observarCupos(): Flow<Map<String, Int>>

    /** Los últimos cupos conocidos, sin esperar. Vacío si todavía no se sabe nada. */
    fun cuposActuales(): Map<String, Int>
}

/** La fuente de cupos dejó de responder. Es un fallo pasajero: se puede reintentar. */
class FalloDeCupos(mensaje: String) : Exception(mensaje)
