package academia.ui.comun

import academia.domain.modelo.Asignatura
import academia.domain.modelo.Bloque
import academia.domain.modelo.Dia
import academia.domain.modelo.Laboratorio
import academia.domain.modelo.MotivoDeBloqueo
import academia.domain.modelo.Teorica
import java.text.Normalizer

/** Traduce un motivo de bloqueo a texto para la pantalla. */
fun texto(motivo: MotivoDeBloqueo): String = when (motivo) {
    MotivoDeBloqueo.YaAprobada -> "Ya aprobada"
    MotivoDeBloqueo.YaSeleccionada -> "Ya inscrita"
    is MotivoDeBloqueo.PrerrequisitosPendientes -> "Falta aprobar: ${motivo.codigos.joinToString()}"
    is MotivoDeBloqueo.CorrequisitosPendientes -> "Debe aprobar o inscribir: ${motivo.codigos.joinToString()}"
    is MotivoDeBloqueo.ChoqueDeHorario -> "Choca con ${motivo.conflicto.codigo} (${motivo.conflicto.nombre})"
    MotivoDeBloqueo.SinCupos -> "Sin cupos"
    is MotivoDeBloqueo.ExcedeCreditos ->
        "Pasaría el límite de ${motivo.maximo} créditos (tienes ${motivo.inscritos} inscritos)"
}

/** Con tildes: el nombre del enum no las lleva. */
fun texto(dia: Dia): String = when (dia) {
    Dia.LUNES -> "Lunes"
    Dia.MARTES -> "Martes"
    Dia.MIERCOLES -> "Miércoles"
    Dia.JUEVES -> "Jueves"
    Dia.VIERNES -> "Viernes"
    Dia.SABADO -> "Sábado"
}

/** Ej.: "Lunes 08:00–10:00". */
fun texto(bloque: Bloque): String = "${texto(bloque.dia)} ${bloque.inicio}–${bloque.fin}"

/** "1 crédito", "4 créditos". */
fun textoCreditos(creditos: Int): String = if (creditos == 1) "1 crédito" else "$creditos créditos"

fun textoTipo(asignatura: Asignatura): String = when (asignatura) {
    is Teorica -> "Teórica"
    is Laboratorio -> "Laboratorio"
}

/** Texto plano que se envía al compartir una asignatura. */
fun textoParaCompartir(asignatura: Asignatura): String = buildString {
    appendLine("${asignatura.codigo} · ${asignatura.nombre}")
    appendLine("${textoTipo(asignatura)} · ${textoCreditos(asignatura.creditos)}")
    appendLine("Horario: ${asignatura.horario.joinToString { texto(it) }.ifEmpty { "sin definir" }}")
    appendLine("Prerrequisitos: ${asignatura.prerrequisitos.joinToString().ifEmpty { "ninguno" }}")
    append("Correquisitos: ${asignatura.correquisitos.joinToString().ifEmpty { "ninguno" }}")
}

/**
 * true si el código o el nombre contienen la búsqueda, sin importar mayúsculas ni tildes:
 * "calculo" encuentra "Cálculo I". Una búsqueda vacía coincide con todo.
 */
fun coincide(asignatura: Asignatura, busqueda: String): Boolean {
    val buscado = sinTildes(busqueda.trim())
    if (buscado.isEmpty()) return true
    return sinTildes(asignatura.codigo).contains(buscado) || sinTildes(asignatura.nombre).contains(buscado)
}

private fun sinTildes(texto: String): String =
    Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")
