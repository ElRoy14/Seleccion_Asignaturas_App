package academia.test

import academia.domain.modelo.Cupos
import academia.domain.modelo.Disponibilidad
import academia.domain.modelo.DisponibilidadConCupos
import academia.domain.modelo.MotivoDeBloqueo
import academia.domain.modelo.Teorica
import academia.ui.comun.coincide
import academia.ui.comun.textoCreditos
import academia.ui.lista.agrupar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Cómo la lista agrupa y filtra lo que le llega del dominio. */
class PruebasDeLista {

    private val calculo = Teorica("MAT201", "Cálculo I", 4)
    private val matematica = Teorica("MAT101", "Matemática Básica", 4)
    private val fisica = Teorica("FIS101", "Física I", 4)
    private val electiva = Teorica("ELE101", "Electiva I", 3)

    private val dato = DisponibilidadConCupos(
        Disponibilidad(
            disponibles = listOf(electiva),
            bloqueadas = listOf(
                matematica to listOf(MotivoDeBloqueo.YaAprobada),
                calculo to listOf(MotivoDeBloqueo.YaSeleccionada),
                fisica to listOf(MotivoDeBloqueo.PrerrequisitosPendientes(listOf("MAT102")))
            )
        ),
        Cupos.Cargando
    )

    @Test
    fun `la busqueda ignora mayusculas y tildes y mira codigo y nombre`() {
        assertTrue(coincide(calculo, "calculo"))
        assertTrue(coincide(calculo, "CÁLC"))
        assertTrue(coincide(calculo, "mat2"))
        assertTrue(coincide(calculo, "  "))
        assertFalse(coincide(calculo, "fisica"))
    }

    @Test
    fun `lo inscrito y lo aprobado salen en sus propias secciones`() {
        val estado = agrupar(dato, verBloqueadas = true, busqueda = "")

        assertEquals(listOf(calculo), estado.inscritas)
        assertEquals(listOf(electiva), estado.disponibles)
        assertEquals(listOf(matematica), estado.aprobadas)
        assertEquals(listOf(fisica), estado.bloqueadas.map { it.first })
    }

    @Test
    fun `la busqueda filtra todas las secciones`() {
        val estado = agrupar(dato, verBloqueadas = true, busqueda = "fís")

        assertTrue(estado.inscritas.isEmpty() && estado.disponibles.isEmpty() && estado.aprobadas.isEmpty())
        assertEquals(listOf(fisica), estado.bloqueadas.map { it.first })
        assertFalse(estado.sinResultados)
    }

    @Test
    fun `sin resultados cuando la busqueda no encuentra nada`() {
        val estado = agrupar(dato, verBloqueadas = false, busqueda = "química")

        assertTrue(estado.sinResultados)
        assertTrue(estado.buscando)
    }

    @Test
    fun `un credito va en singular`() {
        assertEquals("1 crédito", textoCreditos(1))
        assertEquals("4 créditos", textoCreditos(4))
    }
}
