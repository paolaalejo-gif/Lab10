package com.alejo.lab10.data
import java.text.SimpleDateFormat
import java.util.Locale

object Validacion {
    fun serie(values: List<String>): String? {
        if (values.any { it.isBlank() }) return "Completa todos los campos."
        if (values[0].trim().length > 100 || values[3].trim().length > 100)
            return "Nombre y categoría admiten hasta 100 caracteres."
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
        val fecha = runCatching { formato.parse(values[1]) }.getOrNull()
        if (fecha == null || !Regex("\\d{4}-\\d{2}-\\d{2}").matches(values[1]) || formato.format(fecha) != values[1])
            return "Usa una fecha válida con formato AAAA-MM-DD."
        if (values[2].toIntOrNull() !in 1..5) return "La calificación debe ser un número entre 1 y 5."
        return null
    }
    fun medicamento(values: List<String>): String? {
        if (values.any { it.isBlank() }) return "Completa todos los campos."
        if (listOf(values[0], values[1], values[3]).any { it.trim().length > 100 })
            return "Los campos de texto admiten hasta 100 caracteres."
        if ((values[2].toIntOrNull() ?: -1) !in 0..1000000)
            return "La cantidad debe ser un entero entre 0 y 1000000."
        return null
    }
}
