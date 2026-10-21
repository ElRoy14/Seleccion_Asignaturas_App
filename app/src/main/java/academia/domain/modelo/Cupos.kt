package academia.domain.modelo

/** Lo que la app sabe de los cupos en cada momento. */
sealed interface Cupos {

    /** Todavía no llegó el primer dato de la fuente. */
    data object Cargando : Cupos

    data class EnVivo(val libresPorCodigo: Map<String, Int>) : Cupos {
        fun de(codigo: String): Int? = libresPorCodigo[codigo]
    }

    /** La fuente falló y se agotaron los reintentos. */
    data object NoDisponibles : Cupos
}

/** Disponibilidad de siempre más los cupos, que llegan por su cuenta. */
data class DisponibilidadConCupos(
    val disponibilidad: Disponibilidad,
    val cupos: Cupos
)
