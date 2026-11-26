package academia.domain.reglas

import academia.domain.modelo.Asignatura
import academia.domain.modelo.EstadoAcademico
import libreria.evaluarTodas

/** Prerrequisitos y correquisitos juntos: todo lo que una asignatura necesita. */
val Asignatura.requisitos: List<String> get() = prerrequisitos + correquisitos

/** Códigos de las asignaturas que tienen a [codigo] como prerrequisito o correquisito. */
fun dependientesDe(codigo: String, catalogo: List<Asignatura>): List<String> =
    catalogo.filter { codigo in it.requisitos }.map { it.codigo }

/**
 * Asignaturas seleccionadas que ya no cumplen sus requisitos, en el orden en que habría que
 * retirarlas. Es en cadena: si retirar FIS101 deja a FIS101L sin su correquisito, también sale.
 */
fun seleccionesSinRequisitos(estado: EstadoAcademico, catalogo: List<Asignatura>): List<String> {
    val retiradas = mutableListOf<String>()
    var actual = estado
    while (true) {
        val requisitos = listOf(prerrequisitosAprobados(actual), correquisitosCubiertos(actual))
        val sinRequisitos = catalogo
            .filter { it.codigo in actual.seleccionadas }
            .filter { requisitos.evaluarTodas(it).isNotEmpty() }
            .map { it.codigo }
        if (sinRequisitos.isEmpty()) return retiradas
        retiradas += sinRequisitos
        actual = actual.copy(seleccionadas = actual.seleccionadas - sinRequisitos.toSet())
    }
}

/**
 * true si darle a [codigo] estos [requisitos] crearía un ciclo: que alguno de ellos ya
 * necesite (directa o indirectamente) a [codigo]. Con un ciclo ninguna de las asignaturas
 * involucradas se podría inscribir nunca.
 */
fun formaCiclo(codigo: String, requisitos: List<String>, catalogo: List<Asignatura>): Boolean {
    val porCodigo = catalogo.associateBy { it.codigo }
    val visitados = mutableSetOf<String>()
    val pendientes = ArrayDeque(requisitos)
    while (pendientes.isNotEmpty()) {
        val actual = pendientes.removeFirst()
        if (actual == codigo) return true
        if (visitados.add(actual)) {
            pendientes.addAll(porCodigo[actual]?.requisitos.orEmpty())
        }
    }
    return false
}
