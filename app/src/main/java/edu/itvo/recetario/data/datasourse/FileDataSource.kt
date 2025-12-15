package edu.itvo.recetario.data.datasourse

import android.content.Context
import edu.itvo.recetario.domain.model.Receta
import java.io.File

// AHORA RECIBE 'context' EN EL CONSTRUCTOR
class FileDataSource(context: Context) {
    private val file = File(context.filesDir, "recetario_persistente.txt")

    init {
        if (!file.exists()) file.createNewFile()
    }

    // CREATE / UPDATE
    fun save(receta: Receta) {
        val recetasActuales = getAll().toMutableList()

        // Buscamos si ya existe una receta con ese ID
        val index = recetasActuales.indexOfFirst { it.id == receta.id }

        if (index != -1) {
            // Si existe, la actualizamos (Reemplazamos)
            recetasActuales[index] = receta
        } else {
            // Si no existe, la agregamos al final
            recetasActuales.add(receta)
        }

        guardarListaEnArchivo(recetasActuales)
    }

    // DELETE
    fun delete(id: Int) {
        val recetasActuales = getAll().toMutableList()
        // Borramos la que tenga ese ID
        recetasActuales.removeAll { it.id == id }
        guardarListaEnArchivo(recetasActuales)
    }

    // READ
    fun getAll(): List<Receta> {
        if (!file.exists()) return emptyList()
        val lista = mutableListOf<Receta>()

        file.forEachLine { linea ->
            if (linea.isNotBlank()) {
                val partes = linea.split("|")
                if (partes.size >= 4) { // Aseguramos que tenga los datos
                    try {
                        val id = partes[0].toInt()
                        val nombre = partes[1]
                        val ingredientes = partes[2].split(";")
                        val pasos = partes[3].replace("<br>", "\n")
                        lista.add(Receta(id, nombre, ingredientes, pasos))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
        return lista
    }

    // Helper privado para reescribir el archivo
    private fun guardarListaEnArchivo(lista: List<Receta>) {
        file.writeText("") // Borramos contenido actual
        lista.forEach { receta ->
            val pasosLineal = receta.pasos.replace("\n", "<br>")
            val ingredientesStr = receta.ingredientes.joinToString(";")
            val linea = "${receta.id}|${receta.nombre}|${ingredientesStr}|${pasosLineal}\n"
            file.appendText(linea)
        }
    }
}