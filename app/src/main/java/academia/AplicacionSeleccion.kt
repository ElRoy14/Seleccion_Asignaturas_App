package academia

import academia.data.semilla.CatalogoInicial
import academia.di.ContenedorDeDependencias
import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Vive mientras viva el proceso: aquí se crea el contenedor y se siembra la base de datos. */
class AplicacionSeleccion : Application() {

    lateinit var contenedor: ContenedorDeDependencias
        private set

    // alcance propio de la app (nunca GlobalScope); SupervisorJob para que un fallo no lo cancele entero
    private val alcance = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        contenedor = ContenedorDeDependencias(this)

        // Room ejecuta las suspend en su propio hilo; la lista se llena sola cuando termina
        alcance.launch { contenedor.asignaturas.sembrarSiVacio(CatalogoInicial.asignaturas) }
    }
}
