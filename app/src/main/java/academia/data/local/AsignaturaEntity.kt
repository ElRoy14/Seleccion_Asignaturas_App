package academia.data.local

import academia.domain.modelo.Bloque
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Fila de la tabla asignaturas. Las listas se guardan como texto con Convertidores. */
@Entity(tableName = "asignaturas")
data class AsignaturaEntity(
    @PrimaryKey val codigo: String,
    val nombre: String,
    val creditos: Int,
    val prerrequisitos: List<String>,
    val correquisitos: List<String>,
    val horario: List<Bloque>,
    // el mismo valor por defecto que pone la migración 1 a 2; Room comprueba que coincidan
    @ColumnInfo(defaultValue = TEORICA) val tipo: String
) {
    companion object {
        const val TEORICA = "TEORICA"
        const val LABORATORIO = "LABORATORIO"
    }
}
