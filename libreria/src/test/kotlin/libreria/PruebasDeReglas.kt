package libreria

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PruebasDeReglas {

    private val noVacio = Regla<String, String> { texto ->
        if (texto.isNotEmpty()) Veredicto.Cumple else Veredicto.NoCumple("vacío")
    }

    private val corto = Regla<String, String> { texto ->
        if (texto.length <= 6) Veredicto.Cumple else Veredicto.NoCumple("largo")
    }

    private val sinEspacios = Regla<String, String> { texto ->
        if (' ' !in texto) Veredicto.Cumple else Veredicto.NoCumple("espacios")
    }

    @Test
    fun `evaluarTodas acumula los fallos de varias reglas en orden`() {
        val reglas = listOf(noVacio, corto, sinEspacios)

        assertEquals(listOf("largo", "espacios"), reglas.evaluarTodas("MAT 1010"))
    }

    @Test
    fun `evaluarTodas devuelve una lista vacia si todas se cumplen`() {
        assertTrue(listOf(noVacio, corto, sinEspacios).evaluarTodas("MAT101").isEmpty())
    }

    @Test
    fun `una regla de Any sirve donde se pide una regla de String`() {
        val noNulo = Regla<Any?, String> { valor ->
            if (valor != null) Veredicto.Cumple else Veredicto.NoCumple("nulo")
        }

        // Compila gracias a `in T`: lo que comprueba cualquier valor también comprueba un String
        val reglas: List<Regla<String, String>> = listOf(noNulo, noVacio)

        assertEquals(listOf("vacío"), reglas.evaluarTodas(""))
    }
}
