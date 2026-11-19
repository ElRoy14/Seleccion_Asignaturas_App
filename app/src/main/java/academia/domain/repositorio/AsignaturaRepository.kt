package academia.domain.repositorio

import academia.domain.modelo.Asignatura
import kotlinx.coroutines.flow.Flow

/** Lo que el dominio necesita del catálogo, sin saber dónde se guarda. */
// domain define la interfaz y data la implementa; así el dominio no depende de Room
interface AsignaturaRepository {

    /** Emite el catálogo completo cada vez que cambia. */
    fun observarCatalogo(): Flow<List<Asignatura>>

    suspend fun buscar(codigo: String): Asignatura?

    /** Devuelve false si ya existe una asignatura con ese código. */
    suspend fun agregar(asignatura: Asignatura): Boolean

    /** Reemplaza la asignatura con el mismo código. Devuelve false si no existe. */
    suspend fun actualizar(asignatura: Asignatura): Boolean

    suspend fun eliminar(codigo: String)

    /** Inserta el catálogo inicial solo si todavía no hay asignaturas guardadas. */
    suspend fun sembrarSiVacio(inicial: List<Asignatura>)
}
