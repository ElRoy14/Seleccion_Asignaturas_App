package academia.domain.repositorio

import kotlinx.coroutines.flow.Flow

/** Cupos libres por asignatura. */
interface CuposRepository {

    /**
     * Emite los cupos libres por código cada vez que cambian.
     * Una fuente remota puede terminar con [FalloDeCupos] si se pierde la conexión.
     */
    fun observarCupos(): Flow<Map<String, Int>>

    /** Los cupos libres en este momento. Vacío si todavía no se sabe nada. */
    suspend fun cuposActuales(): Map<String, Int>
}

/** La fuente de cupos dejó de responder. Es un fallo pasajero: se puede reintentar. */
class FalloDeCupos(mensaje: String) : Exception(mensaje)
