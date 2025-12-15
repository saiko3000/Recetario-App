package edu.itvo.recetario.data.repository

import edu.itvo.recetario.data.local.RecetaDao
import edu.itvo.recetario.data.local.RecetaEntity
import edu.itvo.recetario.domain.model.Receta
import edu.itvo.recetario.domain.repository.RecetaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecetaRepositoryImpl(private val dao: RecetaDao) : RecetaRepository {

    override suspend fun guardarReceta(receta: Receta) {
        // Convertimos de Modelo Dominio a Entidad de Base de Datos
        val entity = RecetaEntity(
            id = if (receta.id == -1) 0 else receta.id, // 0 para que Room genere ID nuevo
            nombre = receta.nombre,
            ingredientes = receta.ingredientes.joinToString(","),
            pasos = receta.pasos
        )
        dao.insertar(entity)
    }

    override fun obtenerRecetas(): Flow<List<Receta>> {
        // Convertimos lo que viene de la BD (Entity) hacia el Dominio (Receta)
        return dao.obtenerTodas().map { entities ->
            entities.map { entity ->
                Receta(
                    id = entity.id,
                    nombre = entity.nombre,
                    ingredientes = entity.ingredientes.split(","),
                    pasos = entity.pasos
                )
            }
        }
    }

    override suspend fun borrarReceta(id: Int) {
        dao.borrarPorId(id)
    }
}