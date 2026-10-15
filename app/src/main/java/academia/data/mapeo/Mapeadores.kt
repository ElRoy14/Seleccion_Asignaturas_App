package academia.data.mapeo

import academia.data.local.AsignaturaEntity
import academia.data.local.EstadoAsignaturaEntity
import academia.domain.modelo.Asignatura
import academia.domain.modelo.EstadoAcademico
import academia.domain.modelo.Laboratorio
import academia.domain.modelo.Teorica

// las entidades de Room no salen de data; hacia domain solo viajan modelos de dominio

fun AsignaturaEntity.aDominio(): Asignatura = when (tipo) {
    AsignaturaEntity.TEORICA -> Teorica(codigo, nombre, creditos, prerrequisitos, correquisitos, horario)
    AsignaturaEntity.LABORATORIO -> Laboratorio(codigo, nombre, creditos, prerrequisitos, correquisitos, horario)
    else -> error("Tipo de asignatura desconocido en la base de datos: $tipo")
}

fun Asignatura.aEntidad(): AsignaturaEntity =
    AsignaturaEntity(
        codigo, nombre, creditos, prerrequisitos, correquisitos, horario,
        // when exhaustivo: si se agrega otro subtipo a Asignatura, esto deja de compilar
        tipo = when (this) {
            is Teorica -> AsignaturaEntity.TEORICA
            is Laboratorio -> AsignaturaEntity.LABORATORIO
        }
    )

fun List<EstadoAsignaturaEntity>.aEstadoAcademico(): EstadoAcademico {
    fun codigosDe(tipo: String) = filter { it.tipo == tipo }.map { it.codigo }.toSet()
    return EstadoAcademico(
        aprobadas = codigosDe(EstadoAsignaturaEntity.APROBADA),
        seleccionadas = codigosDe(EstadoAsignaturaEntity.SELECCIONADA)
    )
}
