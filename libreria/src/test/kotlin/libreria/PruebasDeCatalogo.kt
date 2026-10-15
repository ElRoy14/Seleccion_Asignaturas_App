package libreria

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PruebasDeCatalogo {

    private sealed interface Figura
    private data class Circulo(val radio: Int) : Figura
    private data class Cuadrado(val lado: Int) : Figura

    @Test
    fun `un catalogo de Int sirve donde se pide uno de Number`() {
        val enteros: Catalogo<Int> = catalogoDe(1, 2, 3)

        // Compila gracias a `out T`; con un Catalogo<T> invariante sería un error de tipos
        val numeros: Catalogo<Number> = enteros

        assertEquals(6.0, numeros.acumular(0.0) { suma, n -> suma + n.toDouble() }, 0.0)
    }

    @Test
    fun `transformar y filtrar se componen sin modificar el original`() {
        val original = catalogoDe(1, 2, 3, 4, 5)

        val resultado = original.filtrar { it % 2 == 1 }.transformar { it * 10 }

        assertEquals(listOf(10, 30, 50), resultado.aLista())
        assertEquals(listOf(1, 2, 3, 4, 5), original.aLista())
    }

    @Test
    fun `acumular recorre los elementos en orden`() {
        val letras = catalogoDe("a", "b", "c")

        assertEquals("abc", letras.acumular("") { texto, letra -> texto + letra })
    }

    @Test
    fun `reducir combina los elementos y devuelve null si no hay ninguno`() {
        assertEquals(9, catalogoDe(4, 9, 2).reducir { a, b -> maxOf(a, b) })
        assertNull(catalogoDe<Int>().reducir { a, b -> a + b })
    }

    @Test
    fun `buscar devuelve el primero que cumple o null`() {
        val catalogo = catalogoDe("MAT101", "FIS101", "FIS101L")

        assertEquals("FIS101", catalogo.buscar { it.startsWith("FIS") })
        assertNull(catalogo.buscar { it.startsWith("QUI") })
    }

    @Test
    fun `construirCatalogo junta los elementos agregados en el bloque`() {
        val catalogo = construirCatalogo {
            agregar("uno")
            agregar("dos")
        }

        assertEquals(listOf("uno", "dos"), catalogo.aLista())
    }

    @Test
    fun `ordenado respeta el orden natural`() {
        assertEquals(listOf(1, 2, 3, 5), catalogoDe(3, 1, 5, 2).ordenado())
        assertEquals(listOf("FIS101", "INF101", "MAT101"), catalogoDe("MAT101", "FIS101", "INF101").ordenado())
    }

    @Test
    fun `deTipo filtra solo el subtipo pedido`() {
        val figuras: Catalogo<Figura> = catalogoDe(Circulo(1), Cuadrado(2), Circulo(3))

        val circulos: List<Circulo> = figuras.deTipo<Circulo>()

        assertEquals(listOf(Circulo(1), Circulo(3)), circulos)
        assertTrue(figuras.deTipo<String>().isEmpty())
    }
}
