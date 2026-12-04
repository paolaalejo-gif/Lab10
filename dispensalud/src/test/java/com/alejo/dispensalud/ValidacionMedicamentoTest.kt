package com.alejo.dispensalud

import com.alejo.dispensalud.data.ValidacionMedicamento
import org.junit.Assert.*
import org.junit.Test

class ValidacionMedicamentoTest {
    private fun error(stock: String) = ValidacionMedicamento.error("Insumo demo", "Caja", stock, "Estante 1")
    @Test fun aceptaInventarioAgotado() { assertNull(error("0")) }
    @Test fun aceptaCantidadPositiva() { assertNull(error("25")) }
    @Test fun rechazaCantidadNegativa() { assertNotNull(error("-1")) }
    @Test fun rechazaDecimalesYDesbordamiento() { listOf("2.5", "hola", "2147483648", "").forEach { assertNotNull(error(it)) } }
    @Test fun rechazaNombreVacio() { assertNotNull(ValidacionMedicamento.error(" ", "Caja", "2", "Estante")) }
    @Test fun respetaMaximoDelServidor() { assertNotNull(ValidacionMedicamento.error("a".repeat(101), "Caja", "2", "Estante")) }
}
