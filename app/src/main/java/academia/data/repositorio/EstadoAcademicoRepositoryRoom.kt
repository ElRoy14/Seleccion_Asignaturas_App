package academia.data.repositorio

import academia.data.local.EstadoAcademicoDao
import academia.data.local.EstadoAsignaturaEntity
import academia.data.local.EstadoAsignaturaEntity.Companion.APROBADA
import academia.data.local.EstadoAsignaturaEntity.Companion.SELECCIONADA
import academia.data.mapeo.aEstadoAcademico
import academia.domain.modelo.EstadoAcademico
import academia.domain.repositorio.EstadoAcademicoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EstadoAcademicoRepositoryRoom(private val dao: EstadoAcademicoDao) : EstadoAcademicoRepository {

    override fun observarEstado(): Flow<EstadoAcademico> =
        dao.observarTodos().map { it.aEstadoAcademico() }

    override suspend fun seleccionar(codigo: String) =
        dao.guardar(EstadoAsignaturaEntity(codigo, SELECCIONADA))

    // solo borra la selección; una aprobada no se retira
    override suspend fun retirar(codigo: String) = dao.borrar(codigo, SELECCIONADA)

    // el código es la clave primaria y guardar() reemplaza: la fila pasa de SELECCIONADA a APROBADA
    override suspend fun aprobar(codigo: String) =
        dao.guardar(EstadoAsignaturaEntity(codigo, APROBADA))

    override suspend fun quitarAprobada(codigo: String) = dao.borrar(codigo, APROBADA)

    override suspend fun olvidar(codigo: String) = dao.borrarTodo(codigo)
}
