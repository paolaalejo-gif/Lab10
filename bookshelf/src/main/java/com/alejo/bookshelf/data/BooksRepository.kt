package com.alejo.bookshelf.data

interface BooksRepository {
    suspend fun search(query: String): List<Book>
}

/** Busca los IDs y solicita el detalle de cada volumen, como indica el codelab. */
class NetworkBooksRepository(private val service: BooksApiService) : BooksRepository {
    override suspend fun search(query: String): List<Book> {
        val term = query.trim()
        require(term.isNotEmpty()) { "Escribe un término para buscar." }
        val ids = service.search(term).items.orEmpty().map { it.id }.filter { it.isNotBlank() }.distinct().take(12)
        return ids.map { id -> service.volume(id).toBook() }
    }
}
