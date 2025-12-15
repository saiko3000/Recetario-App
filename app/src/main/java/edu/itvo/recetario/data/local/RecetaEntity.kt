package edu.itvo.recetario.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recetas")
data class RecetaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val ingredientes: String, // Guardaremos la lista como un String separado por comas
    val pasos: String
)