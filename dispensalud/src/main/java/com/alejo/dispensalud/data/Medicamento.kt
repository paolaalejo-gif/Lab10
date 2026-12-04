package com.alejo.dispensalud.data

data class Medicamento(
    val id: Int = 0,
    val nombre: String = "",
    val presentacion: String = "",
    val cantidad: Int = 0,
    val ubicacion: String = ""
)

data class MedicamentoInput(
    val nombre: String,
    val presentacion: String,
    val cantidad: Int,
    val ubicacion: String
)

object ValidacionMedicamento {
    fun error(nombre: String, presentacion: String, cantidad: String, ubicacion: String): String? {
        if (listOf(nombre, presentacion, ubicacion).any { it.isBlank() }) return "Completa los campos de texto."
        if (listOf(nombre, presentacion, ubicacion).any { it.trim().length > 100 }) return "Cada texto admite hasta 100 caracteres."
        val stock = cantidad.toIntOrNull() ?: return "La cantidad debe ser un número entero válido."
        if (stock < 0) return "La cantidad no puede ser negativa."
        return null
    }
}
