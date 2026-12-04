package com.alejo.dispensalud.data

import retrofit2.HttpException

interface MedicamentosRepository {
    suspend fun listar(): List<Medicamento>
    suspend fun obtener(id: Int): Medicamento
    suspend fun guardar(id: Int, datos: MedicamentoInput): Medicamento
    suspend fun eliminar(id: Int)
}

class NetworkMedicamentosRepository(private val api: MedicamentosApi) : MedicamentosRepository {
    override suspend fun listar() = api.listar()
    override suspend fun obtener(id: Int) = api.obtener(id)
    override suspend fun guardar(id: Int, datos: MedicamentoInput) =
        if (id == 0) api.crear(datos) else api.actualizar(id, datos)
    override suspend fun eliminar(id: Int) {
        val response = api.eliminar(id)
        if (!response.isSuccessful) throw HttpException(response)
    }
}
