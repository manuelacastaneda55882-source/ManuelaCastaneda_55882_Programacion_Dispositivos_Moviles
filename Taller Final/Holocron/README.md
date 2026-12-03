# Holocrón Galáctico

**Estudiante:** Manuela Castañeda Valencia · **Código:** 55882
**Curso:** Programación para Dispositivos Móviles — Universidad de Caldas

App Android hecha en **Kotlin + Jetpack Compose + MVVM** que consulta la API pública **SWAPI** y muestra personajes, películas y planetas del universo Star Wars. Los datos viven solo en memoria (en los `ViewModel`), no se usa Room ni ninguna otra persistencia.

## API usada

- **SWAPI oficial:** `https://swapi.dev/api/` (no fue necesario usar el espejo).
- Si algún día `swapi.dev` falla, se cambia una sola línea: `BASE_URL` en `data/remote/RetrofitClient.kt` por `https://swapi.py4e.com/api/`.

## Pantallas

| Pantalla | Qué muestra | Captura |
|---|---|---|
| Home | Título y botones Personajes, Películas y Planetas | `screenshots/home.png` |
| Personajes | Nombre y género, búsqueda, botón "Cargar más" | `screenshots/personajes.png` |
| Detalle | Altura, peso, año de nacimiento, género, planeta natal y películas | `screenshots/detalle.png` |
| Películas | Episodio, título, director y fecha, ordenadas del 1 al 6 | `screenshots/peliculas.png` |
| Planetas (bonus) | Nombre, clima y población, paginada | `screenshots/planetas.png` |

## Tecnologías

- Kotlin, Jetpack Compose, Material 3 (tema oscuro con acentos amarillos)
- ViewModel + `StateFlow` + `sealed interface` para los estados
- Retrofit 2.11.0 + Gson
- Coroutines (`viewModelScope`, `async`, `awaitAll`, `coroutineScope`)
- Navigation Compose (se pasa solo el id: `detalle/{id}`)
- Inyección de dependencias manual (`AppContainer` en `HolocronApp`)
- minSdk 26, compileSdk 37

> Las versiones de `lifecycle` (2.9.4), `navigation-compose` (2.9.5) y `coroutines` (1.10.2) son más nuevas que las del enunciado porque el Android Studio instalado usa AGP 9.4.1 y compileSdk 37, que no son compatibles con las de 2023. Todas las `androidx.lifecycle` usan la misma versión.

## Contrato de la API

Datos observados directamente contra `https://swapi.dev/api/` el 2 de diciembre de 2026.

### 1. Campos de `people` que usa la app

| Campo JSON | Tipo en el JSON (ejemplos reales) | Campo en el modelo de dominio | Tipo en el dominio |
|---|---|---|---|
| `name` | String (`"Luke Skywalker"`) | `nombre` | `String` |
| `height` | String (`"172"`, `"unknown"`) | `alturaCm` | `Int?` |
| `mass` | String (`"77"`, `"unknown"`, `"1,358"`) | `masaKg` | `Double?` |
| `birth_year` | String (`"19BBY"`, `"unknown"`) | `anioNacimiento` | `String?` |
| `gender` | String (`"male"`, `"female"`, `"n/a"`, `"hermaphrodite"`) | `genero` | `String` |
| `homeworld` | String con URL (`"https://swapi.dev/api/planets/1/"`) | `planetaNatal` | `String` (nombre del planeta, no la URL) |
| `films` | Lista de String con URLs | `peliculas` | `List<String>` (títulos, no URLs) |
| `url` | String con URL (`"https://swapi.dev/api/people/1/"`) | `id` | `Int` (sacado de la URL) |

Casos reales observados: Wilhuff Tarkin (`people/12/`) tiene `"mass":"unknown"` y Jabba Desilijic Tiure (`people/16/`) tiene `"mass":"1,358"`.

### 2. Paginación: `people/?page=9`

Respuesta observada: `"count":82`, `"next":null`, `"previous":"https://swapi.dev/api/people/?page=8"` y solo 2 resultados (Sly Moore y Tion Medon).
Que `next` sea `null` significa que **es la última página**. La app guarda `hayMas = next != null`, y cuando es `false` desaparece el botón "Cargar más".

### 3. `people/17/`

Respondió **HTTP 404** con el cuerpo `{"detail":"Not found."}`. Conclusión: los ids **no son consecutivos** (existe el 16 y el 18, pero no el 17; y la página 9 termina en el id 83 aunque solo hay 82 personajes). Por eso el id siempre se saca de la `url` del personaje y nunca de su posición en la lista.

### 4. Orden de `films/`

Llegan en orden de estreno, no de episodio: **4, 5, 6, 1, 2, 3** (A New Hope, The Empire Strikes Back, Return of the Jedi, The Phantom Menace, Attack of the Clones, Revenge of the Sith). La app las muestra **ordenadas por episodio, del 1 al 6**; el orden lo hace el `StarWarsRepository` con `sortedBy { it.episodio }`.

### Búsquedas observadas

- `people/?search=sky` → 3 resultados: Luke Skywalker, Anakin Skywalker, Shmi Skywalker.
- `people/?search=xyz` → `{"count":0,"next":null,"previous":null,"results":[]}`.

**Evidencia:** `screenshots/people17_navegador.png` y `screenshots/search_xyz_navegador.png`.

## Cómo ejecutar

1. Abrir la carpeta `Holocron` en Android Studio (o compilar desde la terminal con `gradlew assembleDebug`).
2. Ejecutar en un emulador o celular con Android 8.0 o superior y con internet.

## Bonus elegido

**Opción B — Planetas:** lista paginada de `planets/` con nombre, clima y población, con su propio `PlanetasUiState`, `PlanetasViewModel`, botón en Home y reutilizando `LoadingView`, `ErrorView`, `EmptyView` y `PiePaginacion`. La población `"unknown"` se convierte en `null` en el mapper y se muestra como "Desconocida". Detalles en `ANALISIS.md`.
