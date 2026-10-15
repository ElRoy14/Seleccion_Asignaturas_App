package academia.data.semilla

import academia.domain.modelo.Asignatura
import academia.domain.modelo.Laboratorio
import academia.domain.modelo.Teorica
import academia.domain.modelo.Bloque
import academia.domain.modelo.Dia
import java.time.LocalTime

/** Catálogo inicial de asignaturas (pensum ISW-2026). */
object CatalogoInicial {

    private fun bloque(dia: Dia, inicio: String, fin: String) =
        Bloque(dia, LocalTime.parse(inicio), LocalTime.parse(fin))

    val asignaturas: List<Asignatura> = listOf(
        Teorica(
            codigo = "MAT101", nombre = "Matemática Básica", creditos = 4,
            horario = listOf(bloque(Dia.LUNES, "08:00", "10:00"), bloque(Dia.MIERCOLES, "08:00", "10:00"))
        ),
        Teorica(
            codigo = "INF101", nombre = "Introducción a la Programación", creditos = 4,
            horario = listOf(bloque(Dia.MARTES, "08:00", "10:00"), bloque(Dia.JUEVES, "08:00", "10:00"))
        ),
        Teorica(
            codigo = "INF102", nombre = "Programación I", creditos = 4,
            prerrequisitos = listOf("INF101"),
            horario = listOf(bloque(Dia.LUNES, "10:00", "12:00"), bloque(Dia.MIERCOLES, "10:00", "12:00"))
        ),
        Teorica(
            codigo = "MAT201", nombre = "Cálculo I", creditos = 4,
            prerrequisitos = listOf("MAT101"),
            horario = listOf(bloque(Dia.MARTES, "10:00", "12:00"), bloque(Dia.JUEVES, "10:00", "12:00"))
        ),
        Teorica(
            codigo = "FIS101", nombre = "Física I", creditos = 4,
            prerrequisitos = listOf("MAT101"),
            horario = listOf(bloque(Dia.LUNES, "14:00", "16:00"), bloque(Dia.MIERCOLES, "14:00", "16:00"))
        ),
        // Solo aparece si Física I está aprobada o seleccionada (correquisito).
        Laboratorio(
            codigo = "FIS101L", nombre = "Laboratorio de Física I", creditos = 1,
            correquisitos = listOf("FIS101"),
            horario = listOf(bloque(Dia.VIERNES, "14:00", "16:00"))
        ),
        Teorica(
            codigo = "INF201", nombre = "Estructura de Datos", creditos = 4,
            prerrequisitos = listOf("INF102"),
            horario = listOf(bloque(Dia.MARTES, "14:00", "16:00"), bloque(Dia.JUEVES, "14:00", "16:00"))
        ),
        // Mismo horario que FIS101: sirve para probar el choque de horario.
        Teorica(
            codigo = "INF202", nombre = "Base de Datos I", creditos = 4,
            prerrequisitos = listOf("INF102"),
            horario = listOf(bloque(Dia.LUNES, "14:00", "16:00"), bloque(Dia.MIERCOLES, "14:00", "16:00"))
        ),
        Teorica(
            codigo = "ELE101", nombre = "Electiva I", creditos = 3,
            horario = listOf(bloque(Dia.VIERNES, "08:00", "11:00"))
        )
    )
}
