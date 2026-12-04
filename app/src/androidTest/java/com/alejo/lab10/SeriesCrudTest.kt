package com.alejo.lab10

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Prueba de interfaz contra el backend Django real. Solo elimina el registro que crea. */
class SeriesCrudTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun texto(texto: String) = compose.onNodeWithText(texto)
    private fun esperar(texto: String) {
        compose.waitUntil(20000) { compose.onAllNodesWithText(texto).fetchSemanticsNodes().isNotEmpty() }
    }
    private fun campo(tag: String, value: String) {
        compose.onNodeWithTag(tag).performScrollTo().performTextReplacement(value)
        Espresso.closeSoftKeyboard()
    }
    private fun evidencia(nombre: String) {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        if (InstrumentationRegistry.getArguments().getString("capturas") != "true") return
        val dir = File(instrumentation.targetContext.getExternalFilesDir(null), "evidencias").apply { mkdirs() }
        File(dir, "etapa.txt").writeText(nombre)
        val continuar = File(dir, "$nombre.continuar")
        val limite = System.currentTimeMillis() + 120000
        while (!continuar.exists() && System.currentTimeMillis() < limite) Thread.sleep(200)
        check(continuar.exists()) { "No se confirmó la captura de Android Studio: $nombre" }
    }

    @Test fun crudCompletoConValidacionYCancelacion() {
        esperar("Tu catálogo de series")
        evidencia("06-inicio")
        texto("Ver mis series").performClick()
        esperar("#2  Dark")
        evidencia("07-listado-get")
        compose.onNodeWithContentDescription("Agregar serie").performClick()
        esperar("Nueva serie")
        compose.onNodeWithTag("guardar").performScrollTo().performClick()
        esperar("Completa todos los campos.")
        evidencia("08-validacion")
        campo("nombre", "Serie Alejo CRUD")
        campo("fecha", "2024-09-22")
        campo("rating", "4")
        campo("categoria", "Drama")
        evidencia("09-nueva-serie")
        compose.onNodeWithTag("guardar").performScrollTo().performClick()
        compose.waitUntil(20000) { compose.onAllNodesWithContentDescription("Editar Serie Alejo CRUD").fetchSemanticsNodes().isNotEmpty() }
        evidencia("10-creacion-post")
        compose.onNodeWithContentDescription("Editar Serie Alejo CRUD").performClick()
        compose.waitUntil(20000) { compose.onAllNodesWithText("Serie Alejo CRUD").fetchSemanticsNodes().isNotEmpty() }
        campo("nombre", "Serie Alejo editada")
        campo("fecha", "2024-10-10")
        campo("rating", "5")
        evidencia("11-edicion")
        compose.onNodeWithTag("guardar").performScrollTo().performClick()
        compose.waitUntil(20000) { compose.onAllNodesWithContentDescription("Eliminar Serie Alejo editada").fetchSemanticsNodes().isNotEmpty() }
        evidencia("12-actualizacion-put")
        compose.onNodeWithContentDescription("Eliminar Serie Alejo editada").performClick()
        esperar("Confirmar eliminación")
        evidencia("13-confirmar-eliminacion")
        texto("Cancelar").performClick()
        compose.waitUntil(20000) { compose.onAllNodesWithContentDescription("Eliminar Serie Alejo editada").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Eliminar Serie Alejo editada").performClick()
        esperar("Confirmar eliminación")
        texto("Eliminar").performClick()
        esperar("#2  Dark")
        compose.onNodeWithContentDescription("Editar Serie Alejo editada").assertDoesNotExist()
        evidencia("14-eliminacion-delete")
    }
}
