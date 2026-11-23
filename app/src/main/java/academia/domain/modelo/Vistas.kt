package academia.domain.modelo

/** Lo que muestra la lista: qué se puede seleccionar y qué no, con sus motivos. */
data class Disponibilidad(
    val disponibles: List<Asignatura>,
    val bloqueadas: List<Pair<Asignatura, List<MotivoDeBloqueo>>>,
    val creditosInscritos: Int = 0,
    val creditosMaximos: Int = 0
)

/** Lo que muestra el detalle de una asignatura. */
data class DetalleAsignatura(
    val asignatura: Asignatura,
    val motivos: List<MotivoDeBloqueo>,
    val seleccionada: Boolean,
    val aprobada: Boolean,
    /** null si todavía no se conocen los cupos. */
    val cuposLibres: Int? = null
)
