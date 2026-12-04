# API educativa de Lab10

Esta copia permite reproducir las pruebas de Series y el inventario de medicamentos de DispenSalud sin acceder a datos de producción.

```powershell
python -m pip install -r requirements.txt
python manage.py migrate
python manage.py runserver 0.0.0.0:8000
```

La base SQLite se crea localmente y no se incluye en Git. La clave de Django es de demostración. El servidor está pensado para el laboratorio local; no debe exponerse como servicio de producción.

La tabla `Medicamento` conserva el contrato existente: `id`, `nombre`, `presentacion`, `cantidad` y `ubicacion`. Ofrece GET y POST en `/medicamentos` y GET, PUT y DELETE en `/medicamentos/{id}`, sin barra final. DELETE responde 204 sin cuerpo.
