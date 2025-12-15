package edu.itvo.recetario.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaDao {
    @Query("SELECT * FROM recetas")
    fun obtenerTodas(): Flow<List<RecetaEntity>> // Usamos Flow para actualizaciones en tiempo real

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(receta: RecetaEntity)

    @Query("DELETE FROM recetas WHERE id = :id")
    suspend fun borrarPorId(id: Int)
}