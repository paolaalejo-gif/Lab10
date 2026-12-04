package com.alejo.bookshelf.data

data class VolumesResponse(val items: List<Volume>? = null)
data class Volume(val id: String = "", val volumeInfo: VolumeInfo = VolumeInfo())
data class VolumeInfo(
    val title: String? = null,
    val authors: List<String>? = null,
    val publishedDate: String? = null,
    val description: String? = null,
    val pageCount: Int? = null,
    val imageLinks: ImageLinks? = null
)
data class ImageLinks(val thumbnail: String? = null, val smallThumbnail: String? = null)

data class Book(
    val id: String,
    val title: String,
    val authors: String,
    val publishedDate: String,
    val description: String,
    val pageCount: Int?,
    val thumbnail: String?
)

fun secureThumbnail(url: String?): String? = when {
    url == null -> null
    url.startsWith("https://") -> url
    url.startsWith("http://") -> "https://" + url.removePrefix("http://")
    else -> null
}

fun Volume.toBook() = Book(
    id = id,
    title = volumeInfo.title?.takeIf { it.isNotBlank() } ?: "Título no disponible",
    authors = volumeInfo.authors?.filter { it.isNotBlank() }?.joinToString(", ")?.takeIf { it.isNotBlank() } ?: "Autor no indicado",
    publishedDate = volumeInfo.publishedDate.orEmpty(),
    description = volumeInfo.description.orEmpty(),
    pageCount = volumeInfo.pageCount,
    thumbnail = secureThumbnail(volumeInfo.imageLinks?.thumbnail ?: volumeInfo.imageLinks?.smallThumbnail)
)
