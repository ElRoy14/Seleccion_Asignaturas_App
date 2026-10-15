package academia.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Versión 1 a 2: la tabla asignaturas gana la columna tipo (TEORICA o LABORATORIO).
 *
 * Las filas que ya existían quedan como TEORICA, salvo los códigos que terminan en un número
 * seguido de L (FIS101L), que es la convención del pensum para los laboratorios.
 */
// migración explícita y no fallbackToDestructiveMigration: así no se pierde la selección del estudiante
val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE asignaturas ADD COLUMN tipo TEXT NOT NULL DEFAULT 'TEORICA'")
        // GLOB distingue mayúsculas, a diferencia de LIKE
        db.execSQL("UPDATE asignaturas SET tipo = 'LABORATORIO' WHERE codigo GLOB '*[0-9]L'")
    }
}
