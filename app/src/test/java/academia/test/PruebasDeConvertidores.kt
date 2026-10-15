package academia.test

import academia.data.local.Convertidores
import academia.data.semilla.CatalogoInicial
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lo que se guarda como texto en Room debe volver igual al leerlo. */
class PruebasDeConvertidores {

    private val convertidores = Convertidores()

    @Test
    fun `los requisitos vuelven iguales, incluida la lista vacia`() {
        listOf(emptyList(), listOf("MAT101"), listOf("INF101", "MAT101")).forEach { codigos ->
            assertEquals(codigos, convertidores.aCodigos(convertidores.deCodigos(codigos)))
        }
    }

    @Test
    fun `el horario de todo el catalogo inicial vuelve igual`() {
        CatalogoInicial.asignaturas.forEach { asignatura ->
            val texto = convertidores.deHorario(asignatura.horario)
            assertEquals(asignatura.horario, convertidores.aHorario(texto))
        }
    }

    @Test
    fun `un horario vacio se guarda como texto vacio`() {
        assertEquals("", convertidores.deHorario(emptyList()))
        assertEquals(emptyList<Any>(), convertidores.aHorario(""))
    }
}
