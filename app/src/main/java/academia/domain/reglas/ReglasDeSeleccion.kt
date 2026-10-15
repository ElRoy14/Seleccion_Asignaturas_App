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

/** Las reglas en el orden en que se reportan sus motivos. */
fun reglasDeSeleccion(
    estado: EstadoAcademico,
    catalogo: List<Asignatura>
): List<Regla<Asignatura, MotivoDeBloqueo>> {
    val seleccion = catalogo.filter { it.codigo in estado.seleccionadas }
    // cada regla da un subtipo de motivo distinto; caben en una sola lista gracias a `out M`
    return listOf(
        noAprobada(estado),
        noSeleccionada(estado),
        prerrequisitosAprobados(estado),
        correquisitosCubiertos(estado),
        sinChoqueDeHorario(seleccion)
    )
}

fun motivosDeBloqueo(
    asignatura: Asignatura,
    estado: EstadoAcademico,
    catalogo: List<Asignatura>
): List<MotivoDeBloqueo> = reglasDeSeleccion(estado, catalogo).evaluarTodas(asignatura)

fun disponibles(catalogo: List<Asignatura>, estado: EstadoAcademico): List<Asignatura> =
    catalogo.filter { motivosDeBloqueo(it, estado, catalogo).isEmpty() }

fun bloqueadas(
    catalogo: List<Asignatura>,
    estado: EstadoAcademico
): List<Pair<Asignatura, List<MotivoDeBloqueo>>> =
    catalogo
        .map { it to motivosDeBloqueo(it, estado, catalogo) }
        .filter { (_, motivos) -> motivos.isNotEmpty() }
