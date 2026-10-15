package academia.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [AsignaturaEntity::class, EstadoAsignaturaEntity::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(Convertidores::class)
abstract class BaseDeDatosAcademica : RoomDatabase() {

    abstract fun asignaturaDao(): AsignaturaDao

    abstract fun estadoAcademicoDao(): EstadoAcademicoDao

    companion object {
        fun crear(contexto: Context): BaseDeDatosAcademica =
            Room.databaseBuilder(contexto, BaseDeDatosAcademica::class.java, "academia.db")
                .addMigrations(MIGRACION_1_2)
                .build()
    }
}
