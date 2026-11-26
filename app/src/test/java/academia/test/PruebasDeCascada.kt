package academia.test

import academia.domain.casodeuso.EditarAsignatura
import academia.domain.casodeuso.QuitarAprobada
import academia.domain.casodeuso.RetirarAsignatura
import academia.domain.modelo.EstadoAcademico
import academia.domain.modelo.Teorica
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lo inscrito siempre cumple sus requisitos: si deja de cumplirlos, se retira en cadena. */
class PruebasDeCascada {

    private val matematica = Teorica("MAT101", "Matemática Básica", 4)
    private val calculo = Teorica("MAT201", "Cálculo I", 4, prerrequisitos = listOf("MAT101"))
    private val fisica = Teorica("FIS101", "Física I", 4)
    private val laboratorio = Teorica("FIS101L", "Laboratorio de Física I", 1, correquisitos = listOf("FIS101"))
    private val taller = Teorica("FIS101T", "Taller de Física I", 1, correquisitos = listOf("FIS101L"))
    private val electiva = Teorica("ELE101", "Electiva I", 3)

    private val asignaturas = AsignaturaRepositoryFalso(listOf(matematica, calculo, fisica, laboratorio, taller, electiva))

    private suspend fun seleccionadas(estados: EstadoAcademicoRepositoryFalso) =
        estados.observarEstado().first().seleccionadas

    @Test
    fun `quitar de aprobadas un prerrequisito retira lo que lo necesitaba`() = runTest {
        val estados = EstadoAcademicoRepositoryFalso(
            EstadoAcademico(aprobadas = setOf("MAT101"), seleccionadas = setOf("MAT201", "ELE101"))
        )

        val retiradas = QuitarAprobada(asignaturas, estados)("MAT101")

        assertEquals(listOf("MAT201"), retiradas)
        assertEquals(setOf("ELE101"), seleccionadas(estados))
    }

    @Test
    fun `retirar un correquisito retira en cadena lo que dependia de el`() = runTest {
        val estados = EstadoAcademicoRepositoryFalso(
            EstadoAcademico(seleccionadas = setOf("FIS101", "FIS101L", "FIS101T"))
        )

        val retiradas = RetirarAsignatura(asignaturas, estados)("FIS101")

        assertEquals(listOf("FIS101L", "FIS101T"), retiradas)   // primero el laboratorio, después el taller
        assertTrue(seleccionadas(estados).isEmpty())
    }

    @Test
    fun `retirar algo de lo que nada depende no retira nada mas`() = runTest {
        val estados = EstadoAcademicoRepositoryFalso(EstadoAcademico(seleccionadas = setOf("FIS101", "ELE101")))

        assertTrue(RetirarAsignatura(asignaturas, estados)("ELE101").isEmpty())
        assertEquals(setOf("FIS101"), seleccionadas(estados))
    }

    @Test
    fun `si el correquisito esta aprobado no hace falta tenerlo inscrito`() = runTest {
        val estados = EstadoAcademicoRepositoryFalso(
            EstadoAcademico(aprobadas = setOf("FIS101"), seleccionadas = setOf("FIS101L"))
        )

        assertTrue(RetirarAsignatura(asignaturas, estados)("ELE101").isEmpty())
        assertEquals(setOf("FIS101L"), seleccionadas(estados))
    }

    @Test
    fun `editar una inscrita con un requisito que no se cumple la retira`() = runTest {
        val estados = EstadoAcademicoRepositoryFalso(EstadoAcademico(seleccionadas = setOf("ELE101")))

        EditarAsignatura(asignaturas, estados)(electiva.copy(prerrequisitos = listOf("MAT101")))

        assertTrue(seleccionadas(estados).isEmpty())
    }
}
