package academia.test

import academia.domain.casodeuso.CrearAsignatura
import academia.domain.casodeuso.EditarAsignatura
import academia.domain.casodeuso.Eliminacion
import academia.domain.casodeuso.EliminarAsignatura
import academia.domain.casodeuso.ObservarCatalogo
import academia.domain.modelo.EstadoAcademico
import academia.domain.modelo.Laboratorio
import academia.domain.modelo.Teorica
import academia.domain.reglas.formaCiclo
import academia.ui.nueva.NuevaAsignaturaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Editar y eliminar asignaturas, y la detección de ciclos entre requisitos. */
@OptIn(ExperimentalCoroutinesApi::class)
class PruebasDeEdicion {

    private val matematica = Teorica("MAT101", "Matemática Básica", 4)
    private val calculo = Teorica("MAT201", "Cálculo I", 4, prerrequisitos = listOf("MAT101"))
    private val calculoII = Teorica("MAT301", "Cálculo II", 4, prerrequisitos = listOf("MAT201"))

    private val asignaturas = AsignaturaRepositoryFalso(listOf(matematica, calculo, calculoII))
    private val estados = EstadoAcademicoRepositoryFalso(EstadoAcademico(aprobadas = setOf("MAT101")))

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    private fun formularioPara(codigo: String) = NuevaAsignaturaViewModel(
        ObservarCatalogo(asignaturas), CrearAsignatura(asignaturas), EditarAsignatura(asignaturas, estados), codigo
    )

    // ---------------------------------------------------------------- ciclos

    @Test
    fun `pedir como requisito algo que ya depende de ti es un ciclo`() {
        val catalogo = listOf(matematica, calculo, calculoII)

        assertTrue(formaCiclo("MAT101", listOf("MAT301"), catalogo))   // MAT301 → MAT201 → MAT101
        assertFalse(formaCiclo("MAT301", listOf("MAT101"), catalogo))
    }

    // ---------------------------------------------------------------- eliminar

    @Test
    fun `no se elimina una asignatura que otra pide como requisito`() = runTest {
        val resultado = EliminarAsignatura(asignaturas, estados)("MAT101")

        assertEquals(Eliminacion.EsRequisitoDe(listOf("MAT201")), resultado)
        assertEquals(3, asignaturas.observarCatalogo().first().size)
    }

    @Test
    fun `eliminar quita la asignatura y lo que el estudiante tenia de ella`() = runTest {
        estados.seleccionar("MAT301")

        val resultado = EliminarAsignatura(asignaturas, estados)("MAT301")

        assertEquals(Eliminacion.Eliminada, resultado)
        assertFalse(asignaturas.observarCatalogo().first().any { it.codigo == "MAT301" })
        assertFalse("MAT301" in estados.observarEstado().first().seleccionadas)
    }

    @Test
    fun `eliminar un codigo inexistente lo dice`() = runTest {
        assertEquals(Eliminacion.NoExiste, EliminarAsignatura(asignaturas, estados)("NOEXISTE"))
    }

    // ---------------------------------------------------------------- editar

    @Test
    fun `editar una asignatura que no existe devuelve false`() = runTest {
        assertFalse(EditarAsignatura(asignaturas, estados)(Teorica("NOEXISTE", "X", 3)))
    }

    @Test
    fun `el formulario de edicion llega con los datos y el codigo fijo`() {
        val vm = formularioPara("MAT201")

        assertTrue(vm.uiState.editando)
        assertEquals("MAT201", vm.uiState.codigo)
        assertEquals("Cálculo I", vm.uiState.nombre)
        assertEquals("MAT101", vm.uiState.prerrequisitos)

        vm.alCambiarCodigo("OTRO")
        assertEquals("MAT201", vm.uiState.codigo)
    }

    @Test
    fun `editar guarda los cambios en la misma asignatura`() = runTest {
        val vm = formularioPara("MAT201")
        vm.alCambiarNombre("Cálculo Diferencial")
        vm.alCambiarLaboratorio(true)

        vm.guardar()

        assertTrue(vm.uiState.guardada)
        val catalogo = asignaturas.observarCatalogo().first()
        assertEquals(3, catalogo.size)
        assertEquals(
            Laboratorio("MAT201", "Cálculo Diferencial", 4, prerrequisitos = listOf("MAT101")),
            catalogo.first { it.codigo == "MAT201" }
        )
    }

    @Test
    fun `al editar no se puede crear un ciclo`() {
        val vm = formularioPara("MAT101")

        vm.alCambiarPrerrequisitos("MAT301")

        assertEquals("Esos requisitos forman un ciclo: alguno ya depende de MAT101", vm.uiState.error)
    }
}
