package academia.domain.casodeuso

import academia.domain.modelo.Asignatura
import academia.domain.repositorio.AsignaturaRepository

/** Agrega una asignatura al catálogo. Devuelve false si el código ya existe. */
class CrearAsignatura(private val asignaturas: AsignaturaRepository) {

    suspend operator fun invoke(asignatura: Asignatura): Boolean = asignaturas.agregar(asignatura)
}
