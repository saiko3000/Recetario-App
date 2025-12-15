package edu.itvo.recetario.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var INSTANCE: RecetaDatabase? = null

    fun getDatabase(context: Context): RecetaDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                RecetaDatabase::class.java,
                "receta_database"
            ).build()
            INSTANCE = instance
            instance
        }
    }
}
