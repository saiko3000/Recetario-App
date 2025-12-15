package edu.itvo.recetario.domain.usecase

import edu.itvo.recetario.domain.model.Receta
import edu.itvo.recetario.domain.repository.RecetaRepository
import kotlinx.coroutines.flow.Flow

class GuardarRecetaUseCase(private val repository: RecetaRepository) {
    suspend operator fun invoke(receta: Receta) = repository.guardarReceta(receta)
}

class ObtenerRecetasUseCase(private val repository: RecetaRepository) {
    operator fun invoke(): Flow<List<Receta>> = repository.obtenerRecetas()
}

class BorrarRecetaUseCase(private val repository: RecetaRepository) {
    suspend operator fun invoke(id: Int) = repository.borrarReceta(id)
}