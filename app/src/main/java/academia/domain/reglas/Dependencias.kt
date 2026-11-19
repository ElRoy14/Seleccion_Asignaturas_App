package academia.domain.reglas

import academia.domain.modelo.Asignatura

/** Prerrequisitos y correquisitos juntos: todo lo que una asignatura necesita. */
val Asignatura.requisitos: List<String> get() = prerrequisitos + correquisitos

/** Códigos de las asignaturas que tienen a [codigo] como prerrequisito o correquisito. */
fun dependientesDe(codigo: String, catalogo: List<Asignatura>): List<String> =
    catalogo.filter { codigo in it.requisitos }.map { it.codigo }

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
