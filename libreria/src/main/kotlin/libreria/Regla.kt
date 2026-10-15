package libreria

/** Lo que dice una regla de un valor: que cumple, o el motivo por el que no cumple. */
sealed interface Veredicto<out M> {
    data object Cumple : Veredicto<Nothing>
    data class NoCumple<out M>(val motivo: M) : Veredicto<M>
}

/**
 * Comprueba un valor. Consume T y nunca lo devuelve, por eso es contravariante:
 * una Regla<Any, M> sirve donde se pide una Regla<String, M>.
 */
// `in T` porque T solo entra; el veredicto lleva el motivo (M), no el valor
fun interface Regla<in T, out M> {
    fun evaluar(valor: T): Veredicto<M>
}

/** Evalúa todas las reglas y acumula los motivos de las que no se cumplen, en orden. */
fun <T, M> List<Regla<T, M>>.evaluarTodas(valor: T): List<M> =
    // fold, porque el resultado (lista de motivos) es de otro tipo que los elementos (reglas)
    fold(emptyList()) { motivos, regla ->
        when (val veredicto = regla.evaluar(valor)) {
            Veredicto.Cumple -> motivos
            is Veredicto.NoCumple -> motivos + veredicto.motivo
        }
    }
