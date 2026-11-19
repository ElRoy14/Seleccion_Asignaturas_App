package academia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AsignaturaDao {

    // rowid conserva el orden de inserción: el catálogo sale como se sembró y lo nuevo al final
    @Query("SELECT * FROM asignaturas ORDER BY rowid")
    fun observarTodas(): Flow<List<AsignaturaEntity>>

    @Query("SELECT * FROM asignaturas WHERE codigo = :codigo")
    suspend fun buscar(codigo: String): AsignaturaEntity?

    @Query("SELECT COUNT(*) FROM asignaturas")
    suspend fun contar(): Int

    /** Lanza SQLiteConstraintException si el código ya existe. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(asignatura: AsignaturaEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodas(asignaturas: List<AsignaturaEntity>)

    /** Devuelve cuántas filas cambió: 0 si el código no existe. */
    @Update
    suspend fun actualizar(asignatura: AsignaturaEntity): Int

    @Query("DELETE FROM asignaturas WHERE codigo = :codigo")
    suspend fun eliminar(codigo: String)
}
