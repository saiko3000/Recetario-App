package edu.itvo.recetario.domain.repository

import edu.itvo.recetario.domain.model.Receta
import kotlinx.coroutines.flow.Flow
interface RecetaRepository {
    suspend fun guardarReceta(receta: Receta)
    fun obtenerRecetas(): Flow<List<Receta>>
    suspend fun borrarReceta(id: Int)
}