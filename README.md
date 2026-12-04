# Lab10 - Consumo de API con Retrofit II

Parte guiada de Android, desde 1.1 hasta **4.1: ejecutar y probar el CRUD de Series**.
Proyecto nuevo creado en Android Studio con Empty Activity (Jetpack Compose), Kotlin y package `com.alejo.lab10`.

## Qué está implementado

- Permiso INTERNET y `network_security_config.xml`: HTTP permitido solo a `10.0.2.2`; bloqueado por defecto para otros hosts.
- Retrofit 2.11.0 y Gson, corrutinas y Navigation Compose.
- `SerieModel` con id, name, release_date, rating y category.
- `SerieApiService` con listado, consulta individual, creación, actualización y eliminación.
- `ScreenSeries.kt`: listado, formulario crear/editar y diálogo de eliminación.
- `SeriesApp.kt`: Scaffold, barra superior, Inicio/Series, FAB y rutas de la guía.
- Validación de campos obligatorios, fecha real AAAA-MM-DD y calificación entera de 1 a 5.
- Manejo de errores con reintento, indicador de carga y navegación únicamente después de una respuesta correcta.
- Cancelar eliminación conserva el registro. DELETE usa `Response<Unit>` porque Django devuelve 204 sin cuerpo.

## Abrir y ejecutar

1. Abrir esta carpeta como proyecto en una ventana nueva de Android Studio.
2. Sincronizar Gradle. Se usa el wrapper incluido, JDK 25 y compile/target SDK 37, que corresponden al entorno instalado.
3. Tener activo el backend Django de la parte anterior en el puerto 8000. En este equipo se reutilizó una copia aislada del backend existente en `C:\alejo\servidor-Lab10`, sin modificar su contrato HTTP:

```powershell
cd C:\alejo\servidor-Lab10
python -m pip install -r requirements.txt
python manage.py migrate
python manage.py runserver 0.0.0.0:8000
```

4. Iniciar un emulador y ejecutar `app`. La URL se define una sola vez en `data/ApiClient.kt`: `http://10.0.2.2:8000/`.
5. En Android 17 o superior, pulsar **Permitir conexión local** y conceder acceso a dispositivos cercanos cuando Android lo solicite. La app comprueba el permiso antes de abrir Series. En versiones anteriores no se pide este permiso.

`10.0.2.2` identifica al equipo anfitrión desde el emulador. Esta configuración no necesita `adb reverse`. Un teléfono físico necesita la IP LAN del servidor y una excepción explícita para ese host en el XML de seguridad.

## Cómo funciona la conexión (4.1)

La actividad abre `SeriesApp`. Retrofit convierte las funciones suspend de `SerieApiService` en peticiones HTTP al servidor Django. Gson convierte entre JSON y `SerieModel`. El listado se carga con GET; al editar se consulta primero el registro por su ID; el formulario envía POST para un registro nuevo o PUT para uno existente. El diálogo solo envía DELETE después de confirmar. Tras guardar o borrar correctamente se vuelve al listado y se consulta otra vez la API, sin acumular filas duplicadas.

| Acción | Método y ruta | Resultado observado |
| --- | --- | --- |
| Listar | GET /serie | 200 |
| Consultar un registro | GET /serie/{id} | 200 |
| Crear | POST /serie | 201 |
| Actualizar | PUT /serie/{id} | 200 |
| Eliminar | DELETE /serie/{id} | 204, sin cuerpo |

Ejemplo de JSON de creación:

```json
{"name":"Serie Alejo CRUD","release_date":"2024-09-22","rating":4,"category":"Drama"}
```

## Verificación y evidencias

- [Capturas completas organizadas por punto del laboratorio](docs/capturas-por-punto/): 29 imágenes de Android Studio, desde 1.1 hasta 4.1. Cada carpeta incluye una explicación lista para pegar; los archivos largos se muestran en varias tomas consecutivas.
- [Explicaciones de los nueve puntos](docs/capturas-por-punto/Explicaciones_para_pegar.txt) e [índice de capturas](docs/capturas-por-punto/Indice_de_capturas.txt).
- Compilación `assembleDebug`: correcta.
- Análisis `lintDebug`: 0 errores; las advertencias son recomendaciones, principalmente de catálogo de versiones, recursos de plantilla y formato Kotlin.
- `ValidacionTest`: 6 pruebas aprobadas (bisiesto, fecha inexistente, formato, rating inválido, campos vacíos y longitud máxima).
- `SeriesCrudTest`: prueba aprobada contra Django real. Crea su propio registro, lo edita, cancela una eliminación y finalmente lo elimina.
- Todas las capturas JPG provienen de la ventana de **Android Studio**; las pruebas muestran su emulador integrado.
- [Video del CRUD real (2 min 42 s, sin audio)](docs/evidencias/Lab10-CRUD-Alejo.mp4).
- [Informe con las 20 capturas de Android Studio](docs/Lab10_Alejo_evidencias_1_a_4_1.pdf).
- [Capturas y resultados de ejecución](docs/evidencias/).
- [Extracto de respuestas HTTP de Django](docs/evidencias/peticiones-serie.txt).

Para repetir verificaciones locales:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

La prueba de interfaz espera el backend con `Dark` en el ID 2, como en los datos de prueba utilizados. Solo elimina la serie que crea. En un emulador Android 17 debe concederse primero el permiso de red local a la app. Después:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

El argumento opcional `capturas=true` pausa la prueba en cada estado para guardar capturas del IDE; no se utiliza en la ejecución normal.

## Ajuste por la versión del emulador

La primera conexión falló porque target SDK 37 requiere `ACCESS_LOCAL_NETWORK`, además del permiso INTERNET y la excepción HTTP de la guía. Se incorporó una solicitud de permiso en tiempo de ejecución y se comprobó después el CRUD completo. Referencias: [seguridad de red](https://developer.android.com/privacy-and-security/security-config), [permiso de red local de Android 17](https://developer.android.com/privacy-and-security/local-network-permission), [red del emulador](https://developer.android.com/studio/run/emulator-networking-address).

Se conserva la declaración directa de las cuatro dependencias indicadas por la guía. Gradle resuelve la versión compatible más alta cuando una biblioteca del catálogo ya aporta una versión posterior.

Este avance termina en el punto 4.1. El ejercicio del proyecto propio y Bookshelf quedan para una actividad posterior.
