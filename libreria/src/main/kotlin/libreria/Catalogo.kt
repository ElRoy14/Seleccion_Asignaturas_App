package libreria

/**
 * Colección de solo lectura. Produce elementos y nunca los recibe, por eso es covariante:
 * un Catalogo<Entero> sirve donde se pide un Catalogo<Numero>.
 *
 * No implementa Iterable a propósito: así las operaciones pasan por esta API y no por las
 * de la biblioteca estándar.
 */
// `out T` porque ningún método público recibe un T; el compilador lo comprueba
class Catalogo<out T>(elementos: Iterable<T>) {

    private val elementos: List<T> = elementos.toList()

    val tamano: Int get() = elementos.size

    fun estaVacio(): Boolean = elementos.isEmpty()

    fun aLista(): List<T> = elementos

    fun <R> transformar(transformacion: (T) -> R): Catalogo<R> =
        Catalogo(elementos.map(transformacion))

    fun filtrar(condicion: (T) -> Boolean): Catalogo<T> =
        Catalogo(elementos.filter(condicion))

    fun buscar(condicion: (T) -> Boolean): T? = elementos.firstOrNull(condicion)

    fun <A> acumular(inicial: A, operacion: (A, T) -> A): A =
        elementos.fold(inicial, operacion)

    override fun toString(): String = "Catalogo$elementos"
}

/**
 * Combina todos los elementos de dos en dos. Devuelve null si el catálogo está vacío.
 *
 * Es una extensión y no un método porque `(T, T) -> T` devuelve un T: dentro de
 * Catalogo<out T> esa firma rompería la covarianza.
 */
fun <T> Catalogo<T>.reducir(operacion: (T, T) -> T): T? =
    // let: solo se ejecuta si hay elementos; con la lista vacía, reduce lanzaría una excepción
    aLista().ifEmpty { null }?.let { lista -> lista.reduce(operacion) }

fun <T> catalogoDe(vararg elementos: T): Catalogo<T> = Catalogo(elementos.asList())

fun <T> construirCatalogo(bloque: ConstructorDeCatalogo<T>.() -> Unit): Catalogo<T> =
    // apply: configura el constructor con el bloque y lo devuelve listo para construir()
    ConstructorDeCatalogo<T>().apply(bloque).construir()

/** Acumula elementos mutables y entrega un Catalogo inmutable. */
class ConstructorDeCatalogo<T> {
    private val elementos = mutableListOf<T>()

    fun agregar(elemento: T) {
        elementos += elemento
    }

    fun construir(): Catalogo<T> = Catalogo(elementos)
}
