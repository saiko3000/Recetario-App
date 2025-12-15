package edu.itvo.recetario.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [RecetaEntity::class], version = 1)
abstract class RecetaDatabase : RoomDatabase() {
    abstract fun recetaDao(): RecetaDao
}