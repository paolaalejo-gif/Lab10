package com.alejo.dispensalud.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.alejo.dispensalud.data.Medicamento

private val Verde = Color(0xFF006B5F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicamentosScreen(vm: MedicamentosViewModel) {
    val item = vm.editor
    BackHandler(enabled = item != null) { vm.volver() }
    Scaffold(
        containerColor = Color(0xFFF3F7F5),
        topBar = { TopAppBar(title = {
            Column {
                Text("DispenSalud", fontWeight = FontWeight.Bold)
                Text("Inventario de medicamentos", style = MaterialTheme.typography.labelMedium)
            }
        }, navigationIcon = {
            if (item != null) IconButton(onClick = vm::volver, enabled = !vm.guardando) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver al inventario")
            }
        }, actions = {
            if (item == null) IconButton(onClick = vm::cargar, enabled = !vm.cargando && !vm.guardando) {
                Icon(Icons.Default.Refresh, "Actualizar inventario")
            }
        }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Verde, titleContentColor = Color.White, actionIconContentColor = Color.White, navigationIconContentColor = Color.White)) },
        floatingActionButton = {
            if (item == null) ExtendedFloatingActionButton(onClick = vm::nuevo, icon = { Icon(Icons.Default.Add, null) }, text = { Text("Nuevo medicamento") }, containerColor = Verde, contentColor = Color.White)
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (vm.cargando || vm.guardando) LinearProgressIndicator(Modifier.fillMaxWidth())
            vm.error?.let { aviso ->
                Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(aviso, color = MaterialTheme.colorScheme.onErrorContainer)
                        if (item == null) TextButton(onClick = vm::cargar) { Text("Reintentar") }
                    }
                }
            }
            vm.mensaje?.let { Text(it, color = Verde, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp).testTag("resultado")) }
            if (item != null) EditorMedicamento(item, vm)
            else ListadoMedicamentos(vm)
        }
    }
    vm.pendienteEliminar?.let { pendiente ->
        AlertDialog(onDismissRequest = vm::cancelarEliminar,
            title = { Text("Eliminar medicamento") },
            text = { Column {
                Text("¿Eliminar ${pendiente.nombre} (#${pendiente.id}) del inventario? Esta acción no se puede deshacer.")
                vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp)) }
            } },
            confirmButton = { TextButton(onClick = vm::eliminar, enabled = !vm.guardando) { Text(if (vm.guardando) "Eliminando…" else "Eliminar") } },
            dismissButton = { TextButton(onClick = vm::cancelarEliminar, enabled = !vm.guardando) { Text("Cancelar") } })
    }
}

@Composable
private fun ListadoMedicamentos(vm: MedicamentosViewModel) {
    LazyColumn(Modifier.fillMaxSize().testTag("inventario"), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Tu inventario al día", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("${vm.lista.size} registros · ${vm.lista.sumOf { it.cantidad.toLong() }} unidades", color = Verde, modifier = Modifier.padding(top = 4.dp))
            Text("Datos del servidor local · API REST", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 6.dp, bottom = 8.dp))
        }
        if (vm.lista.isEmpty() && !vm.cargando) item {
            Text("Aún no hay medicamentos. Añade el primero con el botón inferior.", modifier = Modifier.padding(vertical = 24.dp))
        }
        items(vm.lista, key = { it.id }) { medicamento ->
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Medication, null, tint = Verde, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(medicamento.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("#${medicamento.id} · ${medicamento.presentacion}", style = MaterialTheme.typography.bodySmall)
                        }
                        Text("${medicamento.cantidad} uds.", color = Verde, fontWeight = FontWeight.Bold)
                    }
                    Text(medicamento.ubicacion, modifier = Modifier.padding(top = 12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { vm.editar(medicamento) }, enabled = !vm.cargando && !vm.guardando, modifier = Modifier.testTag("editar-${medicamento.id}")) {
                            Icon(Icons.Default.Edit, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Editar")
                        }
                        TextButton(onClick = { vm.pedirEliminar(medicamento) }, enabled = !vm.guardando, modifier = Modifier.testTag("eliminar-${medicamento.id}")) {
                            Icon(Icons.Default.DeleteOutline, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Eliminar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorMedicamento(item: Medicamento, vm: MedicamentosViewModel) {
    var nombre by rememberSaveable(item.id) { mutableStateOf(item.nombre) }
    var presentacion by rememberSaveable(item.id) { mutableStateOf(item.presentacion) }
    var cantidad by rememberSaveable(item.id) { mutableStateOf(if (item.id == 0) "" else item.cantidad.toString()) }
    var ubicacion by rememberSaveable(item.id) { mutableStateOf(item.ubicacion) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(if (item.id == 0) "Nuevo medicamento" else "Editar medicamento", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(if (item.id == 0) "El servidor asignará el identificador al crear." else "Registro #${item.id} · datos consultados con GET", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, singleLine = true, enabled = !vm.guardando, modifier = Modifier.fillMaxWidth().testTag("nombre"))
        OutlinedTextField(presentacion, { presentacion = it }, label = { Text("Presentación") }, singleLine = true, enabled = !vm.guardando, modifier = Modifier.fillMaxWidth().testTag("presentacion"))
        OutlinedTextField(cantidad, { cantidad = it }, label = { Text("Cantidad disponible") }, supportingText = { Text("Unidades enteras; se admite 0.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, enabled = !vm.guardando, modifier = Modifier.fillMaxWidth().testTag("cantidad"))
        OutlinedTextField(ubicacion, { ubicacion = it }, label = { Text("Ubicación") }, singleLine = true, enabled = !vm.guardando, modifier = Modifier.fillMaxWidth().testTag("ubicacion"))
        Button(onClick = { vm.guardar(nombre, presentacion, cantidad, ubicacion) }, enabled = !vm.guardando, modifier = Modifier.fillMaxWidth().testTag("guardar"), contentPadding = PaddingValues(16.dp), colors = ButtonDefaults.buttonColors(containerColor = Verde)) {
            Text(if (vm.guardando) "Guardando…" else if (item.id == 0) "Crear medicamento" else "Guardar cambios")
        }
        OutlinedButton(onClick = vm::volver, enabled = !vm.guardando, modifier = Modifier.fillMaxWidth()) { Text("Cancelar") }
    }
}
