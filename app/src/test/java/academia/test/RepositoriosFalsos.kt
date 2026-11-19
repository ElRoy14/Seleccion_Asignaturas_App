package academia.test

import academia.domain.modelo.Asignatura
import academia.domain.modelo.EstadoAcademico
import academia.domain.repositorio.AsignaturaRepository
import academia.domain.repositorio.CuposRepository
import academia.domain.repositorio.EstadoAcademicoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update

/** Catálogo en memoria: se comporta como Room (emite al cambiar) sin necesitar Android. */
class AsignaturaRepositoryFalso(inicial: List<Asignatura> = emptyList()) : AsignaturaRepository {

    private val catalogo = MutableStateFlow(inicial)

    override fun observarCatalogo(): Flow<List<Asignatura>> = catalogo

    override suspend fun buscar(codigo: String): Asignatura? =
        catalogo.value.find { it.codigo == codigo }

    override suspend fun agregar(asignatura: Asignatura): Boolean {
        if (catalogo.value.any { it.codigo == asignatura.codigo }) return false
        catalogo.update { it + asignatura }
        return true
    }

    override suspend fun sembrarSiVacio(inicial: List<Asignatura>) {
        if (catalogo.value.isEmpty()) catalogo.value = inicial
    }

    override suspend fun actualizar(asignatura: Asignatura): Boolean {
        if (catalogo.value.none { it.codigo == asignatura.codigo }) return false
        // como Room: misma posición en la lista, solo cambian los datos
        catalogo.update { lista -> lista.map { if (it.codigo == asignatura.codigo) asignatura else it } }
        return true
    }

    override suspend fun eliminar(codigo: String) =
        catalogo.update { lista -> lista.filterNot { it.codigo == codigo } }
}

/** Estado académico en memoria. */
class EstadoAcademicoRepositoryFalso(inicial: EstadoAcademico = EstadoAcademico()) : EstadoAcademicoRepository {

    private val estado = MutableStateFlow(inicial)

    override fun observarEstado(): Flow<EstadoAcademico> = estado

    override suspend fun seleccionar(codigo: String) =
        estado.update { it.copy(seleccionadas = it.seleccionadas + codigo) }

    override suspend fun retirar(codigo: String) =
        estado.update { it.copy(seleccionadas = it.seleccionadas - codigo) }

    // igual que Room: una asignatura está aprobada o seleccionada, no las dos
    override suspend fun aprobar(codigo: String) =
        estado.update { it.copy(aprobadas = it.aprobadas + codigo, seleccionadas = it.seleccionadas - codigo) }

    override suspend fun quitarAprobada(codigo: String) =
        estado.update { it.copy(aprobadas = it.aprobadas - codigo) }

    override suspend fun olvidar(codigo: String) =
        estado.update { it.copy(aprobadas = it.aprobadas - codigo, seleccionadas = it.seleccionadas - codigo) }
}

/**
 * Cupos con guion: la suscripción N recibe el flujo N (la última se repite).
 * Así se puede probar qué pasa en cada reintento.
 */
class CuposRepositoryFalso(private vararg val porSuscripcion: Flow<Map<String, Int>>) : CuposRepository {

    var suscripciones = 0
        private set

    /** Lo que devuelve cuposActuales(); las pruebas lo fijan a mano. */
    var actuales: Map<String, Int> = emptyMap()

    override suspend fun cuposActuales(): Map<String, Int> = actuales

    override fun observarCupos(): Flow<Map<String, Int>> = flow {
        val guion = porSuscripcion[minOf(suscripciones, porSuscripcion.lastIndex)]
        suscripciones++
        emitAll(guion)
    }
}
