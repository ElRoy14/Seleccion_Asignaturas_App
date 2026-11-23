package academia.ui.comun

import academia.domain.modelo.Asignatura
import academia.domain.modelo.Bloque
import academia.domain.modelo.Dia
import academia.domain.modelo.MotivoDeBloqueo

/** Traduce un motivo de bloqueo a texto para la pantalla. */
fun texto(motivo: MotivoDeBloqueo): String = when (motivo) {
    MotivoDeBloqueo.YaAprobada -> "Ya aprobada"
    MotivoDeBloqueo.YaSeleccionada -> "Ya seleccionada"
    is MotivoDeBloqueo.PrerrequisitosPendientes -> "Falta aprobar: ${ motivo.codigos.joinToString() }"
    is MotivoDeBloqueo.CorrequisitosPendientes -> "Debe aprobar o seleccionar: ${ motivo.codigos.joinToString() }"
    is MotivoDeBloqueo.ChoqueDeHorario -> "Choca con ${ motivo.conflicto.codigo } (${ motivo.conflicto.nombre })"
    MotivoDeBloqueo.SinCupos -> "Sin cupos"
    is MotivoDeBloqueo.ExcedeCreditos ->
        "Pasaría el límite de ${ motivo.maximo } créditos (tienes ${ motivo.inscritos } inscritos)"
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

/** Texto plano que se envía al compartir una asignatura. */
fun textoParaCompartir(asignatura: Asignatura): String = buildString {
    appendLine("${asignatura.codigo} · ${asignatura.nombre}")
    appendLine("${asignatura.creditos} créditos")
    appendLine("Horario: ${asignatura.horario.joinToString { texto(it) }.ifEmpty { "sin definir" }}")
    appendLine("Prerrequisitos: ${asignatura.prerrequisitos.joinToString().ifEmpty { "ninguno" }}")
    append("Correquisitos: ${asignatura.correquisitos.joinToString().ifEmpty { "ninguno" }}")
}
