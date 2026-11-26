package academia.test

import academia.domain.casodeuso.CrearAsignatura
import academia.domain.casodeuso.EditarAsignatura
import academia.domain.casodeuso.ObservarCatalogo
import academia.domain.modelo.Bloque
import academia.domain.modelo.Dia
import academia.domain.modelo.Laboratorio
import academia.domain.modelo.Teorica
import academia.ui.nueva.NuevaAsignaturaViewModel
import academia.ui.nueva.leerHora
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalTime

/** El formulario de nueva asignatura: horas, bloques de horario, validación y guardado. */
@OptIn(ExperimentalCoroutinesApi::class)
class PruebasDelFormulario {

    private val asignaturas = AsignaturaRepositoryFalso(listOf(Teorica("FIS101", "Física I", 4)))
    private lateinit var vm: NuevaAsignaturaViewModel

    @Before
    fun preparar() {
        // viewModelScope usa Dispatchers.Main, que en una prueba JVM no existe
        Dispatchers.setMain(UnconfinedTestDispatcher())
        vm = NuevaAsignaturaViewModel(ObservarCatalogo(asignaturas), CrearAsignatura(asignaturas), EditarAsignatura(asignaturas, EstadoAcademicoRepositoryFalso()))
    }

    @After
    fun limpiar() = Dispatchers.resetMain()

    private fun llenarBasico(codigo: String = "FIS101L") {
        vm.alCambiarCodigo(codigo)
        vm.alCambiarNombre("Laboratorio de Física I")
        vm.alCambiarCreditos("1")
    }

    private fun agregarBloque(dia: Dia, inicio: String, fin: String) {
        vm.alCambiarDiaDelBloque(dia)
        vm.alCambiarInicioDelBloque(inicio)
        vm.alCambiarFinDelBloque(fin)
        vm.alAgregarBloque()
    }

    @Test
    fun `las horas se pueden escribir de varias formas`() {
        assertEquals(LocalTime.of(8, 0), leerHora("8"))
        assertEquals(LocalTime.of(8, 30), leerHora("8:30"))
        assertEquals(LocalTime.of(8, 30), leerHora("830"))
        assertEquals(LocalTime.of(14, 0), leerHora("1400"))
        assertEquals(LocalTime.of(14, 0), leerHora(" 14:00 "))
        assertNull(leerHora("25:00"))
        assertNull(leerHora("8:75"))
        assertNull(leerHora("ocho"))
    }

    @Test
    fun `los bloques se agregan ordenados por dia y hora`() {
        agregarBloque(Dia.VIERNES, "14", "16")
        agregarBloque(Dia.LUNES, "1000", "12:00")

        assertEquals(listOf(Dia.LUNES, Dia.VIERNES), vm.uiState.horario.map { it.dia })
        assertEquals("", vm.uiState.bloqueNuevo.inicio)   // la fila queda lista para otro bloque
    }

    @Test
    fun `un bloque que termina antes de empezar no se agrega`() {
        agregarBloque(Dia.LUNES, "10:00", "08:00")

        assertTrue(vm.uiState.horario.isEmpty())
        assertEquals("La hora de fin debe ser después de la de inicio", vm.uiState.bloqueNuevo.error)
    }

    @Test
    fun `un bloque que se cruza con otro del mismo horario no se agrega`() {
        agregarBloque(Dia.LUNES, "08:00", "10:00")
        agregarBloque(Dia.LUNES, "09:00", "11:00")

        assertEquals(1, vm.uiState.horario.size)
        assertEquals("Ese bloque se cruza con otro del mismo horario", vm.uiState.bloqueNuevo.error)
    }

    @Test
    fun `un correquisito inexistente impide guardar`() {
        llenarBasico()
        vm.alCambiarCorrequisitos("QUI101")

        vm.guardar()

        assertEquals("Algún correquisito no existe en el catálogo", vm.uiState.error)
        assertTrue(vm.uiState.mostrarError)
    }

    @Test
    fun `una asignatura no puede ser requisito de si misma`() {
        llenarBasico()
        vm.alCambiarPrerrequisitos("fis101l")

        assertEquals("Una asignatura no puede ser requisito de sí misma", vm.uiState.error)
    }

    @Test
    fun `guarda un laboratorio con correquisito y horario`() = runTest {
        llenarBasico()
        vm.alCambiarLaboratorio(true)
        vm.alCambiarCorrequisitos("fis101")
        agregarBloque(Dia.VIERNES, "14:00", "16:00")

        vm.guardar()

        assertTrue(vm.uiState.guardada)
        val guardada = asignaturas.observarCatalogo().first().last()
        assertEquals(
            Laboratorio(
                "FIS101L", "Laboratorio de Física I", 1,
                correquisitos = listOf("FIS101"),
                horario = listOf(Bloque(Dia.VIERNES, LocalTime.of(14, 0), LocalTime.of(16, 0)))
            ),
            guardada
        )
    }
}
