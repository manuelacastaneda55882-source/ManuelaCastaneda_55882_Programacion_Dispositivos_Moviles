# 3. Capa de datos

Carpeta: `Holocron/app/src/main/java/com/manuelacastaneda/holocron/data/`

Regla de esta capa: **no conoce nada de pantallas**. No importa nada de `ui/`, no usa Compose ni `Context`.

---

## 3.1 DTOs (`data/remote/dto/`)

Un DTO es una clase que **copia exactamente** el JSON de la API. Si el JSON trae un número como texto (`"172"`), el DTO lo declara como `String`.

```kotlin
data class PersonajeDto(
    val name: String,
    val height: String,
    val mass: String,
    @SerializedName("birth_year") val birthYear: String,
    ...
)
```

- `@SerializedName("birth_year")`: en el JSON el campo se llama `birth_year` (con guion bajo), pero en Kotlin lo llamamos `birthYear`. Esta anotación le dice a Gson cuál es cuál.
- `PageDto<T>`: todas las listas de SWAPI tienen `count`, `next`, `previous` y `results`. La `<T>` permite reutilizarla: `PageDto<PersonajeDto>`, `PageDto<PeliculaDto>`, `PageDto<PlanetaDto>`.
- En `PeliculaDto`, `episode_id` sí llega como número, por eso es `Int`.

Los nombres de los DTO quedan en inglés porque **tienen que ser iguales al JSON**.

---

## 3.2 ApiService y RetrofitClient (`data/remote/`)

`StarWarsApiService` es una **interfaz**: solo declara qué peticiones existen. Retrofit escribe el código por dentro.

| Función | Petición real |
|---|---|
| `getPersonajes(page = 2)` | `GET people/?page=2` |
| `buscarPersonajes(texto = "sky")` | `GET people/?search=sky` |
| `getPersonaje(id = 1)` | `GET people/1/` |
| `getPlaneta(id = 1)` | `GET planets/1/` |
| `getPlanetas(page = 1)` | `GET planets/?page=1` (bonus) |
| `getPeliculas()` | `GET films/` |
| `getPelicula(id = 1)` | `GET films/1/` |

- `@Query("page")` agrega `?page=...` a la URL.
- `@Path("id")` reemplaza `{id}` dentro de la ruta.
- Todas son `suspend`: pueden esperar la respuesta sin congelar la pantalla.

`RetrofitClient` es un `object` (existe una sola vez en toda la app). Ahí está `BASE_URL = "https://swapi.dev/api/"` (tiene que terminar en `/`). El `by lazy` hace que Retrofit se construya solo la primera vez que se usa.

**Para cambiar al espejo** solo se cambia esa línea por `https://swapi.py4e.com/api/`.

---

## 3.3 Modelos de dominio (`data/model/`)

Son las clases **limpias** que usa la app. Ya no hay textos "sucios":

| Modelo | Campos |
|---|---|
| `Personaje` | `id`, `nombre`, `genero` |
| `PaginaPersonajes` | `personajes`, `hayMas` |
| `DetallePersonaje` | `id`, `nombre`, `alturaCm: Int?`, `masaKg: Double?`, `anioNacimiento: String?`, `genero`, `planetaNatal`, `peliculas` |
| `Pelicula` | `id`, `episodio`, `titulo`, `director`, `fechaEstreno` |
| `Planeta` / `PaginaPlanetas` | `id`, `nombre`, `clima: String?`, `poblacion: Long?` (bonus) |

El `?` significa "puede ser `null`", o sea, **"no se sabe"**.

Diferencia con el enunciado: `anioNacimiento` es `String?` en vez de `String`, para que `"unknown"` se convierta en `null` igual que la masa y la altura (así toda la limpieza queda en un solo lugar).

---

## 3.4 Mappers (`data/mapper/StarWarsMappers.kt`)

Funciones que convierten DTO → modelo limpio. Aquí se limpian los datos.

| Función | Qué hace | Ejemplo |
|---|---|---|
| `idDesdeUrl()` | Quita la `/` final y toma lo que hay después de la última `/` | `".../people/1/"` → `1` |
| `aDoubleONull()` | Quita las comas y convierte a número; si no puede, `null` | `"1,358"` → `1358.0`, `"unknown"` → `null` |
| `aLongONull()` | Igual pero para números enteros grandes (población) | `"200000"` → `200000` |
| `textoONull()` | Si el texto es `"unknown"` o `"n/a"`, devuelve `null` | `"unknown"` → `null`, `"19BBY"` → `"19BBY"` |
| `toPersonaje()` | `PersonajeDto` → `Personaje` | |
| `toPaginaPersonajes()` | `PageDto` → `PaginaPersonajes`, con `hayMas = next != null` | |
| `toDetalle(planeta, peliculas)` | Arma el detalle con el nombre del planeta y los títulos | |
| `toPelicula()`, `toPlaneta()`, `toPaginaPlanetas()` | Las demás conversiones | |

La altura usa `aDoubleONull()?.roundToInt()`: así, si algún personaje tuviera una altura con decimales, no fallaría.

Las pruebas de estas funciones están en `Holocron/app/src/test/java/com/manuelacastaneda/holocron/StarWarsMappersTest.kt` (es el Checkpoint 3.4).

---

## 3.5 Repository (`data/repository/StarWarsRepository.kt`)

Es la **única** clase que habla con el `ApiService`. Todas sus funciones son `suspend` y devuelven `Result<T>` (éxito o fallo, nunca lanzan la excepción hacia afuera).

### `safeCall`

```kotlin
private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e("Holocron", "Fallo de red: ...", e)
        Result.failure(e)
    }
```

- Ejecuta el bloque. Si sale bien → `Result.success(dato)`.
- Si fue una **cancelación** → la vuelve a lanzar (ver archivo 06).
- Cualquier otro error (sin internet, 404...) → `Result.failure(error)`. Así la app **nunca se cierra** por un error de red.

### Funciones públicas

| Función | Qué hace |
|---|---|
| `obtenerPersonajes(pagina)` | Pide una página y la convierte en `PaginaPersonajes` |
| `buscarPersonajes(texto)` | Busca en el servidor y devuelve una lista (puede estar vacía) |
| `obtenerDetalle(id)` | Pide el personaje y luego **en paralelo** el planeta y las películas (ver archivo 06) |
| `obtenerPeliculas()` | Pide las películas y las **ordena por episodio** con `sortedBy { it.episodio }` |
| `obtenerPlanetas(pagina)` | Bonus: lista paginada de planetas |

Los `Log.d("Holocron", ...)` escriben en Logcat; sirven para los experimentos E5 y E6.

---

## 3.6 AppContainer y HolocronApp

```kotlin
class AppContainer {
    val repository: StarWarsRepository by lazy { StarWarsRepository(RetrofitClient.api) }
}

class HolocronApp : Application() {
    val container = AppContainer()
}
```

- `HolocronApp` se crea **una sola vez** cuando arranca la app (está registrada en el manifest).
- Su `container` crea **un solo** Repository para toda la app.
- Los ViewModels lo obtienen en su `Factory` con `app.container.repository`.

Eso es **inyección de dependencias manual**: nadie crea sus propias dependencias, se las entregan.
