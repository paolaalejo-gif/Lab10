package com.alejo.bookshelf.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alejo.bookshelf.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface BooksUiState {
    data object Loading : BooksUiState
    data class Success(val query: String, val books: List<Book>) : BooksUiState
    data class Error(val message: String) : BooksUiState
}

class BooksViewModel(private val repository: BooksRepository) : ViewModel() {
    var state by mutableStateOf<BooksUiState>(BooksUiState.Loading); private set
    var query by mutableStateOf("android")
    private var searchJob: Job? = null
    init { search() }

    fun search(term: String = query) {
        query = term
        searchJob?.cancel()
        if (term.isBlank()) { state = BooksUiState.Error("Escribe un título, autor o tema."); return }
        searchJob = viewModelScope.launch {
            state = BooksUiState.Loading
            try { state = BooksUiState.Success(term.trim(), repository.search(term)) }
            catch (t: CancellationException) { throw t }
            catch (t: IOException) { state = BooksUiState.Error("No se pudo conectar con Google Books. Revisa tu conexión y vuelve a intentar.") }
            catch (t: HttpException) {
                state = BooksUiState.Error(when (t.code()) {
                    429 -> "Google Books alcanzó su cuota de consultas. Inténtalo más tarde."
                    403 -> "Google Books no autorizó esta consulta. Revisa el acceso a la API."
                    else -> "Google Books respondió HTTP ${t.code()}. Vuelve a intentar."
                })
            }
            catch (t: Exception) { state = BooksUiState.Error("No pudimos cargar los libros. Vuelve a intentar.") }
        }
    }
}
