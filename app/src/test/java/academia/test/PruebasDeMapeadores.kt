package academia.test

import academia.data.local.AsignaturaEntity
import academia.data.mapeo.aDominio
import academia.data.mapeo.aEntidad
import academia.data.semilla.CatalogoInicial
import academia.domain.modelo.Laboratorio
import academia.domain.modelo.Teorica
import libreria.Catalogo
import libreria.deTipo
import org.junit.Assert.assertEquals
import org.junit.Test

/** El subtipo de Asignatura debe sobrevivir a la ida y vuelta por Room. */
class PruebasDeMapeadores {

    @Test
    fun `cada asignatura del catalogo inicial vuelve igual y con su subtipo`() {
        CatalogoInicial.asignaturas.forEach { asignatura ->
            assertEquals(asignatura, asignatura.aEntidad().aDominio())
        }
    }

    @Test
    fun `el tipo guardado corresponde al subtipo`() {
        assertEquals(AsignaturaEntity.TEORICA, Teorica("MAT101", "Matemática Básica", 4).aEntidad().tipo)
        assertEquals(AsignaturaEntity.LABORATORIO, Laboratorio("FIS101L", "Laboratorio de Física I", 1).aEntidad().tipo)
    }

    @Test
    fun `en el catalogo inicial el unico laboratorio es FIS101L`() {
        val laboratorios = Catalogo(CatalogoInicial.asignaturas).deTipo<Laboratorio>()

        assertEquals(listOf("FIS101L"), laboratorios.map { it.codigo })
    }
}
