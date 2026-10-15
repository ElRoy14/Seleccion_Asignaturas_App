package academia.ui.detalle

import academia.domain.modelo.DetalleAsignatura

/**
 * - cargando: todavía no llegó la primera lectura de Room.
 * - detalle null (y no cargando): el código no existe.
 * - mensaje: por qué se rechazó la última inscripción, si se rechazó.
 */
data class DetalleUiState(
    val cargando: Boolean = true,
    val detalle: DetalleAsignatura? = null,
    val mensaje: String? = null
)
