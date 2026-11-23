package academia.domain.reglas

import academia.domain.modelo.Asignatura
import academia.domain.modelo.EstadoAcademico
import academia.domain.modelo.MotivoDeBloqueo
import libreria.Regla
import libreria.Veredicto
import libreria.evaluarTodas

/**
 * Reglas académicas como Regla<Asignatura, motivo> del módulo :libreria.
 * Cada regla recibe por parámetro el contexto que necesita, y siguen siendo puras.
 * Si ninguna falla, la asignatura está disponible.
 */

private fun <M> fallaSi(condicion: Boolean, motivo: () -> M): Veredicto<M> =
    if (condicion) Veredicto.NoCumple(motivo()) else Veredicto.Cumple

fun noAprobada(estado: EstadoAcademico) =
    Regla<Asignatura, MotivoDeBloqueo.YaAprobada> { asignatura ->
        fallaSi(asignatura.codigo in estado.aprobadas) { MotivoDeBloqueo.YaAprobada }
    }

fun noSeleccionada(estado: EstadoAcademico) =
    Regla<Asignatura, MotivoDeBloqueo.YaSeleccionada> { asignatura ->
        fallaSi(asignatura.codigo in estado.seleccionadas) { MotivoDeBloqueo.YaSeleccionada }
    }

/** Los prerrequisitos deben estar aprobados. */
fun prerrequisitosAprobados(estado: EstadoAcademico) =
    Regla<Asignatura, MotivoDeBloqueo.PrerrequisitosPendientes> { asignatura ->
        val pendientes = asignatura.prerrequisitos.filter { it !in estado.aprobadas }
        fallaSi(pendientes.isNotEmpty()) { MotivoDeBloqueo.PrerrequisitosPendientes(pendientes) }
    }

/** Los correquisitos deben estar aprobados o seleccionados en el mismo período. */
fun correquisitosCubiertos(estado: EstadoAcademico) =
    Regla<Asignatura, MotivoDeBloqueo.CorrequisitosPendientes> { asignatura ->
        val pendientes = asignatura.correquisitos.filter {
            it !in estado.aprobadas && it !in estado.seleccionadas
        }
        fallaSi(pendientes.isNotEmpty()) { MotivoDeBloqueo.CorrequisitosPendientes(pendientes) }
    }

/** No puede chocar con el horario de lo ya seleccionado. */
fun sinChoqueDeHorario(seleccion: List<Asignatura>) =
    Regla<Asignatura, MotivoDeBloqueo.ChoqueDeHorario> { asignatura ->
        val choque = seleccion.firstOrNull { it.codigo != asignatura.codigo && it.chocaCon(asignatura) }
        if (choque != null) Veredicto.NoCumple(MotivoDeBloqueo.ChoqueDeHorario(choque)) else Veredicto.Cumple
    }

/**
 * Debe quedar al menos un cupo libre. Si no hay dato de cupos para la asignatura, no bloquea.
 * Lo ya aprobado o seleccionado no se evalúa: ese cupo ya es del estudiante.
 */
fun conCupos(cupos: Map<String, Int>, estado: EstadoAcademico) =
    Regla<Asignatura, MotivoDeBloqueo.SinCupos> { asignatura ->
        val yaEsSuya = asignatura.codigo in estado.aprobadas || asignatura.codigo in estado.seleccionadas
        fallaSi(!yaEsSuya && cupos[asignatura.codigo] == 0) { MotivoDeBloqueo.SinCupos }
    }

/** Máximo de créditos que se pueden inscribir en un período. */
const val CREDITOS_MAXIMOS_POR_PERIODO = 20

/** Créditos de lo que el estudiante tiene inscrito en el período. */
fun creditosInscritos(estado: EstadoAcademico, catalogo: List<Asignatura>): Int =
    catalogo.filter { it.codigo in estado.seleccionadas }.sumOf { it.creditos }

/**
 * Sumarla a lo ya inscrito no puede pasar de [maximo] créditos.
 * Lo ya aprobado o seleccionado no se evalúa: ya está contado o no cuenta.
 */
fun dentroDelLimiteDeCreditos(
    estado: EstadoAcademico,
    catalogo: List<Asignatura>,
    maximo: Int = CREDITOS_MAXIMOS_POR_PERIODO
) = Regla<Asignatura, MotivoDeBloqueo.ExcedeCreditos> { asignatura ->
    val yaEsSuya = asignatura.codigo in estado.aprobadas || asignatura.codigo in estado.seleccionadas
    val inscritos = creditosInscritos(estado, catalogo)
    fallaSi(!yaEsSuya && inscritos + asignatura.creditos > maximo) {
        MotivoDeBloqueo.ExcedeCreditos(inscritos, maximo)
    }
}

/**
 * Las reglas en el orden en que se reportan sus motivos.
 * [cupos] son los libres por código; vacío si no se conocen.
 */
fun reglasDeSeleccion(
    estado: EstadoAcademico,
    catalogo: List<Asignatura>,
    cupos: Map<String, Int> = emptyMap()
): List<Regla<Asignatura, MotivoDeBloqueo>> {
    val seleccion = catalogo.filter { it.codigo in estado.seleccionadas }
    // cada regla da un subtipo de motivo distinto; caben en una sola lista gracias a `out M`
    return listOf(
        noAprobada(estado),
        noSeleccionada(estado),
        prerrequisitosAprobados(estado),
        correquisitosCubiertos(estado),
        sinChoqueDeHorario(seleccion),
        conCupos(cupos, estado),
        dentroDelLimiteDeCreditos(estado, catalogo)
    )
}

fun motivosDeBloqueo(
    asignatura: Asignatura,
    estado: EstadoAcademico,
    catalogo: List<Asignatura>,
    cupos: Map<String, Int> = emptyMap()
): List<MotivoDeBloqueo> = reglasDeSeleccion(estado, catalogo, cupos).evaluarTodas(asignatura)

fun disponibles(
    catalogo: List<Asignatura>,
    estado: EstadoAcademico,
    cupos: Map<String, Int> = emptyMap()
): List<Asignatura> =
    catalogo.filter { motivosDeBloqueo(it, estado, catalogo, cupos).isEmpty() }

fun bloqueadas(
    catalogo: List<Asignatura>,
    estado: EstadoAcademico,
    cupos: Map<String, Int> = emptyMap()
): List<Pair<Asignatura, List<MotivoDeBloqueo>>> =
    catalogo
        .map { it to motivosDeBloqueo(it, estado, catalogo, cupos) }
        .filter { (_, motivos) -> motivos.isNotEmpty() }
