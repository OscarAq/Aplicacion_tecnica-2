# Prueba Técnica — Aplicación Android (Kotlin)
### Ingeniería de Software II

Aplicación Android desarrollada en **Kotlin** con **Jetpack Compose** que cumple
los tres requisitos de la prueba: Capa de Seguridad, Capa de Datos y Capa de
Presentación. El código está documentado, organizado por capas (SOLID) y maneja
errores con `try/catch` y validación de los códigos de respuesta HTTP.

---

## 1. Cómo ejecutar

1. Abrir el proyecto en **Android Studio**.
2. Crear `api.credentials.properties` en la raíz del proyecto y definir, como `CLAVE=valor`, las claves indicadas en el PDF: `API_TEST_USER`, `API_TEST_IDENTIFICATION`, `API_TEST_ENCODED_USER` y `API_TEST_ENCODED_PASSWORD`. El archivo está excluido de Git y no debe publicarse.
3. Esperar la sincronización de Gradle (descarga dependencias).
4. Conectar un emulador o dispositivo con Android 7.0 (API 24) o superior.
5. Pulsar **Run ▶**.

El APK de depuración ya generado está en:
`app/build/outputs/apk/debug/app-debug.apk`

> Requiere conexión a Internet, porque consume las APIs de prueba de
> `apitesting.interrapidisimo.co`.

---

## 2. Arquitectura por capas (principios SOLID)

La aplicación separa responsabilidades en paquetes. Cada clase tiene una sola
responsabilidad (principio **S**), la UI depende de abstracciones del repositorio
y no de detalles de red/BD (principio **D**), y agregar un nuevo endpoint o
pantalla no obliga a modificar lo existente (principio **O**).

```
com.example.aplicacion_tecnica
├── MainActivity.kt                 Punto de entrada. Solo monta tema + navegación.
│
├── data/                           CAPA DE DATOS
│   ├── model/
│   │   └── Models.kt               Modelos: Usuario, TablaEsquema, Localidad,
│   │                               ResultadoVersion y el envoltorio Resultado.
│   ├── remote/                     Acceso a las APIs Rest
│   │   ├── ClienteHttp.kt          Cliente HTTP genérico (HttpURLConnection).
│   │   └── ApiService.kt           Endpoints + parseo de JSON y XML.
│   ├── local/                      Base de datos SQLite local
│   │   ├── BaseDatosHelper.kt      Crea la BD y las tablas (CREATE TABLE).
│   │   ├── UsuarioDao.kt           Lectura/escritura de la tabla usuario.
│   │   └── EsquemaDao.kt           Lectura/escritura de la tabla de esquema.
│   └── repository/
│       └── AppRepository.kt        Coordina remoto + local. Centraliza try/catch.
│
└── ui/                             CAPA DE PRESENTACIÓN
    ├── AppViewModel.kt             Estado de la UI y acciones (separa lógica/vista).
    ├── NavegacionApp.kt            Navegación entre las pantallas.
    └── screens/
        ├── LoginScreen.kt          Control de versiones + Login.
        ├── HomeScreen.kt           Datos del usuario + botones Tablas/Localidades.
        ├── TablasScreen.kt         Tablas guardadas en SQLite.
        └── LocalidadesScreen.kt    Localidades consumidas de la API.
```

### ¿Por qué `HttpURLConnection` y `SQLiteOpenHelper` en vez de Retrofit/Room?
Para que en la sustentación sea **visible y entendible** cómo funciona cada cosa:
se ve el consumo de la API paso a paso (conexión, headers, body, código de
respuesta) y las sentencias `CREATE TABLE` de SQLite, sin que una librería lo
oculte.

---

## 3. Requisitos de la prueba y dónde se cumplen

### 3.1 Capa de Seguridad

**Control de Versiones**
- Endpoint: `.../ConsultarParametrosFramework/VPStoreAppControl`
- Devuelve un **JSON string** con la versión actual (ej. `"100"`).
- Se compara con `versionCode` del APK (actualmente `100`).
- Mensajes generados (en `AppRepository.verificarVersion()`):
  - local **inferior** → "Debe actualizar la aplicación".
  - local **superior** → "Su versión es superior a la publicada".
  - iguales → "La aplicación está actualizada".
- Se muestra en una tarjeta de la pantalla de Login.

**Login**
- Endpoint: `.../ApiSeguridadPruebas/api/Seguridad/AuthenticaUsuarioApp`
- Se envían los **headers** y el **body** exactos del enunciado
  (`ApiService.autenticar()`).
- Si el código HTTP **≠ 200** → se lanza excepción y se muestra una **alerta**
  con el problema.
- Si el código HTTP **= 200** → se extraen del JSON los campos **Usuario**,
  **Identificacion** y **Nombre** y se **almacenan en la tabla local** `usuario`
  (`UsuarioDao.guardar()`).

### 3.2 Capa de Datos

- **Base de datos SQLite local**: `BaseDatosHelper` crea el archivo
  `aplicacion_tecnica.db` con las tablas `usuario` y `tabla_esquema`.
- Endpoint: `.../SincronizadorDatos/ObtenerEsquema/true` (JSON array).
- Las tablas que devuelve el método se **guardan en la tabla local**
  `tabla_esquema` (`EsquemaDao.guardarTodo()`), almacenando nombre, PK,
  número de campos y la sentencia de creación.

### 3.3 Capa de Presentación — 3 pantallas

1. **Home**: muestra Usuario, Identificación y Nombre, y dos botones:
   **"Tablas"** y **"Localidades"**.
2. **Tablas**: exhibe la información de las tablas obtenidas y guardadas en el
   punto 2 (nombre, PK, número de campos).
3. **Localidades**: consume `.../ParametrosFramework/ObtenerLocalidadesRecogidas`
   (JSON array) y exhibe **AbreviacionCiudad** y **NombreCompleto** de cada registro.

> Se añade una pantalla previa de **Login** porque los datos del usuario solo
> existen después de autenticarse; es el flujo natural del requisito de seguridad.

---

## 4. Manejo de excepciones y errores de API

- Toda llamada de red va dentro de `try/catch` en el **repositorio**.
- `ClienteHttp` lee el código HTTP y, si hay error (≥ 400), lee el cuerpo del
  error para poder mostrar el detalle.
- `ApiService` valida que el código sea **200**; si no, lanza una excepción con
  el código recibido.
- El resultado se devuelve a la UI con la clase sellada `Resultado<T>`
  (`Exito` / `Error`), de modo que la pantalla solo decide qué mensaje mostrar y
  nunca se cae la app por un fallo de red.
- Las llamadas se ejecutan en `Dispatchers.IO` (corrutinas) para no bloquear la
  interfaz.

---

## 5. Detalles técnicos relevantes

- Las APIs responden en **JSON**: la versión como string (`"100"`) y login,
  esquema y localidades como objetos/arreglos. La versión también admite XML.
- El esquema y las localidades exigen los **headers de seguridad**; sin ellos la
  API responde `401`. Por eso `ApiService` los reutiliza en esas llamadas.
- Versiones del entorno: Kotlin 2.2, Jetpack Compose (Material 3),
  Navigation Compose, `minSdk 24`, `targetSdk 37`.

---

## 6. Flujo de la aplicación

```
[Login]  --(verifica versión al abrir)
   |      --(botón Iniciar sesión → guarda usuario en SQLite)
   v
[Home]  (Usuario / Identificación / Nombre)
   |-- botón "Tablas"      --> [Tablas]      (lee SQLite / sincroniza esquema)
   |-- botón "Localidades" --> [Localidades] (consume API y muestra ciudad+nombre)
```
