# 8. Preguntas de sustentación (con archivo y línea)

Rutas abreviadas: todo está dentro de `Holocron/app/src/main/java/com/manuelacastaneda/holocron/`.
Si cambias el código, las líneas pueden moverse un poco.

---

## 1. Camino completo de un toque en "Cargar más"

1. **`ui/components/PiePaginacion.kt` línea 43**: el botón `OutlinedButton(onClick = onCargarMas) { Text("Cargar más") }`.
2. Ese `onCargarMas` viene de **`ui/personajes/PersonajesScreen.kt` línea 83**: `onCargarMas = viewModel::cargarMas`. Es el **evento que sube** de la View al ViewModel.
3. **`ui/personajes/PersonajesViewModel.kt` línea 40** `cargarMas()`: revisa que el estado sea `Success`, que `hayMas` sea `true` y que no haya otra carga; pone `cargandoMas = true` y lanza una coroutine con `viewModelScope.launch`.
4. **Línea 48**: llama `repository.obtenerPersonajes(siguientePagina)`.
5. **`data/repository/StarWarsRepository.kt` línea 33**: `obtenerPersonajes` envuelve todo en `safeCall`.
6. **Línea 35**: llama `api.getPersonajes(pagina)`.
7. **`data/remote/StarWarsApiService.kt` línea 14**: Retrofit hace `GET https://swapi.dev/api/people/?page=2`.
8. Llega el JSON → Gson lo convierte en `PageDto<PersonajeDto>`.
9. **`data/mapper/StarWarsMappers.kt` línea 32**: `toPaginaPersonajes()` lo convierte en `PaginaPersonajes` (con ids sacados de la URL y `hayMas = next != null`).
10. De vuelta en `safeCall` → `Result.success(pagina)`.
11. **`PersonajesViewModel.kt` línea 54**: en `onSuccess` concatena `estado.personajes + nuevos` y actualiza `_uiState`. Es el **estado que baja**.
12. **`PersonajesScreen.kt` línea 57**: `collectAsStateWithLifecycle()` detecta el nuevo estado y el `LazyColumn` dibuja los 10 personajes nuevos.

Clases por las que pasa: `PiePaginacion` → `PersonajesScreen` → `PersonajesViewModel` → `StarWarsRepository` → `StarWarsApiService` (Retrofit) → SWAPI → `PersonajeDto`/`PageDto` → `StarWarsMappers` → `PaginaPersonajes` → `PersonajesUiState.Success` → `PersonajesScreen`.

---

## 2. ¿Dónde se convierte `"unknown"` en "Desconocido"? ¿Por qué en dos lugares?

- **Mapper** (`data/mapper/StarWarsMappers.kt` líneas 42 y 43): `mass.aDoubleONull()` y `birthYear.textoONull()` convierten `"unknown"` en **`null`**.
- **UI** (`ui/components/Formatos.kt` líneas 22 y 23): `masaLegible()` convierte `null` en el **texto "Desconocido"**.

**Por qué en dos lugares:** son dos trabajos distintos. El mapper limpia el **dato** (que la app tenga un `Double?` correcto con el que puede calcular o comparar). La UI decide **cómo se muestra** ese dato al usuario. Si el mapper guardara la palabra "Desconocido", el modelo de datos tendría texto de pantalla mezclado (y en español), y si mañana la app se traduce a inglés habría que cambiar la capa de datos. Además, el mismo `null` puede mostrarse distinto según la pantalla ("Desconocido" para el peso, "Desconocida" para la población).

---

## 3. Cambiar SWAPI por el espejo, ¿cuántas líneas?

**Una sola línea**, en **`data/remote/RetrofitClient.kt` línea 7**:

```kotlin
private const val BASE_URL = "https://swapi.py4e.com/api/"
```

Nada más cambia, porque todas las rutas del `ApiService` son relativas (`people/`, `films/`...) y el resto de la app no sabe de dónde vienen los datos.

---

## 4. ¿Qué pasa con las peticiones en paralelo si el usuario pulsa "Volver"?

