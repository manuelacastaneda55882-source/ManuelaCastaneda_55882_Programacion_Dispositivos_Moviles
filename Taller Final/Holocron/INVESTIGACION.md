# Investigación — Holocrón Galáctico

**Manuela Castañeda Valencia · Código 55882**

---

## Tema 1 — Arquitectura recomendada por Google

**1. Capas.** Google recomienda como mínimo dos capas: la **capa de UI**, que muestra los datos en pantalla y recibe lo que hace el usuario (Composables y ViewModels), y la **capa de datos**, que contiene la lógica para obtener y guardar la información (repositorios y fuentes de datos como una API). Hay una tercera capa opcional, la de **dominio**, para lógica de negocio compleja o reutilizada por varios ViewModels; en el Holocrón no la usé porque la lógica es sencilla.

**2. Fuente única de verdad.** Significa que cada dato tiene un solo dueño y solo ese dueño puede modificarlo; los demás lo leen. Así no hay dos copias distintas del mismo dato. En mi app, el estado de cada pantalla tiene como dueño a su `ViewModel` (en un `MutableStateFlow` privado) y la información de Star Wars solo entra por el `StarWarsRepository`.

**3. Mis clases en las capas.**

```
CAPA DE UI
  HomeScreen
  PersonajesScreen  -> PersonajesViewModel -> PersonajesUiState
  DetalleScreen     -> DetalleViewModel    -> DetalleUiState
  PeliculasScreen   -> PeliculasViewModel  -> PeliculasUiState
  PlanetasScreen    -> PlanetasViewModel   -> PlanetasUiState
  EstadosComunes, MensajesError, HolocronNavHost
            |
            v  (suspend fun que devuelven Result<T>)
CAPA DE DATOS
  StarWarsRepository
     |-- StarWarsApiService + RetrofitClient + DTOs
     |-- StarWarsMappers (DTO -> Personaje, DetallePersonaje, Pelicula, Planeta)
            |
            v
     https://swapi.dev/api/

TRANSVERSAL: AppContainer (creado por HolocronApp)
```

**Fuentes:**
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 2 — MVVM y Flujo de Datos Unidireccional

**1. Definiciones en Compose.** El **Model** son los datos y la forma de conseguirlos: en mi app, `StarWarsRepository` y los modelos `Personaje`, `DetallePersonaje`, `Pelicula`. La **View** son las funciones `@Composable` (por ejemplo `PersonajesScreen`): solo dibujan el estado que reciben y avisan cuando el usuario toca algo. El **ViewModel** (por ejemplo `PersonajesViewModel`) guarda el estado de la pantalla, recibe los eventos de la View y le pide datos al Repository.

**2. `StateFlow` y no `MutableStateFlow`.** El ViewModel guarda `_uiState` como `MutableStateFlow` privado y expone `uiState` como `StateFlow`, que es de solo lectura. Así el único que puede cambiar el estado es el ViewModel. Si la View pudiera escribirlo, cualquier Composable podría poner datos incoherentes (por ejemplo una lista sin cargar marcada como `Success`), habría varios lugares cambiando lo mismo y sería muy difícil encontrar quién causó un error. Esto rompería el flujo unidireccional: el estado baja y los eventos suben.

**3. Rotación.** Al rotar el teléfono, Android destruye y vuelve a crear la `Activity`, y con ella todos los Composables y su estado `remember`. El `ViewModel` en cambio está ligado a un `ViewModelStore` que sobrevive a esos cambios de configuración, así que sigue vivo con su `StateFlow`. Cuando la pantalla nueva aparece, vuelve a recoger el estado que ya estaba y lo muestra sin pedir los datos otra vez.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture

---

## Tema 3 — Patrón Repository, DTO y Mapper

**1. Problema que resuelve.** El Repository es la única puerta de entrada a los datos. Los ViewModels no saben si la información viene de SWAPI, de otra API o de una prueba; solo llaman `obtenerPersonajes(pagina)` y reciben un `Result<PaginaPersonajes>`. Si mañana la API cambia a otra con distinto JSON, cambiarían los DTOs, el `ApiService` y los mappers, pero los ViewModels y las pantallas quedarían iguales porque siguen recibiendo los mismos modelos de dominio.

**2. DTO vs. modelo de dominio.** El DTO copia el JSON tal como llega, aunque venga "sucio". Por eso en `PersonajeDto` el campo `mass` es `String`: puede ser `"77"`, `"unknown"` o `"1,358"`. El modelo de dominio es la versión limpia y con tipos correctos que usa la app: en `DetallePersonaje` el campo es `masaKg: Double?`, y queda en `77.0`, `null` o `1358.0`.

**3. Dónde limpiar.** La limpieza ocurre en la capa de datos, en el mapper (`StarWarsMappers.kt`, con `aDoubleONull()`). No se hace en el Composable porque su trabajo es solo dibujar; si cada pantalla limpiara los datos, la misma lógica se repetiría en varios lugares, sería difícil de probar y cualquier cambio en la API obligaría a tocar la UI. La UI solo decide cómo mostrar el `null`: escribe "Desconocido".

