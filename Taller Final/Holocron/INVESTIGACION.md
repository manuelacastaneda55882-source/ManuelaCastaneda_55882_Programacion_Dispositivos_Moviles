# Investigación — Holocrón Galáctico

**Manuela Castañeda Valencia · Código 55882**

---

## Tema 1 — Arquitectura recomendada por Google

**1. capas.** google recomienda mínimo dos capas. la capa de ui, que es la que muestra las cosas en pantalla y recibe lo que hace el usuario (los composables y los viewmodels), y la capa de datos, que es donde está la lógica para traer y guardar la información (el repository y la api). también existe una capa de dominio, pero es opcional y sirve cuando hay lógica de negocio complicada o que se repite en varios viewmodels. en el holocrón no la puse porque la lógica es sencilla y no hacía falta.

**2. fuente única de verdad.** quiere decir que cada dato tiene un solo dueño y solo ese dueño lo puede cambiar, los demás solo lo leen. así no quedan dos copias distintas del mismo dato. en mi app el estado de cada pantalla le pertenece a su `ViewModel` (en un `MutableStateFlow` privado) y la información de star wars solo entra por el `StarWarsRepository`.

**3. mis clases en las capas.**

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

**1. definiciones en compose.** el model son los datos y la forma de conseguirlos, en mi caso el `StarWarsRepository` y los modelos `Personaje`, `DetallePersonaje` y `Pelicula`. la view son las funciones `@Composable`, por ejemplo `PersonajesScreen`, que solo dibujan el estado que les llega y avisan cuando el usuario toca algo. el viewmodel, por ejemplo `PersonajesViewModel`, guarda el estado de la pantalla, recibe los eventos de la view y le pide los datos al repository.

**2. `StateFlow` y no `MutableStateFlow`.** el viewmodel tiene `_uiState` como `MutableStateFlow` privado y hacia afuera muestra `uiState` como `StateFlow`, que es de solo lectura. así el único que puede cambiar el estado es el viewmodel. si la view pudiera escribirlo, cualquier composable podría poner datos que no tienen sentido (por ejemplo marcar como `Success` una lista que no ha cargado), habría muchos lugares cambiando lo mismo y sería muy difícil saber quién causó un error. eso rompe el flujo unidireccional, donde el estado baja y los eventos suben.

**3. rotación.** cuando uno gira el celular, android destruye y vuelve a crear la `Activity`, y con ella todos los composables y lo que tengan en `remember`. el `ViewModel` no se destruye porque está guardado en un `ViewModelStore` que sobrevive a esos cambios, entonces sigue vivo con su `StateFlow`. cuando aparece la pantalla nueva, vuelve a leer el estado que ya estaba y lo muestra sin pedir los datos otra vez.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture

---

## Tema 3 — Patrón Repository, DTO y Mapper

**1. problema que resuelve.** el repository es la única puerta para llegar a los datos. los viewmodels no saben si la información viene de swapi, de otra api o de una prueba, solo llaman `obtenerPersonajes(pagina)` y reciben un `Result<PaginaPersonajes>`. si mañana cambiamos a otra api con un json distinto, habría que cambiar los dtos, el `ApiService` y los mappers, pero los viewmodels y las pantallas quedan igual porque siguen recibiendo los mismos modelos.

**2. dto vs. modelo de dominio.** el dto es una copia del json tal como llega, aunque venga "sucio". por eso en `PersonajeDto` el campo `mass` es `String`, porque puede llegar `"77"`, `"unknown"` o `"1,358"`. el modelo de dominio es la versión ya limpia y con el tipo correcto que usa la app: en `DetallePersonaje` el campo es `masaKg: Double?` y queda como `77.0`, `null` o `1358.0`.

**3. dónde limpiar.** la limpieza se hace en la capa de datos, en el mapper (`StarWarsMappers.kt`, con `aDoubleONull()`). no se hace en el composable porque su trabajo es solo dibujar. si cada pantalla limpiara los datos, la misma lógica quedaría repetida en varios lados, sería difícil de probar y cualquier cambio en la api obligaría a tocar la ui. la ui solo decide cómo mostrar el `null`, y ahí escribe "Desconocido".

**Fuentes:**
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 4 — Modelado de estados de UI

