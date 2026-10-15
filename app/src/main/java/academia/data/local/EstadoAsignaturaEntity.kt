package academia.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Una asignatura que el estudiante aprobó o seleccionó. Agrupadas por tipo forman el EstadoAcademico. */
@Entity(tableName = "estado_asignatura")
data class EstadoAsignaturaEntity(
    @PrimaryKey val codigo: String,
    val tipo: String
) {
    companion object {
        const val APROBADA = "APROBADA"
        const val SELECCIONADA = "SELECCIONADA"
    }
}
