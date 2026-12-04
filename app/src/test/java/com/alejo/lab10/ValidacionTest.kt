package com.alejo.lab10

import com.alejo.lab10.data.Validacion
import org.junit.Assert.*
import org.junit.Test

class ValidacionTest {
    @Test fun aceptaFechaBisiestaYCalificacionValida() {
        assertNull(Validacion.serie("Dark", "2024-02-29", "5", "Drama"))
    }
    @Test fun rechazaDiaInexistente() {
        assertNotNull(Validacion.serie("Dark", "2025-02-29", "5", "Drama"))
    }
    @Test fun exigeFormatoCompletoDeFecha() {
        assertNotNull(Validacion.serie("Dark", "2024-2-9", "5", "Drama"))
        assertNotNull(Validacion.serie("Dark", "2024-02-29abc", "5", "Drama"))
    }
    @Test fun rechazaCalificacionInvalidaSinLanzarExcepcion() {
        listOf("abc", "0", "6", "999999999999").forEach {
            assertNotNull(Validacion.serie("Dark", "2024-01-01", it, "Drama"))
        }
    }
    @Test fun rechazaCamposVacios() {
        assertNotNull(Validacion.serie(" ", "2024-01-01", "5", "Drama"))
    }
    @Test fun rechazaTextoDemasiadoLargo() {
        assertNotNull(Validacion.serie("a".repeat(101), "2024-01-01", "5", "Drama"))
    }
}
