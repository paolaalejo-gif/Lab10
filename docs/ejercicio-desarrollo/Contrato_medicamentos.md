# Contrato del inventario de medicamentos

Extensión educativa del dominio DispenSalud para el ejercicio de desarrollo. Reutiliza la tabla y el servicio Django local existentes; no modifica el sistema de pacientes, tratamientos ni sus datos reales.

Base del emulador: `http://10.0.2.2:8000/`. No hay autenticación en este servidor de prácticas. Todas las solicitudes de escritura usan JSON.

| Operación | Ruta | Respuesta correcta |
| --- | --- | --- |
| Consultar inventario | GET /medicamentos | 200, lista ordenada por ID |
| Consultar detalle | GET /medicamentos/{id} | 200, objeto |
| Crear | POST /medicamentos | 201, objeto con ID del servidor |
| Modificar | PUT /medicamentos/{id} | 200, objeto actualizado |
| Eliminar | DELETE /medicamentos/{id} | 204, sin cuerpo |

Los textos nombre, presentación y ubicación son obligatorios y tienen un máximo de 100 caracteres. La cantidad es un entero de 0 a 2147483647. El ID lo asigna Django. Un cuerpo inválido devuelve 400 y un ID inexistente devuelve 404. La aplicación no reintenta escrituras automáticamente y conserva los campos al fallar.

```json
{"nombre":"Insumo de prueba Alejo", "presentacion":"Caja de demostración", "cantidad":20, "ubicacion":"Compartimento 3"}
```

Los registros de las pruebas son ficticios. Estas cantidades describen existencias de inventario, no dosis ni instrucciones de tratamiento.
