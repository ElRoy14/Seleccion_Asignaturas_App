package libreria

/** Los elementos en su orden natural. Solo existe para catálogos de elementos comparables. */
// type bound `T : Comparable<T>`: sin él, sorted() no sabría cómo comparar dos T
fun <T> Catalogo<T>.ordenado(): List<T> where T : Comparable<T> = aLista().sorted()

/** Solo los elementos que son del tipo R, ya convertidos a R. */
// reified: el tipo R sigue existiendo en tiempo de ejecución, así `is R` funciona
inline fun <reified R> Catalogo<*>.deTipo(): List<R> = aLista().filterIsInstance<R>()
