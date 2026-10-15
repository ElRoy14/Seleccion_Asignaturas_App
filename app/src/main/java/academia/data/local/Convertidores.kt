package academia.data.local

import academia.domain.modelo.Bloque
import academia.domain.modelo.Dia
import androidx.room.TypeConverter
import java.time.LocalTime

/**
 * SQLite solo guarda tipos simples; estas funciones traducen las listas a texto y de vuelta.
 *
 * - requisitos: "INF101,MAT101"
 * - horario:    "LUNES 08:00-10:00;MIERCOLES 08:00-10:00"
 */
// listas como texto con TypeConverter en vez de tablas relacionadas: menos código para el alcance actual
class Convertidores {

    @TypeConverter
    fun deCodigos(codigos: List<String>): String = codigos.joinToString(",")

    @TypeConverter
    fun aCodigos(texto: String): List<String> =
        if (texto.isEmpty()) emptyList() else texto.split(",")

    @TypeConverter
    fun deHorario(horario: List<Bloque>): String =
        horario.joinToString(";") { "${it.dia.name} ${it.inicio}-${it.fin}" }

    @TypeConverter
    fun aHorario(texto: String): List<Bloque> =
        if (texto.isEmpty()) emptyList()
        else texto.split(";").map { bloque ->
            val (dia, rango) = bloque.split(" ")
            val (inicio, fin) = rango.split("-")
            Bloque(Dia.valueOf(dia), LocalTime.parse(inicio), LocalTime.parse(fin))
        }
}
