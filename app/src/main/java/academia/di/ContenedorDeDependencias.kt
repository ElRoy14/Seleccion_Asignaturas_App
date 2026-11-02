package academia.di

import academia.data.local.BaseDeDatosAcademica
import academia.data.remoto.CuposSimulados
import academia.data.repositorio.AsignaturaRepositoryRoom
import academia.data.repositorio.EstadoAcademicoRepositoryRoom
import academia.domain.casodeuso.AprobarAsignatura
import academia.domain.casodeuso.CrearAsignatura
import academia.domain.casodeuso.InscribirAsignatura
import academia.domain.casodeuso.ObservarCatalogo
import academia.domain.casodeuso.ObservarDetalle
import academia.domain.casodeuso.ObservarDisponibilidad
import academia.domain.casodeuso.ObservarDisponibilidadConCupos
import academia.domain.casodeuso.QuitarAprobada
import academia.domain.casodeuso.RetirarAsignatura
import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.CuposRepository
import academia.domain.repositorio.EstadoAcademicoRepository
import android.content.Context

/**
 * Único lugar que conoce las implementaciones concretas: crea la base de datos, los
 * repositorios y los casos de uso. Hay una sola instancia, la de AplicacionSeleccion.
 */
class ContenedorDeDependencias(contexto: Context) {

    private val baseDeDatos = BaseDeDatosAcademica.crear(contexto)

    // los ViewModels reciben interfaces de domain, nunca las clases Room
    val asignaturas: AsignaturaRepository = AsignaturaRepositoryRoom(baseDeDatos.asignaturaDao())
    val estados: EstadoAcademicoRepository = EstadoAcademicoRepositoryRoom(baseDeDatos.estadoAcademicoDao())
    val cupos: CuposRepository = CuposSimulados(asignaturas)

    val observarCatalogo = ObservarCatalogo(asignaturas)
    val observarDisponibilidad = ObservarDisponibilidad(asignaturas, estados)
    val observarDisponibilidadConCupos = ObservarDisponibilidadConCupos(observarDisponibilidad, cupos)
    val observarDetalle = ObservarDetalle(asignaturas, estados)
    val inscribirAsignatura = InscribirAsignatura(asignaturas, estados)
    val retirarAsignatura = RetirarAsignatura(estados)
    val aprobarAsignatura = AprobarAsignatura(asignaturas, estados)
    val quitarAprobada = QuitarAprobada(estados)
    val crearAsignatura = CrearAsignatura(asignaturas)
}
