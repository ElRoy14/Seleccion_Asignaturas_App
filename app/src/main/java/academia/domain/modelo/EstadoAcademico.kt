package academia.domain.modelo

/** Situación del estudiante: códigos de lo que ya aprobó y de lo que seleccionó en el período. */
data class EstadoAcademico(
    val aprobadas: Set<String> = emptySet(),
    val seleccionadas: Set<String> = emptySet()
)