1. Al pulsar "Volver", la pantalla de detalle sale de la navegación y su `DetalleViewModel` se destruye.
2. `viewModelScope` se cancela, y con él la coroutine que estaba en `repository.obtenerDetalle(id)`.
3. Como todo eso está dentro del `coroutineScope` (**`StarWarsRepository.kt` línea 46**), la cancelación llega a las hijas: las 5 `async` (planeta + 4 películas) se cancelan también. Retrofit corta las peticiones HTTP.
4. La cancelación llega como `CancellationException`, y `safeCall` la **relanza** (**línea 26**), así que no se convierte en un error ni se muestra nada.

Resultado: no queda trabajo "fantasma" gastando datos ni batería. Eso es concurrencia estructurada.

---

## 5. ¿Qué pasa si una de las 4 películas responde con error?

Se muestra **un error**, no un detalle parcial.

Cuando una `async` falla dentro de `coroutineScope`, este **cancela a todas las hermanas** (el planeta y las otras películas) y lanza la excepción hacia afuera. Esa excepción la atrapa `safeCall`, que devuelve `Result.failure`, y el ViewModel muestra `DetalleUiState.Error` con el botón "Reintentar".

`coroutineScope` se comporta así porque sigue la regla de la concurrencia estructurada: **el grupo de tareas tiene éxito solo si todas tienen éxito**. Si quisiera mostrar un detalle parcial, tendría que atrapar el error de cada película por separado (por ejemplo, con `supervisorScope` o con un `try` dentro de cada `async`).

---

## 6. ¿Por qué el `DetalleViewModel` no vuelve a pedir los datos al rotar?

- Al rotar, la `Activity` y los Composables se destruyen y se crean de nuevo, así que **`LaunchedEffect(id)` se ejecuta otra vez** (**`ui/detalle/DetalleScreen.kt` línea 45**) y llama `viewModel.cargar(id)`.
- Pero el **ViewModel sobrevive a la rotación**, y guarda en `idCargado` el id que ya cargó (**`ui/detalle/DetalleViewModel.kt` línea 21**).
- En **la línea 24**, `if (id == idCargado) return` ignora la segunda llamada.

Por eso en Logcat aparece una sola vez `Detalle 1 en ... ms`.

---

## 7. ¿Qué tema de la investigación cambió la forma en que escribiste el código?

Respuesta sugerida (dila con tus palabras):

> "El **Tema 4, modelado de estados**. Antes habría usado variables sueltas como `isLoading` y `error`. Con la `sealed interface` (`ui/personajes/PersonajesUiState.kt`) la pantalla solo puede estar en un estado a la vez, y el `when` de `PersonajesScreen` me obliga a dibujar todos los casos. Además entendí que un error al paginar no debe borrar la lista: por eso `errorPaginacion` está dentro de `Success` y no es un estado `Error` aparte (`PersonajesViewModel.kt` línea 61)."

Otra opción: el **Tema 5** (coroutines), mostrando `async`/`awaitAll` en `StarWarsRepository.kt` líneas 46 a 51 y la tabla del experimento E6.

---

## Preguntas extra que podrían salir

**¿Por qué el `_uiState` es privado?** Para que solo el ViewModel cambie el estado (fuente única de verdad). La pantalla solo puede leer `uiState`.

**¿Dónde se ordenan las películas?** En el Repository, `StarWarsRepository.kt` línea 62: `sortedBy { it.episodio }`.

**¿Por qué el id sale de la URL?** Porque los ids no son consecutivos: `people/17/` da 404. Si usara la posición en la lista, al tocar el personaje 17 de la lista abriría a otro o daría error.

**¿Qué hace la Factory?** Le explica a Android cómo crear un ViewModel que necesita el Repository en el constructor: lo saca de `HolocronApp.container`.

**¿Para qué sirve `trabajoActual` en `PersonajesViewModel`?** Para cancelar la búsqueda anterior si el usuario busca otra cosa antes de que llegue la respuesta; así un resultado viejo no pisa al nuevo.
