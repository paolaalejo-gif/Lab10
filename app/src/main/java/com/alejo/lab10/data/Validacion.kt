package com.alejo.lab10.data

import java.text.SimpleDateFormat
import java.util.Locale

object Validacion {
    fun serie(nombre: String, fecha: String, calificacion: String, categoria: String): String? {
        if (listOf(nombre, fecha, calificacion, categoria).any { it.isBlank() })
            return "Completa todos los campos."
        if (nombre.trim().length > 100 || categoria.trim().length > 100)
            return "Nombre y categoría admiten hasta 100 caracteres."
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
        val valor = runCatching { formato.parse(fecha) }.getOrNull()
        if (!Regex("\\d{4}-\\d{2}-\\d{2}").matches(fecha) || valor == null || formato.format(valor) != fecha)
            return "Usa una fecha válida con formato AAAA-MM-DD."
        if (calificacion.toIntOrNull() !in 1..5)
            return "La calificación debe ser un número entre 1 y 5."
        return null
    }
}
