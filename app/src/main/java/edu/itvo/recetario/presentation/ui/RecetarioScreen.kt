package edu.itvo.recetario.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import edu.itvo.recetario.domain.model.Receta
import edu.itvo.recetario.presentation.viewmodel.RecetarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecetarioScreen(viewModel: RecetarioViewModel) {
    // Observamos la lista (ya filtrada por el ViewModel)
    val recetas by viewModel.listaRecetas.collectAsState(initial = emptyList())
    // Observamos el texto de búsqueda
    val textoBusqueda by viewModel.textoBusqueda.collectAsState()

    var idEdit by remember { mutableStateOf<Int?>(null) }
    var nombre by remember { mutableStateOf("") }
    var ingr by remember { mutableStateOf("") }
    var pasos by remember { mutableStateOf("") }
    var recetaSeleccionada by remember { mutableStateOf<Receta?>(null) }
    var mostrarFormulario by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("🍳 Recetario Personal", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarFormulario = !mostrarFormulario },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva Receta")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp).fillMaxSize()) {

            // --- BUSCADOR ---
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { viewModel.onSearchChange(it) },
                label = { Text("Buscar receta...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (textoBusqueda.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Borrar búsqueda")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // --- FORMULARIO DE AGREGAR (CONDICIONAL) ---
            if (mostrarFormulario) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(if (idEdit == null) "Nueva Receta" else "Editar Receta",
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                        OutlinedTextField(
                            value = nombre, onValueChange = { nombre = it },
                            label = { Text("Nombre del platillo") }, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = ingr, onValueChange = { ingr = it },
                            label = { Text("Ingredientes (separar por comas)") }, modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = pasos, onValueChange = { pasos = it },
                            label = { Text("Pasos") }, modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                viewModel.guardarReceta(nombre, ingr, pasos, idEdit)
                                idEdit = null; nombre = ""; ingr = ""; pasos = ""
                                mostrarFormulario = false
                            },
                            modifier = Modifier.align(Alignment.End).padding(top=8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) { Text(if (idEdit == null) "Guardar" else "Actualizar") }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(8.dp))
            }

            // --- LISTA (FILTRADA AUTOMÁTICAMENTE) ---
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (recetas.isEmpty()) {
                    item {
                        Text(
                            text = if (textoBusqueda.isEmpty()) "No hay recetas aún." else "No se encontraron resultados.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    items(recetas) { receta ->
                        RecetaItem(
                            receta = receta,
                            onClick = { recetaSeleccionada = receta },
                            onEdit = {
                                idEdit = receta.id; nombre = receta.nombre
                                ingr = receta.ingredientes.joinToString(", ")
                                pasos = receta.pasos
                                mostrarFormulario = true
                            },
                            onDelete = { viewModel.borrarReceta(receta.id) }
                        )
                    }
                }
            }
        }
    }

    if (recetaSeleccionada != null) {
        DetalleRecetaDialog(receta = recetaSeleccionada!!, onDismiss = { recetaSeleccionada = null })
    }
}

@Composable
fun DetalleRecetaDialog(receta: Receta, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface, // Blanco Hueso
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cerrar", color = MaterialTheme.colorScheme.primary) } },
        title = { Text(receta.nombre, color = MaterialTheme.colorScheme.primary) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("🥗 Ingredientes:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                receta.ingredientes.forEach { Text("• $it") }
                Spacer(modifier = Modifier.height(10.dp))
                Text("🔥 Preparación:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                Text(receta.pasos)
            }
        }
    )
}
