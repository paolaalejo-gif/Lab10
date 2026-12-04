package com.alejo.bookshelf.ui

import android.text.Html
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.alejo.bookshelf.data.Book

private val Tinta = Color(0xFF1B3349)
private val Papel = Color(0xFFFAF7F1)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookshelfScreen(vm: BooksViewModel) {
    var selected by remember { mutableStateOf<Book?>(null) }
    Scaffold(containerColor = Papel, topBar = {
        TopAppBar(title = { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.AutoMirrored.Filled.MenuBook, null)
            Text("Bookshelf", fontWeight = FontWeight.Bold)
        } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = Papel, titleContentColor = Tinta))
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tu próxima lectura", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Tinta)
                Text("Explora títulos, autores y nuevas ideas.", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(vm.query, { vm.query = it }, singleLine = true, label = { Text("Buscar en Google Books") },
                    trailingIcon = { IconButton(onClick = { vm.search() }) { Icon(Icons.Default.Search, "Buscar libros") } },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search), keyboardActions = KeyboardActions(onSearch = { vm.search() }),
                    modifier = Modifier.fillMaxWidth().testTag("busqueda"), shape = RoundedCornerShape(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Android", "Novelas", "Diseño").forEach { tema ->
                        SuggestionChip(onClick = { vm.search(tema.lowercase()) }, label = { Text(tema) })
                    }
                }
            }
            when (val state = vm.state) {
                BooksUiState.Loading -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(color = Tinta)
                    Text("Buscando libros y sus portadas…", modifier = Modifier.padding(20.dp))
                }
                is BooksUiState.Error -> Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.CloudOff, null, Modifier.size(48.dp), tint = Tinta)
                    Text(state.message, modifier = Modifier.padding(vertical = 20.dp))
                    Button(onClick = { vm.search() }) { Text("Reintentar") }
                }
                is BooksUiState.Success -> {
                    Text("${state.books.size} libros · ${state.query}", style = MaterialTheme.typography.labelLarge, color = Tinta, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp).testTag("resultados"))
                    if (state.books.isEmpty()) Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) { Text("No encontramos libros. Prueba con otro título o autor.") }
                    else LazyVerticalGrid(columns = GridCells.Adaptive(150.dp), modifier = Modifier.fillMaxSize().testTag("libros"), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(state.books, key = { it.id }) { book -> BookCard(book) { selected = book } }
                    }
                }
            }
        }
    }
    selected?.let { book ->
        AlertDialog(onDismissRequest = { selected = null }, title = { Text(book.title) }, text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(book.authors, fontWeight = FontWeight.Bold)
                if (book.publishedDate.isNotBlank()) Text("Publicación: ${book.publishedDate}")
                book.pageCount?.let { Text("$it páginas") }
                Text(if (book.description.isBlank()) "Este libro no tiene descripción disponible." else Html.fromHtml(book.description, Html.FROM_HTML_MODE_LEGACY).toString())
                Text("Información de Google Books", style = MaterialTheme.typography.labelSmall)
            }
        }, confirmButton = { TextButton(onClick = { selected = null }) { Text("Cerrar") } })
    }
}

@Composable
private fun BookCard(book: Book, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth().testTag("libro-${book.id}"), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        var failed by remember(book.thumbnail) { mutableStateOf(false) }
        Box(Modifier.fillMaxWidth().height(205.dp).background(Color(0xFFE8E4DA)), contentAlignment = Alignment.Center) {
            if (book.thumbnail == null || failed) Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(48.dp), tint = Tinta)
                Text("Sin portada", style = MaterialTheme.typography.labelMedium)
            } else AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(book.thumbnail).crossfade(true).build(),
                contentDescription = "Portada de ${book.title}", contentScale = ContentScale.Fit,
                onError = { failed = true }, modifier = Modifier.fillMaxSize().padding(12.dp))
        }
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(book.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Tinta)
            Text(book.authors, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
        }
    }
}
