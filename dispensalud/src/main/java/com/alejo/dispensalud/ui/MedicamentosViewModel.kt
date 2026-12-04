package com.alejo.dispensalud.ui

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alejo.dispensalud.data.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class MedicamentosViewModel(private val repository: MedicamentosRepository) : ViewModel() {
    var lista by mutableStateOf<List<Medicamento>>(emptyList()); private set
    var cargando by mutableStateOf(false); private set
    var guardando by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set
    var mensaje by mutableStateOf<String?>(null); private set
    var editor by mutableStateOf<Medicamento?>(null); private set
    var pendienteEliminar by mutableStateOf<Medicamento?>(null); private set

    init { cargar() }

    private fun errorDe(t: Exception) = when (t) {
        is IOException -> "No se pudo conectar. Revisa el servidor Django e intenta otra vez."
        is HttpException -> when (t.code()) {
            400 -> "El servidor rechazó los datos. Revisa los campos del medicamento."
            404 -> "El registro ya no existe. Actualiza el inventario."
            else -> "El servidor respondió HTTP ${t.code()}. Intenta nuevamente."
        }
        else -> "No se pudo completar la operación. Intenta nuevamente."
    }
    fun cargar() {
        if (cargando || guardando) return
        viewModelScope.launch {
            cargando = true; error = null
            try { lista = repository.listar() }
            catch (t: CancellationException) { throw t }
            catch (t: Exception) { error = errorDe(t) }
            finally { cargando = false }
        }
    }
    fun nuevo() { error = null; mensaje = null; editor = Medicamento() }
    fun editar(item: Medicamento) {
        if (cargando) return
        viewModelScope.launch {
            cargando = true; error = null; mensaje = null
            try { editor = repository.obtener(item.id) }
            catch (t: CancellationException) { throw t }
            catch (t: Exception) { error = errorDe(t) }
            finally { cargando = false }
        }
    }
    fun volver() { if (!guardando) { editor = null; error = null } }
    fun guardar(nombre: String, presentacion: String, cantidad: String, ubicacion: String) {
        if (guardando) return
        error = ValidacionMedicamento.error(nombre, presentacion, cantidad, ubicacion)
        if (error != null) return
        val actual = editor ?: return
        val datos = MedicamentoInput(nombre.trim(), presentacion.trim(), cantidad.toInt(), ubicacion.trim())
        viewModelScope.launch {
            guardando = true
            try {
                val guardado = repository.guardar(actual.id, datos)
                editor = null
                mensaje = if (actual.id == 0) "Medicamento #${guardado.id} creado con POST." else "Medicamento #${guardado.id} actualizado con PUT."
            } catch (t: CancellationException) { throw t }
            catch (t: Exception) { error = errorDe(t) }
            finally { guardando = false }
            if (editor == null) cargar()
        }
    }
    fun pedirEliminar(item: Medicamento) { pendienteEliminar = item; error = null }
    fun cancelarEliminar() { if (!guardando) pendienteEliminar = null }
    fun eliminar() {
        val item = pendienteEliminar ?: return
        if (guardando) return
        viewModelScope.launch {
            guardando = true; error = null
            try {
                repository.eliminar(item.id)
                pendienteEliminar = null
                mensaje = "Medicamento #${item.id} eliminado con DELETE."
            } catch (t: CancellationException) { throw t }
            catch (t: Exception) { error = errorDe(t) }
            finally { guardando = false }
            if (pendienteEliminar == null) cargar()
        }
    }
}
