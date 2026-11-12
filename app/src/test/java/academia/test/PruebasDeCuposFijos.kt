package academia.test

import academia.data.remoto.CuposFijos
import academia.domain.modelo.Teorica
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Los cupos fijos solo cambian con lo que hace el estudiante. */
class PruebasDeCuposFijos {

    private val asignaturas = AsignaturaRepositoryFalso(
        listOf(Teorica("MAT101", "Matemática Básica", 4), Teorica("NUE101", "Asignatura nueva", 3))
    )
    private val estados = EstadoAcademicoRepositoryFalso()
    private val cupos = CuposFijos(asignaturas, estados)

    @Test
    fun `sin inscripciones los libres son la capacidad`() = runTest {
        assertEquals(
            mapOf("MAT101" to 35, "NUE101" to CuposFijos.CAPACIDAD_POR_DEFECTO),
            cupos.observarCupos().first()
        )
    }

    @Test
    fun `inscribir ocupa un cupo y retirar lo devuelve`() = runTest {
        estados.seleccionar("MAT101")
        assertEquals(34, cupos.cuposActuales().getValue("MAT101"))

        estados.retirar("MAT101")
        assertEquals(35, cupos.cuposActuales().getValue("MAT101"))
    }

    @Test
    fun `una aprobada no ocupa cupo en el periodo`() = runTest {
        estados.aprobar("MAT101")

        assertEquals(35, cupos.cuposActuales().getValue("MAT101"))
    }

    @Test
    fun `los cupos no cambian solos`() = runTest {
        val primera = cupos.cuposActuales()

        assertEquals(primera, cupos.cuposActuales())
    }
}
