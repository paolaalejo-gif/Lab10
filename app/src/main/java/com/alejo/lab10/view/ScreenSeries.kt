package com.alejo.lab10.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.alejo.lab10.data.SerieApiService
import com.alejo.lab10.data.SerieModel
import com.alejo.lab10.data.Validacion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

private fun mensajeError(e: Exception): String {
    android.util.Log.e("Lab10", "Error al acceder a la API", e)
    return when (e) {
    is IOException -> "No se pudo conectar. Verifica que Django esté activo en el puerto 8000 y vuelve a intentar."
    is HttpException -> "El servidor respondió HTTP ${e.code()}. Revisa los datos o vuelve a intentar."
    else -> "No se pudo completar la operación. Vuelve a intentar."
    }
}

private fun <T> Response<T>.exigirExito(): Response<T> {
    if (!isSuccessful) throw HttpException(this)
    return this
}

private fun volverASeries(navController: NavHostController) {
    navController.navigate("series") { popUpTo("series") { inclusive = true }; launchSingleTop = true }
}

@Composable
fun ContenidoSeriesListado(navController: NavHostController, servicio: SerieApiService) {
    var lista by remember { mutableStateOf<List<SerieModel>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableIntStateOf(0) }

    LaunchedEffect(recarga) {
        cargando = true; error = null
        try { lista = servicio.selectSeries() }
        catch (e: CancellationException) { throw e }
        catch (e: Exception) { error = mensajeError(e) }
        finally { cargando = false }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Mis series", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("${lista.size} registros · API Django", style = MaterialTheme.typography.bodyMedium)
            }
            TextButton(onClick = { recarga++ }, enabled = !cargando) { Text("Actualizar") }
        }
        Spacer(Modifier.height(12.dp))
        if (cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 12.dp))
            Button(onClick = { recarga++ }) { Text("Reintentar") }
        }
        if (!cargando && error == null && lista.isEmpty()) {
            Text("Todavía no hay series. Usa + para registrar la primera.", Modifier.padding(vertical = 24.dp))
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
            items(lista, key = { it.id }) { serie ->
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("#${serie.id}  ${serie.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${serie.category} · ${serie.rating}/5", style = MaterialTheme.typography.bodyMedium)
                            Text("Estreno: ${serie.release_date}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { navController.navigate("serieVer/${serie.id}") }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Editar ${serie.name}")
                        }
                        IconButton(onClick = { navController.navigate("serieDel/${serie.id}") }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Eliminar ${serie.name}", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContenidoSerieEditar(navController: NavHostController, servicio: SerieApiService, pid: Int = 0) {
    var nombre by rememberSaveable(pid) { mutableStateOf("") }
    var fecha by rememberSaveable(pid) { mutableStateOf("") }
    var rating by rememberSaveable(pid) { mutableStateOf("") }
    var categoria by rememberSaveable(pid) { mutableStateOf("") }
    var cargando by remember { mutableStateOf(pid != 0) }
    var cargado by remember { mutableStateOf(pid == 0) }
    var guardando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var recarga by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pid, recarga) {
        if (pid != 0) {
            cargando = true; error = null
            try {
                val serie = servicio.selectSerie(pid.toString()).exigirExito().body()
                    ?: error("Respuesta vacía")
                nombre = serie.name; fecha = serie.release_date
                rating = serie.rating.toString(); categoria = serie.category; cargado = true
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { error = mensajeError(e) }
            finally { cargando = false }
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(if (pid == 0) "Nueva serie" else "Editar serie", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(if (pid == 0) "Agrega una serie a tu catálogo." else "Modifica los datos y guarda los cambios.")
        if (cargando || guardando) LinearProgressIndicator(Modifier.fillMaxWidth())
        OutlinedTextField(if (pid == 0) "Asignado por el servidor" else pid.toString(), {}, readOnly = true,
            label = { Text("ID (solo lectura)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth().testTag("nombre"), enabled = cargado && !guardando, singleLine = true)
        OutlinedTextField(fecha, { fecha = it }, label = { Text("Fecha de estreno (AAAA-MM-DD)") },
            modifier = Modifier.fillMaxWidth().testTag("fecha"), enabled = cargado && !guardando, singleLine = true)
        OutlinedTextField(rating, { rating = it }, label = { Text("Calificación (1 a 5)") },
            modifier = Modifier.fillMaxWidth().testTag("rating"), enabled = cargado && !guardando, singleLine = true)
        OutlinedTextField(categoria, { categoria = it }, label = { Text("Categoría") },
            modifier = Modifier.fillMaxWidth().testTag("categoria"), enabled = cargado && !guardando, singleLine = true)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.testTag("error")) }
        if (!cargado && !cargando) Button(onClick = { recarga++ }) { Text("Reintentar") }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { volverASeries(navController) }, enabled = !guardando) { Text("Cancelar") }
            Button(enabled = cargado && !guardando, modifier = Modifier.testTag("guardar"), onClick = {
                error = Validacion.serie(nombre, fecha, rating, categoria)
                if (error == null) {
                    guardando = true
                    scope.launch {
                        try {
                            val serie = SerieModel(pid, nombre.trim(), fecha, rating.toInt(), categoria.trim())
                            if (pid == 0) servicio.insertSerie(serie).exigirExito()
                            else servicio.updateSerie(pid.toString(), serie).exigirExito()
                            volverASeries(navController)
                        } catch (e: CancellationException) { throw e }
                        catch (e: Exception) { error = mensajeError(e) }
                        finally { guardando = false }
                    }
                }
            }) { Text(if (guardando) "Guardando…" else "Grabar") }
        }
    }
}

@Composable
fun ContenidoSerieEliminar(navController: NavHostController, servicio: SerieApiService, id: Int) {
    var borrando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = { if (!borrando) volverASeries(navController) },
        title = { Text("Confirmar eliminación") },
        text = { Column {
            Text("¿Eliminar la serie #$id? Esta acción no se puede deshacer.")
            if (borrando) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        } },
        confirmButton = { TextButton(enabled = !borrando, onClick = {
            borrando = true; error = null
            scope.launch {
                try { servicio.deleteSerie(id.toString()).exigirExito(); volverASeries(navController) }
                catch (e: CancellationException) { throw e }
                catch (e: Exception) { error = mensajeError(e) }
                finally { borrando = false }
            }
        }) { Text("Eliminar") } },
        dismissButton = { TextButton(enabled = !borrando, onClick = { volverASeries(navController) }) { Text("Cancelar") } }
    )
}