**Fuentes:**
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 4 — Modelado de estados de UI

**1. `sealed interface` vs. varios `Boolean`.** Con varios `Boolean` (`isLoading`, `hasError`, `isEmpty`) se pueden formar combinaciones que no tienen sentido, y la pantalla tiene que revisar todas. Con una `sealed interface` la pantalla está en un solo estado a la vez, cada estado lleva solo los datos que necesita (por ejemplo `Error` lleva el `mensaje`) y el `when` del Composable obliga a manejar todos los casos: si agrego uno nuevo y no lo dibujo, el código no compila.

**2. Estados de la lista de personajes.**
1. `Loading`: primera carga o búsqueda en curso.
2. `Success` normal: lista con botón "Cargar más" (`hayMas = true`).
3. `Success` cargando más: lista visible con un indicador pequeño al final (`cargandoMas = true`).
4. `Success` con error de paginación: la lista se conserva y aparece el mensaje (`errorPaginacion != null`).
5. `Success` en la última página o con resultados de búsqueda: sin botón (`hayMas = false`).
6. `Empty(consulta)`: la búsqueda no encontró a nadie.
7. `Error(mensaje)`: falló la carga inicial o la búsqueda; pantalla completa con "Reintentar".

**3. Estado imposible.** Es una combinación de datos que nunca debería pasar, como `isLoading = true` y `hasError = true` al mismo tiempo, o un mensaje de error junto a una lista exitosa. La `sealed interface` lo evita porque el estado solo puede ser una de sus opciones: no se puede ser `Loading` y `Error` a la vez.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer

---

## Tema 5 — Coroutines: concurrencia estructurada y peticiones en paralelo

**1. Concurrencia estructurada.** Cada coroutine nace dentro de un alcance (scope) que la controla: el alcance espera a sus hijas y, si se cancela, cancela a todas. Así ninguna coroutine queda "perdida" trabajando. `viewModelScope` es el alcance del ViewModel: al cerrarse la pantalla, cancela sus coroutines. `coroutineScope { }` crea un sub-alcance que espera a todas sus hijas; si una falla, cancela a las demás. Lo uso en `obtenerDetalle`.

**2. `launch` vs. `async`.** `launch` inicia una tarea que no devuelve resultado ("haz esto"); la uso en los ViewModels para cargar datos y actualizar el estado. `async` inicia una tarea que sí devuelve un resultado (`Deferred`), que se obtiene con `await()`; la uso para pedir el planeta y las películas al mismo tiempo.

**3. Estimación para Luke** (1 personaje + 1 planeta + 4 películas, ~300 ms cada una):
- **En secuencia:** 6 × 300 = **~1800 ms**, porque cada petición espera a que termine la anterior.
- **En paralelo:** primero el personaje (300 ms), porque de él salen las URLs; luego las otras 5 a la vez, que tardan lo que la más lenta (~300 ms). Total **~600 ms**.

**4. Relanzar `CancellationException`.** Es la forma en que una coroutine se entera de que debe detenerse (por ejemplo, el usuario pulsó "Volver"). Si la atrapo y la convierto en `Result.failure`, la coroutine sigue como si nada y además mostraría un error falso. Por eso `safeCall` la vuelve a lanzar.

**Fuentes:**
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

---

## Tema 6 — Manejo de errores en red

**1. `IOException` vs. `HttpException`.** `IOException` ocurre cuando no hay comunicación con el servidor: no hay internet (`UnknownHostException`, porque no puede encontrar `swapi.dev`) o el servidor tarda demasiado (`SocketTimeoutException`). `HttpException` ocurre cuando sí hubo respuesta, pero con un código de error (404, 500...). Retrofit la lanza en las funciones `suspend` cuando el código no es 2xx. Al pedir `people/17/` ocurre una `HttpException` con código **404**. Sin internet ocurre una `IOException`.

**2. Ventaja de `Result<T>`.** El Repository atrapa las excepciones en un solo lugar (`safeCall`) y devuelve un valor que siempre hay que revisar: éxito o fallo. El ViewModel no necesita `try/catch`, usa `fold(onSuccess, onFailure)` y no se le puede olvidar el caso de error. Además, ninguna excepción llega a cerrar la app.

**3. Mensajes para el usuario** (implementados en `ui/MensajesError.kt`):
- Sin internet: *"Sin conexión. Revisa tu internet e inténtalo de nuevo."*
- Recurso no encontrado (404): *"No encontramos ese registro en el Holocrón."*
- Error del servidor (5xx): *"El Holocrón no está disponible en este momento. Inténtalo más tarde."*

**Fuentes:**
- https://square.github.io/retrofit/
- https://developer.android.com/topic/architecture/data-layer
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
