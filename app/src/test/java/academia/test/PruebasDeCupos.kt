package academia.test

import academia.domain.casodeuso.InscribirAsignatura
import academia.domain.casodeuso.ObservarCupos
import academia.domain.casodeuso.ObservarDetalle
import academia.domain.casodeuso.ObservarDisponibilidadConCupos
import academia.domain.modelo.Cupos
import academia.domain.modelo.DisponibilidadConCupos
import academia.domain.modelo.MotivoDeBloqueo
import academia.domain.modelo.Resultado
import academia.domain.modelo.Teorica
import academia.domain.repositorio.FalloDeCupos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.transformWhile
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PRUEBAS DE DISPONIBILIDAD CON CUPOS.
 *
 * Los cupos vienen de un repositorio falso con guion; las esperas entre reintentos usan el
 * tiempo virtual de runTest, así que las pruebas no esperan de verdad.
 */
class PruebasDeCupos {

    private val matematica = Teorica("MAT101", "Matemática Básica", 4)
    private val electiva = Teorica("ELE101", "Electiva I", 3)

    private val asignaturas = AsignaturaRepositoryFalso(listOf(matematica, electiva))
    private val estados = EstadoAcademicoRepositoryFalso()

    private fun observar(cupos: CuposRepositoryFalso) =
        ObservarDisponibilidadConCupos(asignaturas, estados, ObservarCupos(cupos))

    /** Emite [libres] y luego se cae. */
    private fun seCaeDespuesDe(libres: Map<String, Int>): Flow<Map<String, Int>> = flow {
        emit(libres)
        throw FalloDeCupos("sin conexión")
    }

    private val siempreFalla: Flow<Map<String, Int>> = flow { throw FalloDeCupos("sin conexión") }

    private suspend fun Flow<DisponibilidadConCupos>.primeraCon(condicion: (Cupos) -> Boolean) =
        withTimeout(60_000) { first { condicion(it.cupos) } }

    // ---------------------------------------------------------------- pruebas

    @Test
    fun `el mapa vacio no llega como cupos`() = runTest {
        val cupos = CuposRepositoryFalso(flowOf(emptyMap(), mapOf("MAT101" to 12)))

        // combine puede juntar emisiones seguidas, así que no se exige ver cada una
        val vistos = observar(cupos)().map { it.cupos }
            .transformWhile { emit(it); it !is Cupos.EnVivo }
            .toList()

        assertEquals(Cupos.EnVivo(mapOf("MAT101" to 12)), vistos.last())
        assertTrue(vistos.dropLast(1).all { it == Cupos.Cargando })
    }

    @Test
    fun `sin cupos libres la asignatura queda bloqueada`() = runTest {
        val cupos = CuposRepositoryFalso(flowOf(mapOf("MAT101" to 12, "ELE101" to 0)))

        val dato = observar(cupos)().primeraCon { it is Cupos.EnVivo }

        assertEquals(listOf(matematica), dato.disponibilidad.disponibles)
        assertEquals(listOf(electiva to listOf(MotivoDeBloqueo.SinCupos)), dato.disponibilidad.bloqueadas)
    }

    @Test
    fun `mientras no hay dato de cupos nadie queda bloqueado por cupos`() = runTest {
        val cupos = CuposRepositoryFalso(siempreFalla)

        val dato = observar(cupos)().primeraCon { it == Cupos.NoDisponibles }

        assertEquals(listOf(matematica, electiva), dato.disponibilidad.disponibles)
    }

    @Test
    fun `lo ya seleccionado no se marca sin cupos`() = runTest {
        estados.seleccionar("ELE101")
        val cupos = CuposRepositoryFalso(flowOf(mapOf("MAT101" to 12, "ELE101" to 0)))

        val dato = observar(cupos)().primeraCon { it is Cupos.EnVivo }

        assertEquals(listOf(MotivoDeBloqueo.YaSeleccionada), dato.disponibilidad.bloqueadas.toMap()[electiva])
    }

    @Test
    fun `inscribir sin cupos falla y no guarda nada`() = runTest {
        val cupos = CuposRepositoryFalso(flowOf()).apply { actuales = mapOf("ELE101" to 0) }

        val resultado = InscribirAsignatura(asignaturas, estados, cupos)("ELE101")

        assertEquals(Resultado.Fallo(listOf(MotivoDeBloqueo.SinCupos)), resultado)
        assertTrue(estados.observarEstado().first().seleccionadas.isEmpty())
    }

    @Test
    fun `el detalle muestra los cupos libres y el motivo`() = runTest {
        val cupos = CuposRepositoryFalso(flowOf(mapOf("MAT101" to 12, "ELE101" to 0)))
        val observarDetalle = ObservarDetalle(asignaturas, estados, ObservarCupos(cupos))

        val detalle = withTimeout(60_000) { observarDetalle("ELE101").first { it?.cuposLibres != null } }!!

        assertEquals(0, detalle.cuposLibres)
        assertEquals(listOf(MotivoDeBloqueo.SinCupos), detalle.motivos)
    }

    @Test
    fun `un fallo se reintenta y los cupos se recuperan`() = runTest {
        val cupos = CuposRepositoryFalso(
            seCaeDespuesDe(mapOf("MAT101" to 12)),
            flowOf(mapOf("MAT101" to 11))
        )

        observar(cupos)().primeraCon { it == Cupos.EnVivo(mapOf("MAT101" to 11)) }

        assertEquals(2, cupos.suscripciones)
    }

    @Test
    fun `sin recuperacion quedan NoDisponibles tras agotar los reintentos`() = runTest {
        val cupos = CuposRepositoryFalso(siempreFalla)

        observar(cupos)().primeraCon { it == Cupos.NoDisponibles }

        assertEquals(1 + 3, cupos.suscripciones)   // la primera vez más 3 reintentos
    }

    @Test
    fun `sin cupos la lista sigue reaccionando a Room`() = runTest {
        val cupos = CuposRepositoryFalso(siempreFalla)
        val vistos = mutableListOf<DisponibilidadConCupos>()
        val coleccion = launch { observar(cupos)().collect { vistos += it } }
        advanceUntilIdle()
        assertEquals(Cupos.NoDisponibles, vistos.last().cupos)

        // la misma colección, después del fallo: el catch no cortó el flujo de Room
        estados.seleccionar("MAT101")
        advanceUntilIdle()

        assertEquals(listOf(electiva), vistos.last().disponibilidad.disponibles)
        assertEquals(Cupos.NoDisponibles, vistos.last().cupos)
        coleccion.cancel()
    }

    @Test
    fun `fallos aislados no agotan los reintentos`() = runTest {
        // seis caídas, cada una después de un dato bueno: nunca hay más de una seguida
        val caidas = (1..6).map { seCaeDespuesDe(mapOf("MAT101" to 20 - it)) }.toTypedArray()
        val cupos = CuposRepositoryFalso(*caidas, flowOf(mapOf("MAT101" to 5)))

        observar(cupos)().primeraCon { it == Cupos.EnVivo(mapOf("MAT101" to 5)) }

        assertTrue(cupos.suscripciones > 1 + 3)
    }
}
