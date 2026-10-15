package academia.domain.casodeuso

import academia.domain.repositorio.EstadoAcademicoRepository

/** Quita una asignatura de la selección del período. */
class RetirarAsignatura(private val estados: EstadoAcademicoRepository) {

    suspend operator fun invoke(codigo: String) = estados.retirar(codigo)
}
