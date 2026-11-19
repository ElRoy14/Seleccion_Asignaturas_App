package academia.data.repositorio

import academia.data.local.AsignaturaDao
import academia.data.mapeo.aDominio
import academia.data.mapeo.aEntidad
import academia.domain.modelo.Asignatura
import academia.domain.repositorio.AsignaturaRepository
import android.database.sqlite.SQLiteConstraintException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AsignaturaRepositoryRoom(private val dao: AsignaturaDao) : AsignaturaRepository {

    override fun observarCatalogo(): Flow<List<Asignatura>> =
        dao.observarTodas().map { filas -> filas.map { it.aDominio() } }

    override suspend fun buscar(codigo: String): Asignatura? = dao.buscar(codigo)?.aDominio()

    override suspend fun agregar(asignatura: Asignatura): Boolean =
        try {
            dao.insertar(asignatura.aEntidad())
            true
        } catch (e: SQLiteConstraintException) {
            false   // la clave primaria (código) ya existe
        }

    override suspend fun actualizar(asignatura: Asignatura): Boolean =
        dao.actualizar(asignatura.aEntidad()) > 0

    override suspend fun eliminar(codigo: String) = dao.eliminar(codigo)

    override suspend fun sembrarSiVacio(inicial: List<Asignatura>) {
        if (dao.contar() == 0) dao.insertarTodas(inicial.map { it.aEntidad() })
    }
}
