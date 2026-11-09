package academia.ui.nueva

/**
 * Borrador del formulario tal como lo escribe el usuario (todo texto), el primer error de
 * validación si lo hay, y si ya se guardó (la pantalla entonces regresa).
 *
 * El error se calcula siempre, pero solo se muestra desde el primer intento de guardar:
 * un formulario recién abierto no debe aparecer en rojo.
 */
data class NuevaAsignaturaUiState(
    val codigo: String = "",
    val nombre: String = "",
    val creditos: String = "",
    val prerrequisitos: String = "",
    val error: String? = null,
    val mostrarError: Boolean = false,
    val guardada: Boolean = false
)
