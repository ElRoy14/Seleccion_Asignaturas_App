package academia.test

import academia.domain.casodeuso.CrearAsignatura
import academia.domain.casodeuso.InscribirAsignatura
import academia.domain.casodeuso.ObservarDetalle
import academia.domain.casodeuso.ObservarDisponibilidad
import academia.domain.casodeuso.RetirarAsignatura
import academia.domain.modelo.Teorica
import academia.domain.modelo.Bloque
import academia.domain.modelo.Dia
import academia.domain.modelo.EstadoAcademico
import academia.domain.modelo.MotivoDeBloqueo
import academia.domain.modelo.Resultado
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

/**
 * PRUEBAS DE LOS CASOS DE USO.
 *
 * Los repositorios son falsos (en memoria), así que no hace falta Room ni emulador.
 *
 * Ejecutar con:  ./gradlew :app:testDebugUnitTest
 */
class PruebasDeCasosDeUso {

    // ---------------------------------------------------------------- datos de prueba

    private fun bloque(dia: Dia, inicio: String, fin: String) =
        Bloque(dia, LocalTime.parse(inicio), LocalTime.parse(fin))

    private val fisica = Teorica(
        "FIS101", "Física I", 4, prerrequisitos = listOf("MAT101"),
        horario = listOf(bloque(Dia.LUNES, "14:00", "16:00"))
    )
    private val baseDeDatos = Teorica(
        "INF202", "Base de Datos I", 4,
        horario = listOf(bloque(Dia.LUNES, "14:00", "16:00")) // mismo bloque que Física
    )

    private val asignaturas = AsignaturaRepositoryFalso(listOf(fisica, baseDeDatos))

    private fun estados(vararg aprobadas: String) =
        EstadoAcademicoRepositoryFalso(EstadoAcademico(aprobadas = aprobadas.toSet()))

    // ---------------------------------------------------------------- pruebas

    @Test
    fun `inscribir sin el prerrequisito falla y no guarda nada`() = runTest {
        val estados = estados()
        val resultado = InscribirAsignatura(asignaturas, estados)("FIS101")

        assertEquals(
            Resultado.Fallo(listOf(MotivoDeBloqueo.PrerrequisitosPendientes(listOf("MAT101")))),
            resultado
        )
        assertTrue(estados.observarEstado().first().seleccionadas.isEmpty())
    }

    @Test
    fun `inscribir con el prerrequisito aprobado guarda la seleccion`() = runTest {
        val estados = estados("MAT101")
        val resultado = InscribirAsignatura(asignaturas, estados)("FIS101")

        assertEquals(Resultado.Exito(Unit), resultado)
        assertEquals(setOf("FIS101"), estados.observarEstado().first().seleccionadas)
    }

    @Test
    fun `inscribir un codigo que no existe falla`() = runTest {
        assertTrue(InscribirAsignatura(asignaturas, estados())("NOEXISTE") is Resultado.Fallo)
    }

    @Test
    fun `seleccionar Fisica I mueve Base de Datos I a bloqueadas por choque`() = runTest {
        val estados = estados("MAT101")
        val observar = ObservarDisponibilidad(asignaturas, estados)

        assertTrue(baseDeDatos in observar().first().disponibles)

        InscribirAsignatura(asignaturas, estados)("FIS101")

        val bloqueadas = observar().first().bloqueadas.toMap()
        assertEquals(listOf(MotivoDeBloqueo.ChoqueDeHorario(fisica)), bloqueadas.getValue(baseDeDatos))
    }

    @Test
    fun `retirar devuelve la asignatura a disponibles`() = runTest {
        val estados = estados("MAT101")
        InscribirAsignatura(asignaturas, estados)("FIS101")
        RetirarAsignatura(estados)("FIS101")

        val disponibilidad = ObservarDisponibilidad(asignaturas, estados)().first()
        assertTrue(fisica in disponibilidad.disponibles)
        assertTrue(baseDeDatos in disponibilidad.disponibles)
    }

    @Test
    fun `el detalle refleja si la asignatura esta seleccionada`() = runTest {
        val estados = estados("MAT101")
        val observar = ObservarDetalle(asignaturas, estados)

        assertFalse(observar("FIS101").first()!!.seleccionada)
        InscribirAsignatura(asignaturas, estados)("FIS101")
        assertTrue(observar("FIS101").first()!!.seleccionada)
    }

    @Test
    fun `el detalle de un codigo inexistente es null`() = runTest {
        assertEquals(null, ObservarDetalle(asignaturas, estados())("NOEXISTE").first())
    }

    @Test
    fun `crear una asignatura con codigo repetido devuelve false`() = runTest {
        val crear = CrearAsignatura(asignaturas)

        assertTrue(crear(Teorica("ELE101", "Electiva I", 3)))
        assertFalse(crear(Teorica("ELE101", "Otra electiva", 3)))
        assertEquals(3, asignaturas.observarCatalogo().first().size)
    }
}
