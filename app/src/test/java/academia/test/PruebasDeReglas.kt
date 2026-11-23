package academia.test

import academia.domain.modelo.Laboratorio
import academia.domain.modelo.Teorica
import academia.domain.modelo.Bloque
import academia.domain.modelo.Dia
import academia.domain.modelo.EstadoAcademico
import academia.domain.modelo.MotivoDeBloqueo
import academia.domain.reglas.CREDITOS_MAXIMOS_POR_PERIODO
import academia.domain.reglas.bloqueadas
import academia.domain.reglas.creditosInscritos
import academia.domain.reglas.disponibles
import academia.domain.reglas.motivosDeBloqueo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalTime

/**
 * PRUEBAS DE LAS REGLAS DE SELECCIÓN.
 *
 * Las reglas son funciones puras: cada prueba arma un catálogo y un estado,
 * llama a la función y revisa el resultado. No hacen falta dobles de prueba.
 *
 * Ejecutar con:  ./gradlew :app:testDebugUnitTest
 */
class PruebasDeReglas {

    // ---------------------------------------------------------------- datos de prueba

    private fun bloque(dia: Dia, inicio: String, fin: String) =
        Bloque(dia, LocalTime.parse(inicio), LocalTime.parse(fin))

    private val fisica = Teorica(
        "FIS101", "Física I", 4, prerrequisitos = listOf("MAT101"),
        horario = listOf(bloque(Dia.LUNES, "14:00", "16:00"))
    )
    private val laboratorio = Laboratorio(
        "FIS101L", "Laboratorio de Física I", 1, correquisitos = listOf("FIS101"),
        horario = listOf(bloque(Dia.VIERNES, "14:00", "16:00"))
    )
    private val baseDeDatos = Teorica(
        "INF202", "Base de Datos I", 4,
        horario = listOf(bloque(Dia.LUNES, "14:00", "16:00")) // mismo bloque que Física
    )
    private val electiva = Teorica(
        "ELE101", "Electiva I", 3,
        horario = listOf(bloque(Dia.LUNES, "16:00", "18:00")) // empieza justo cuando termina Física
    )

    private val catalogo = listOf(fisica, laboratorio, baseDeDatos, electiva)

    // ---------------------------------------------------------------- pruebas

    @Test
    fun `sin MAT101 aprobada, Fisica I queda bloqueada por prerrequisito`() {
        assertEquals(
            listOf(MotivoDeBloqueo.PrerrequisitosPendientes(listOf("MAT101"))),
            motivosDeBloqueo(fisica, EstadoAcademico(), catalogo)
        )
    }

    @Test
    fun `con MAT101 aprobada, Fisica I queda disponible`() {
        assertTrue(fisica in disponibles(catalogo, EstadoAcademico(aprobadas = setOf("MAT101"))))
    }

    @Test
    fun `el laboratorio esta bloqueado por correquisito antes de seleccionar Fisica I`() {
        val antes = EstadoAcademico(aprobadas = setOf("MAT101"))
        assertEquals(
            listOf(MotivoDeBloqueo.CorrequisitosPendientes(listOf("FIS101"))),
            motivosDeBloqueo(laboratorio, antes, catalogo)
        )
    }

    @Test
    fun `el laboratorio aparece despues de seleccionar Fisica I`() {
        val despues = EstadoAcademico(aprobadas = setOf("MAT101"), seleccionadas = setOf("FIS101"))
        assertTrue(laboratorio in disponibles(catalogo, despues))
    }

    @Test
    fun `el laboratorio aparece si Fisica I ya esta aprobada`() {
        val estado = EstadoAcademico(aprobadas = setOf("MAT101", "FIS101"))
        assertTrue(laboratorio in disponibles(catalogo, estado))
    }

    @Test
    fun `Base de Datos I queda bloqueada por chocar con Fisica I`() {
        val estado = EstadoAcademico(aprobadas = setOf("MAT101"), seleccionadas = setOf("FIS101"))
        assertEquals(
            listOf(MotivoDeBloqueo.ChoqueDeHorario(fisica)),
            motivosDeBloqueo(baseDeDatos, estado, catalogo)
        )
    }

    @Test
    fun `bloques contiguos no chocan`() {
        val estado = EstadoAcademico(aprobadas = setOf("MAT101"), seleccionadas = setOf("FIS101"))
        assertTrue(electiva in disponibles(catalogo, estado))
    }

    @Test
    fun `una aprobada y una seleccionada salen como bloqueadas por duplicado`() {
        val estado = EstadoAcademico(aprobadas = setOf("MAT101", "INF202"), seleccionadas = setOf("FIS101"))
        val resultado = bloqueadas(catalogo, estado).toMap()
        assertTrue(MotivoDeBloqueo.YaAprobada in resultado.getValue(baseDeDatos))
        assertTrue(MotivoDeBloqueo.YaSeleccionada in resultado.getValue(fisica))
    }

    @Test
    fun `disponibles y bloqueadas reparten el catalogo sin solaparse`() {
        val estado = EstadoAcademico(aprobadas = setOf("MAT101", "INF202"), seleccionadas = setOf("FIS101"))
        val bloqueadasPorAsignatura = bloqueadas(catalogo, estado).toMap()
        assertEquals(
            catalogo.sorted(),
            (disponibles(catalogo, estado) + bloqueadasPorAsignatura.keys).sorted()
        )
    }

    // ---------------------------------------------------------------- límite de créditos

    // 7 asignaturas de 3 créditos, sin requisitos ni horario: inscribir 6 suma 18 créditos
    private val muchas = (1..7).map { Teorica("ASG10$it", "Asignatura $it", 3) }

    @Test
    fun `no se puede pasar del maximo de creditos del periodo`() {
        val estado = EstadoAcademico(seleccionadas = (1..6).map { "ASG10$it" }.toSet())   // 18 créditos

        assertEquals(18, creditosInscritos(estado, muchas))
        assertEquals(
            listOf(MotivoDeBloqueo.ExcedeCreditos(inscritos = 18, maximo = CREDITOS_MAXIMOS_POR_PERIODO)),
            motivosDeBloqueo(muchas.last(), estado, muchas)
        )
    }

    @Test
    fun `llegar justo al maximo esta permitido`() {
        val dos = Teorica("ASG200", "De dos créditos", 2)
        val catalogo = muchas + dos
        val estado = EstadoAcademico(seleccionadas = (1..6).map { "ASG10$it" }.toSet())   // 18 + 2 = 20

        assertTrue(motivosDeBloqueo(dos, estado, catalogo).isEmpty())
    }

    @Test
    fun `lo aprobado no cuenta para el limite`() {
        val estado = EstadoAcademico(aprobadas = (1..6).map { "ASG10$it" }.toSet())

        assertEquals(0, creditosInscritos(estado, muchas))
        assertTrue(motivosDeBloqueo(muchas.last(), estado, muchas).isEmpty())
    }
}
