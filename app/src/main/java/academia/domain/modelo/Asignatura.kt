package academia.domain.modelo

import java.time.LocalTime

enum class Dia { LUNES, MARTES, MIERCOLES, JUEVES, VIERNES, SABADO }

/** Un bloque de clase: un día y un rango de horas. */
data class Bloque(val dia: Dia, val inicio: LocalTime, val fin: LocalTime) {

    /** Dos bloques chocan si son el mismo día y se solapan. */
    fun chocaCon(otro: Bloque): Boolean =
        dia == otro.dia && inicio < otro.fin && otro.inicio < fin
}

/**
 * Asignatura del catálogo: o teórica o laboratorio.
 *
 * - prerrequisitos: deben estar APROBADOS antes de poder seleccionarla.
 * - correquisitos:  deben estar aprobados O seleccionados en el mismo período.
 *
 * Se ordena por código.
 */
// jerarquía sellada: un `when` sobre Asignatura es exhaustivo y deTipo<Laboratorio>() tiene sentido
sealed interface Asignatura : Comparable<Asignatura> {
    val codigo: String
    val nombre: String
    val creditos: Int
    val prerrequisitos: List<String>
    val correquisitos: List<String>
    val horario: List<Bloque>

    /** Choque de horario entre dos asignaturas. */
    fun chocaCon(otra: Asignatura): Boolean =
        horario.any { propio -> otra.horario.any { ajeno -> propio.chocaCon(ajeno) } }

    override fun compareTo(other: Asignatura): Int = codigo.compareTo(other.codigo)
}

data class Teorica(
    override val codigo: String,
    override val nombre: String,
    override val creditos: Int,
    override val prerrequisitos: List<String> = emptyList(),
    override val correquisitos: List<String> = emptyList(),
    override val horario: List<Bloque> = emptyList()
) : Asignatura

/** Práctica de laboratorio; suele tener su teórica como correquisito (FIS101L con FIS101). */
data class Laboratorio(
    override val codigo: String,
    override val nombre: String,
    override val creditos: Int,
    override val prerrequisitos: List<String> = emptyList(),
    override val correquisitos: List<String> = emptyList(),
    override val horario: List<Bloque> = emptyList()
) : Asignatura
