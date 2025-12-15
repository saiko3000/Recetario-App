package edu.itvo.recetario.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.itvo.recetario.domain.model.Receta
import edu.itvo.recetario.domain.usecase.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine // <--- IMPORTANTE
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RecetarioViewModel(
    private val guardarUseCase: GuardarRecetaUseCase,
    private val obtenerUseCase: ObtenerRecetasUseCase,
    private val borrarUseCase: BorrarRecetaUseCase
) : ViewModel() {

    // 1. Estado del texto del buscador
    private val _textoBusqueda = MutableStateFlow("")
    val textoBusqueda = _textoBusqueda.asStateFlow()

    // 2. Lista Combinada (Base de Datos + Filtro de Búsqueda)
    val listaRecetas = combine(obtenerUseCase(), _textoBusqueda) { recetas, query ->
        if (query.isBlank()) {
            recetas // Si no hay búsqueda, devolvemos todo
        } else {
            // Filtramos por Nombre O por Ingredientes
            recetas.filter { receta ->
                receta.nombre.contains(query, ignoreCase = true) ||
                        receta.ingredientes.any { it.contains(query, ignoreCase = true) }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // 3. Función para actualizar el texto de búsqueda
    fun onSearchChange(text: String) {
        _textoBusqueda.value = text
    }

    // --- Funciones existentes ---
    fun guardarReceta(nombre: String, ingr: String, pasos: String, id: Int? = null) {
        if (nombre.isBlank()) return
        viewModelScope.launch {
            val nuevaReceta = Receta(
                id = id ?: -1,
                nombre = nombre,
                ingredientes = ingr.split(",").map { it.trim() },
                pasos = pasos
            )
            guardarUseCase(nuevaReceta)
        }
    }

    fun borrarReceta(id: Int) {
        viewModelScope.launch {
            borrarUseCase(id)
        }
    }
}