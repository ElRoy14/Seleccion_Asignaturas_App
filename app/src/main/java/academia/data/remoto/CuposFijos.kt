package academia.data.remoto

import academia.domain.modelo.EstadoAcademico
import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.CuposRepository
import academia.domain.repositorio.EstadoAcademicoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

/**
 * Cupos con capacidad fija por asignatura. Los libres solo cambian cuando el estudiante
 * inscribe (baja uno) o retira (sube uno); no hay otros estudiantes simulados.
 *
 * Se calculan a partir del catálogo y del estado de Room, así que sobreviven a cerrar la app.
 */
class CuposFijos(
    private val asignaturas: AsignaturaRepository,
    private val estados: EstadoAcademicoRepository
) : CuposRepository {

    override fun observarCupos(): Flow<Map<String, Int>> =
        combine(asignaturas.observarCatalogo(), estados.observarEstado()) { catalogo, estado ->
            catalogo.associate { it.codigo to libres(it.codigo, estado) }
        }

    override suspend fun cuposActuales(): Map<String, Int> = observarCupos().first()

    // la asignatura inscrita ocupa un cupo; la aprobada es de un período anterior y no ocupa
    private fun libres(codigo: String, estado: EstadoAcademico): Int =
        capacidad(codigo) - if (codigo in estado.seleccionadas) 1 else 0

    companion object {
        /** Asignaturas creadas desde la app, que no están en la tabla. */
        const val CAPACIDAD_POR_DEFECTO = 25

        private val capacidades = mapOf(
            "MAT101" to 35,
            "INF101" to 30,
            "INF102" to 25,
            "MAT201" to 30,
            "FIS101" to 25,
            "FIS101L" to 15,
            "INF201" to 20,
            "INF202" to 20,
            "ELE101" to 40
        )

        fun capacidad(codigo: String): Int = capacidades[codigo] ?: CAPACIDAD_POR_DEFECTO
    }
}
