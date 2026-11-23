package academia.domain.modelo

/**
 * Por qué una asignatura NO está disponible para un estudiante.
 *
 * Es un tipo de datos, no un texto: la pantalla es la que lo traduce.
 */
sealed interface MotivoDeBloqueo {

    object YaAprobada : MotivoDeBloqueo

    object YaSeleccionada : MotivoDeBloqueo

    data class PrerrequisitosPendientes(val codigos: List<String>) : MotivoDeBloqueo

    data class CorrequisitosPendientes(val codigos: List<String>) : MotivoDeBloqueo

    data class ChoqueDeHorario(val conflicto: Asignatura) : MotivoDeBloqueo

    object SinCupos : MotivoDeBloqueo

    /** Inscribirla pasaría el máximo de créditos del período. */
    data class ExcedeCreditos(val inscritos: Int, val maximo: Int) : MotivoDeBloqueo
}
