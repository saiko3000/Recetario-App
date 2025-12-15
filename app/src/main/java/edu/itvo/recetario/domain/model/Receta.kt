package edu.itvo.recetario.domain.model
data class Receta(
    val id: Int,
    val nombre: String,
    val ingredientes: List<String>,
    val pasos: String
){
    // Método auxiliar para mostrar la receta bonita en consola
    override fun toString(): String {
        return """
            ====================================
            RECETA #$id: $nombre
            ------------------------------------
            INGREDIENTES:
            ${ingredientes.joinToString("\n- ", prefix = "- ")}
            
            PASOS:
            $pasos
            ====================================
        """.trimIndent()
    }
}