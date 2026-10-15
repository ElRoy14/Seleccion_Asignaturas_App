package academia.ui.nueva

/**
 * Borrador del formulario tal como lo escribe el usuario (todo texto), el primer error de
 * validación si lo hay, y si ya se guardó (la pantalla entonces regresa).
 */
data class NuevaAsignaturaUiState(
    val codigo: String = "",
    val nombre: String = "",
    val creditos: String = "",
    val prerrequisitos: String = "",
    val error: String? = null,
    val guardada: Boolean = false
)