**1. `sealed interface` vs. varios `Boolean`.** con varios `Boolean` (`isLoading`, `hasError`, `isEmpty`) se pueden armar combinaciones que no tienen sentido y la pantalla tiene que revisarlas todas. con una `sealed interface` la pantalla solo puede estar en un estado a la vez, cada estado lleva únicamente los datos que necesita (por ejemplo `Error` lleva el `mensaje`) y el `when` del composable obliga a manejar todos los casos. si agrego un estado nuevo y no lo dibujo, el código no compila.

**2. estados de la lista de personajes.**
1. `Loading`: primera carga o búsqueda en curso.
2. `Success` normal: la lista con el botón "Cargar más" (`hayMas = true`).
3. `Success` cargando más: la lista se ve y abajo sale un indicador pequeño (`cargandoMas = true`).
4. `Success` con error al paginar: la lista se queda y abajo sale el mensaje (`errorPaginacion != null`).
5. `Success` en la última página o con resultados de búsqueda: sin botón (`hayMas = false`).
6. `Empty(consulta)`: la búsqueda no encontró a nadie.
7. `Error(mensaje)`: falló la primera carga o la búsqueda, sale en toda la pantalla con "Reintentar".

**3. estado imposible.** es una combinación que nunca debería pasar, como `isLoading = true` y `hasError = true` al mismo tiempo, o un mensaje de error encima de una lista que cargó bien. la `sealed interface` lo evita porque el estado solo puede ser una de sus opciones, no puede ser `Loading` y `Error` a la vez.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer

---

## Tema 5 — Coroutines: concurrencia estructurada y peticiones en paralelo

**1. concurrencia estructurada.** cada coroutine nace dentro de un alcance (scope) que la controla. el alcance espera a sus hijas y, si se cancela, las cancela a todas, así ninguna se queda "perdida" trabajando. `viewModelScope` es el alcance del viewmodel y cuando la pantalla se cierra cancela sus coroutines. `coroutineScope { }` crea un sub-alcance que espera a todas sus hijas y, si una falla, cancela las demás. lo uso en `obtenerDetalle`.

**2. `launch` vs. `async`.** `launch` empieza una tarea que no devuelve nada. la uso en los viewmodels para cargar datos y actualizar el estado. `async` empieza una tarea que sí devuelve algo (un `Deferred`) y el resultado se saca con `await()`. la uso para pedir el planeta y las películas al mismo tiempo.

**3. estimación para luke** (1 personaje + 1 planeta + 4 películas, más o menos 300 ms cada una):
- **en secuencia:** 6 × 300 = **~1800 ms**, porque cada petición espera a que termine la anterior.
- **en paralelo:** primero va el personaje (300 ms), porque de ahí salen las urls. después las otras 5 van al mismo tiempo y tardan lo que tarde la más lenta (~300 ms). en total **~600 ms**.

**4. relanzar `CancellationException`.** es la forma en que una coroutine se entera de que tiene que parar, por ejemplo cuando el usuario pulsa "Volver". si la atrapo y la convierto en `Result.failure`, la coroutine sigue como si nada y mostraría un error falso. por eso `safeCall` la vuelve a lanzar.

**Fuentes:**
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

---

## Tema 6 — Manejo de errores en red

**1. `IOException` vs. `HttpException`.** la `IOException` pasa cuando no hay comunicación con el servidor, por ejemplo cuando no hay internet (`UnknownHostException`, porque no encuentra `swapi.dev`) o cuando el servidor se demora demasiado (`SocketTimeoutException`). la `HttpException` pasa cuando el servidor sí respondió pero con un código de error (404, 500...). retrofit la lanza en las funciones `suspend` cuando el código no es 2xx. si pido `people/17/` sale una `HttpException` con código **404**, y si no hay internet sale una `IOException`.

**2. ventaja de `Result<T>`.** el repository atrapa las excepciones en un solo lugar (`safeCall`) y devuelve un valor que siempre toca revisar: éxito o fallo. el viewmodel no necesita `try/catch`, usa `fold(onSuccess, onFailure)` y no se le puede olvidar el caso de error. además ninguna excepción llega a cerrar la app.

**3. mensajes para el usuario** (están en `ui/MensajesError.kt`):
- sin internet: *"Sin conexión. Revisa tu internet e inténtalo de nuevo."*
- no se encontró el registro (404): *"No encontramos ese registro en el Holocrón."*
- error del servidor (5xx): *"El Holocrón no está disponible en este momento. Inténtalo más tarde."*

**Fuentes:**
- https://square.github.io/retrofit/
- https://developer.android.com/topic/architecture/data-layer
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
