package academia.domain.casodeuso

import academia.domain.modelo.Asignatura
import academia.domain.repositorio.AsignaturaRepository
import kotlinx.coroutines.flow.Flow

/** El catálogo completo, sin aplicar reglas. Lo usa el formulario para validar códigos. */
class ObservarCatalogo(private val asignaturas: AsignaturaRepository) {

    operator fun invoke(): Flow<List<Asignatura>> = asignaturas.observarCatalogo()
}
