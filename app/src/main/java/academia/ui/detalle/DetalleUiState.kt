package academia.ui.detalle

import academia.domain.modelo.DetalleAsignatura

/**
 * - cargando: todavía no llegó la primera lectura de Room.
 * - detalle null (y no cargando): el código no existe.
 * - mensaje: por qué se rechazó la última acción (inscribir o eliminar), si se rechazó.
 * - aviso: algo que pasó además de lo pedido (otras asignaturas retiradas en cadena).
 * - eliminada: la asignatura se eliminó; la pantalla debe cerrarse.
 */
data class DetalleUiState(
    val cargando: Boolean = true,
    val detalle: DetalleAsignatura? = null,
    val mensaje: String? = null,
    val aviso: String? = null,
    val eliminada: Boolean = false
)
