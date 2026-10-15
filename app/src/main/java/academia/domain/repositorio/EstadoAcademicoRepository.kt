package academia.domain.repositorio

import academia.domain.modelo.EstadoAcademico
import kotlinx.coroutines.flow.Flow

/** Lo que el estudiante aprobó y lo que seleccionó en el período. */
interface EstadoAcademicoRepository {

    /** Emite el estado cada vez que cambia. */
    fun observarEstado(): Flow<EstadoAcademico>

    suspend fun seleccionar(codigo: String)

    suspend fun retirar(codigo: String)
}
