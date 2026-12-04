from rest_framework.test import APITestCase


class MedicamentosApiTests(APITestCase):
    """Contrato HTTP en una base aislada; no toca los registros del laboratorio."""
    def setUp(self):
        self.datos = dict(nombre='Insumo Alejo', presentacion='Caja demo', cantidad=20, ubicacion='Compartimento 3')

    def test_ciclo_crud_persistido(self):
        creado = self.client.post('/medicamentos', self.datos, format='json')
        self.assertEqual(creado.status_code, 201)
        pk = creado.data['id']
        self.assertEqual(self.client.get(f'/medicamentos/{pk}').data['cantidad'], 20)
        datos = dict(self.datos, nombre='Insumo Alejo editado', cantidad=12)
        editado = self.client.put(f'/medicamentos/{pk}', datos, format='json')
        self.assertEqual(editado.status_code, 200)
        listado = self.client.get('/medicamentos')
        self.assertEqual(listado.status_code, 200)
        self.assertEqual(listado.data[0]['nombre'], datos['nombre'])
        eliminado = self.client.delete(f'/medicamentos/{pk}')
        self.assertEqual(eliminado.status_code, 204)
        self.assertEqual(eliminado.content, b'')
        self.assertEqual(self.client.get(f'/medicamentos/{pk}').status_code, 404)

    def test_acepta_stock_cero(self):
        self.assertEqual(self.client.post('/medicamentos', dict(self.datos, cantidad=0), format='json').status_code, 201)

    def test_rechaza_stock_negativo(self):
        self.assertEqual(self.client.post('/medicamentos', dict(self.datos, cantidad=-1), format='json').status_code, 400)

    def test_rechaza_stock_fuera_del_rango_entero(self):
        self.assertEqual(self.client.post('/medicamentos', dict(self.datos, cantidad=2147483648), format='json').status_code, 400)

    def test_rechaza_stock_decimal(self):
        self.assertEqual(self.client.post('/medicamentos', dict(self.datos, cantidad=1.5), format='json').status_code, 400)

    def test_rechaza_campo_requerido_vacio(self):
        self.assertEqual(self.client.post('/medicamentos', dict(self.datos, nombre=''), format='json').status_code, 400)

    def test_rechaza_textos_fuera_de_longitud(self):
        self.assertEqual(self.client.post('/medicamentos', dict(self.datos, ubicacion='x'*101), format='json').status_code, 400)

    def test_id_inexistente(self):
        self.assertEqual(self.client.put('/medicamentos/999999', self.datos, format='json').status_code, 404)
        self.assertEqual(self.client.delete('/medicamentos/999999').status_code, 404)
