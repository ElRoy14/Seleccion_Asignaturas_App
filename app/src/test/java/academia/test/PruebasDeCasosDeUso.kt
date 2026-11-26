package academia.test

import academia.domain.casodeuso.AprobarAsignatura
import academia.domain.casodeuso.CrearAsignatura
import academia.domain.casodeuso.InscribirAsignatura
import academia.domain.casodeuso.ObservarDetalle
import academia.domain.casodeuso.ObservarCupos
import academia.domain.casodeuso.ObservarDisponibilidadConCupos
import academia.domain.casodeuso.QuitarAprobada
import academia.domain.casodeuso.RetirarAsignatura
import academia.domain.modelo.Teorica
import academia.domain.modelo.Bloque
import academia.domain.modelo.Dia
import academia.domain.modelo.EstadoAcademico
import academia.domain.modelo.MotivoDeBloqueo
import academia.domain.modelo.Resultado
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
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

    // estas pruebas no tratan de cupos: la fuente no emite nada y la regla de cupos no bloquea
    private val sinCupos = CuposRepositoryFalso(emptyFlow())
    private val observarCupos = ObservarCupos(sinCupos)

    private fun observarDisponibilidad(catalogo: AsignaturaRepositoryFalso, estados: EstadoAcademicoRepositoryFalso) =
        { ObservarDisponibilidadConCupos(catalogo, estados, observarCupos)().map { it.disponibilidad } }

    // ---------------------------------------------------------------- pruebas

    @Test
    fun `inscribir sin el prerrequisito falla y no guarda nada`() = runTest {
        val estados = estados()
        val resultado = InscribirAsignatura(asignaturas, estados, sinCupos)("FIS101")

        assertEquals(
            Resultado.Fallo(listOf(MotivoDeBloqueo.PrerrequisitosPendientes(listOf("MAT101")))),
            resultado
        )
        assertTrue(estados.observarEstado().first().seleccionadas.isEmpty())
    }

    @Test
    fun `inscribir con el prerrequisito aprobado guarda la seleccion`() = runTest {
        val estados = estados("MAT101")
        val resultado = InscribirAsignatura(asignaturas, estados, sinCupos)("FIS101")

        assertEquals(Resultado.Exito(Unit), resultado)
        assertEquals(setOf("FIS101"), estados.observarEstado().first().seleccionadas)
    }

    @Test
    fun `inscribir un codigo que no existe falla`() = runTest {
        assertTrue(InscribirAsignatura(asignaturas, estados(), sinCupos)("NOEXISTE") is Resultado.Fallo)
    }

    @Test
    fun `seleccionar Fisica I mueve Base de Datos I a bloqueadas por choque`() = runTest {
        val estados = estados("MAT101")
        val observar = observarDisponibilidad(asignaturas, estados)

        assertTrue(baseDeDatos in observar().first().disponibles)

        InscribirAsignatura(asignaturas, estados, sinCupos)("FIS101")

        val bloqueadas = observar().first().bloqueadas.toMap()
        assertEquals(listOf(MotivoDeBloqueo.ChoqueDeHorario(fisica)), bloqueadas.getValue(baseDeDatos))
    }

    @Test
    fun `retirar devuelve la asignatura a disponibles`() = runTest {
        val estados = estados("MAT101")
        InscribirAsignatura(asignaturas, estados, sinCupos)("FIS101")
        RetirarAsignatura(asignaturas, estados)("FIS101")

        val disponibilidad = observarDisponibilidad(asignaturas, estados)().first()
        assertTrue(fisica in disponibilidad.disponibles)
        assertTrue(baseDeDatos in disponibilidad.disponibles)
    }

    @Test
    fun `el detalle refleja si la asignatura esta seleccionada`() = runTest {
        val estados = estados("MAT101")
        val observar = ObservarDetalle(asignaturas, estados, observarCupos)

        assertFalse(observar("FIS101").first()!!.seleccionada)
        InscribirAsignatura(asignaturas, estados, sinCupos)("FIS101")
        assertTrue(observar("FIS101").first()!!.seleccionada)
    }

    @Test
    fun `el detalle de un codigo inexistente es null`() = runTest {
        assertEquals(null, ObservarDetalle(asignaturas, estados(), observarCupos)("NOEXISTE").first())
    }

    @Test
    fun `crear una asignatura con codigo repetido devuelve false`() = runTest {
        val crear = CrearAsignatura(asignaturas)

        assertTrue(crear(Teorica("ELE101", "Electiva I", 3)))
        assertFalse(crear(Teorica("ELE101", "Otra electiva", 3)))
        assertEquals(3, asignaturas.observarCatalogo().first().size)
    }

    @Test
    fun `aprobar el prerrequisito desbloquea Fisica I`() = runTest {
        val estados = estados()
        val catalogo = AsignaturaRepositoryFalso(listOf(Teorica("MAT101", "Matemática Básica", 4), fisica))

        assertTrue(AprobarAsignatura(catalogo, estados)("MAT101"))

        assertTrue(fisica in observarDisponibilidad(catalogo, estados)().first().disponibles)
        assertTrue(ObservarDetalle(catalogo, estados, observarCupos)("MAT101").first()!!.aprobada)
    }

    @Test
    fun `aprobar una asignatura seleccionada la saca de la seleccion`() = runTest {
        val estados = estados("MAT101")
        InscribirAsignatura(asignaturas, estados, sinCupos)("FIS101")

        AprobarAsignatura(asignaturas, estados)("FIS101")

        val estado = estados.observarEstado().first()
        assertTrue("FIS101" in estado.aprobadas)
        assertFalse("FIS101" in estado.seleccionadas)
    }

    @Test
    fun `aprobar un codigo que no existe no guarda nada`() = runTest {
        val estados = estados()

        assertFalse(AprobarAsignatura(asignaturas, estados)("NOEXISTE"))
        assertTrue(estados.observarEstado().first().aprobadas.isEmpty())
    }

    @Test
    fun `quitar de aprobadas vuelve a bloquear lo que dependia de ella`() = runTest {
        val estados = estados("MAT101")

        QuitarAprobada(asignaturas, estados)("MAT101")

        val bloqueadas = observarDisponibilidad(asignaturas, estados)().first().bloqueadas.toMap()
        assertEquals(listOf(MotivoDeBloqueo.PrerrequisitosPendientes(listOf("MAT101"))), bloqueadas.getValue(fisica))
    }
}
