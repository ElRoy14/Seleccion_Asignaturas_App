package academia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EstadoAcademicoDao {

    @Query("SELECT * FROM estado_asignatura")
    fun observarTodos(): Flow<List<EstadoAsignaturaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(estado: EstadoAsignaturaEntity)

    @Query("DELETE FROM estado_asignatura WHERE codigo = :codigo AND tipo = :tipo")
    suspend fun borrar(codigo: String, tipo: String)

    @Query("DELETE FROM estado_asignatura WHERE codigo = :codigo")
    suspend fun borrarTodo(codigo: String)
}
