package academia.domain.modelo

/** O el dato pedido, o los motivos por los que no se pudo obtener. */
sealed class Resultado<out T> {
    data class Exito<out T>(val valor: T) : Resultado<T>()
    data class Fallo(val motivos: List<MotivoDeBloqueo>) : Resultado<Nothing>()
}
