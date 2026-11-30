package academia

import academia.ui.AppSeleccion
import academia.ui.tema.TemaSeleccion
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

/** Punto de entrada: solo aplica el tema y monta la raíz de la app. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaSeleccion {
                AppSeleccion()
            }
        }
    }
}
