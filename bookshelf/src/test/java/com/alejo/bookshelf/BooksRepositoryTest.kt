package com.alejo.bookshelf

import com.alejo.bookshelf.data.*
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

private class FakeBooksApiService : BooksApiService {
    val calls = mutableListOf<String>()
    var response = VolumesResponse(listOf(Volume("uno"), Volume("dos")))
    var fail = false
    override suspend fun search(query: String, maxResults: Int): VolumesResponse {
        calls += "buscar:$query"
        if (fail) throw IOException("Sin conexión")
        return response
    }
    override suspend fun volume(id: String): Volume {
        calls += "detalle:$id"
        return Volume(id, VolumeInfo(title = "Libro $id", authors = listOf("Alejo"), imageLinks = ImageLinks(thumbnail = "http://books.google.com/$id")))
    }
}

class BooksRepositoryTest {
    @Test fun obtieneDetalleDeCadaResultadoConDependenciaInyectada() = runBlocking {
        val service = FakeBooksApiService()
        val books = NetworkBooksRepository(service).search("  android  ")
        assertEquals(listOf("buscar:android", "detalle:uno", "detalle:dos"), service.calls)
        assertEquals(listOf("Libro uno", "Libro dos"), books.map { it.title })
        assertEquals("https://books.google.com/uno", books.first().thumbnail)
    }
    @Test fun consultaSinItemsProduceListaVacia() = runBlocking {
        val service = FakeBooksApiService().apply { response = VolumesResponse() }
        assertTrue(NetworkBooksRepository(service).search("sin resultados").isEmpty())
        assertEquals(1, service.calls.size)
    }
    @Test fun noRepiteSolicitudesParaIdsDuplicados() = runBlocking {
        val service = FakeBooksApiService().apply { response = VolumesResponse(listOf(Volume("uno"), Volume("uno"), Volume(""))) }
        assertEquals(1, NetworkBooksRepository(service).search("prueba").size)
        assertEquals(listOf("buscar:prueba", "detalle:uno"), service.calls)
    }
    @Test fun propagaLaFallaDelServicioParaMostrarErrorEnLaInterfaz() = runBlocking {
        val repository = NetworkBooksRepository(FakeBooksApiService().apply { fail = true })
        try { repository.search("android"); fail("Se esperaba una falla de red") } catch (_: IOException) { }
    }
    @Test fun completaMetadatosOpcionalesSinImagen() {
        val book = Volume("id").toBook()
        assertEquals("Título no disponible", book.title)
        assertEquals("Autor no indicado", book.authors)
        assertNull(book.thumbnail)
    }
    @Test fun conservaHttpsYRechazaEsquemasNoAdmitidos() {
        assertEquals("https://books.google.com/a", secureThumbnail("https://books.google.com/a"))
        assertNull(secureThumbnail("file:///etc/passwd"))
    }
    @Test fun interpretaJsonSinItemsYConCamposOpcionales() {
        val response = Gson().fromJson("{\"totalItems\":0}", VolumesResponse::class.java)
        assertTrue(response.items.orEmpty().isEmpty())
        val volume = Gson().fromJson("{\"id\":\"demo\",\"volumeInfo\":{\"title\":\"Android\"}}", Volume::class.java)
        assertEquals("Android", volume.toBook().title)
        assertNull(volume.toBook().thumbnail)
    }
    @Test fun busquedaVaciaNoLlamaAlServicio() = runBlocking {
        val service = FakeBooksApiService()
        try { NetworkBooksRepository(service).search("  "); fail("Se esperaba una validación") } catch (_: IllegalArgumentException) { }
        assertTrue(service.calls.isEmpty())
    }
}
