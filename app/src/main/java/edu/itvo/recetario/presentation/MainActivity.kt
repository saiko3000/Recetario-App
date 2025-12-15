package edu.itvo.recetario.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.room.Room
import edu.itvo.recetario.data.local.RecetaDatabase
import edu.itvo.recetario.data.repository.RecetaRepositoryImpl
import edu.itvo.recetario.domain.usecase.*
import edu.itvo.recetario.presentation.ui.RecetarioScreen
import edu.itvo.recetario.presentation.ui.theme.RecetarioTheme // <--- Importante para los colores
import edu.itvo.recetario.presentation.viewmodel.RecetarioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inicializar la Base de Datos (Room)
        val db = Room.databaseBuilder(
            applicationContext,
            RecetaDatabase::class.java,
            "recetario-db"
        ).build()

        // 2. Inicializar el Repositorio
        val repository = RecetaRepositoryImpl(db.recetaDao())

        // 3. Inicializar los Casos de Uso (Use Cases)
        val guardarUC = GuardarRecetaUseCase(repository)
        val obtenerUC = ObtenerRecetasUseCase(repository)
        val borrarUC = BorrarRecetaUseCase(repository)

        // 4. Inicializar el ViewModel (Inyección manual de dependencias)
        val viewModel = RecetarioViewModel(guardarUC, obtenerUC, borrarUC)

        // 5. Configurar la Pantalla
        setContent {
            // Aplicamos nuestro tema personalizado (Naranja, Crema, Verde)
            RecetarioTheme {
                RecetarioScreen(viewModel)
            }
        }
    }
}