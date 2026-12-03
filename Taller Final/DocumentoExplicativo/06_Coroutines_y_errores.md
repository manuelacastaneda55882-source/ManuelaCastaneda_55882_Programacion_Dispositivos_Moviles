# 6. Coroutines y manejo de errores

## 6.1 Coroutines en palabras sencillas

Una **coroutine** es una tarea que puede **pausarse** mientras espera algo (como la respuesta de internet) sin congelar la pantalla, y continuar cuando llega.

| Pieza | Dónde está en el código | Qué hace |
|---|---|---|
| `suspend fun` | Todas las funciones del `ApiService` y del Repository | Funciones que pueden pausarse |
| `viewModelScope.launch { }` | En todos los ViewModels | Inicia una tarea ligada al ViewModel. Si el ViewModel se destruye (sales de la pantalla), la tarea se cancela sola |
| `async { }` + `await()` | `obtenerDetalle` en el Repository | Inicia una tarea que **devuelve** algo, y `await()` espera ese resultado |
| `awaitAll()` | `obtenerDetalle` | Espera una lista de `async` a la vez |
| `coroutineScope { }` | `obtenerDetalle` | Agrupa las tareas: espera a todas y, si una falla, cancela las demás |
| `Job` | `trabajoActual` en `PersonajesViewModel` | Referencia a una tarea para poder cancelarla con `cancel()` |

No se usa `withContext(Dispatchers.IO)` porque las funciones `suspend` de Retrofit ya hacen la petición fuera del hilo principal.

---

## 6.2 El detalle en paralelo (`StarWarsRepository.obtenerDetalle`)

```kotlin
suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
    val inicio = System.currentTimeMillis()
    val dto = api.getPersonaje(id)
    coroutineScope {
        val planeta = async { api.getPlaneta(dto.homeworld.idDesdeUrl()) }
        val peliculas = dto.films.map { url -> async { api.getPelicula(url.idDesdeUrl()) } }
        val detalle = dto.toDetalle(
            planeta = planeta.await().name,
            peliculas = peliculas.awaitAll().map { it.title }
        )
        Log.d("Holocron", "Detalle $id en ${System.currentTimeMillis() - inicio} ms")
        detalle
    }
}
```

Paso a paso con Luke (id 1):

1. Pide `people/1/` y **espera** (hace falta, porque de ahí salen las URLs del planeta y las películas).
2. Lanza **al mismo tiempo**: 1 `async` para `planets/1/` y 4 `async` para las películas 1, 2, 3 y 6.
3. `planeta.await()` espera el planeta; `peliculas.awaitAll()` espera las 4 películas.
4. Arma el `DetallePersonaje` con el **nombre** del planeta y los **títulos** (no las URLs).
5. Escribe en Logcat cuánto tardó.

**Estimación** (si cada petición tarda ~300 ms):
- En secuencia: 6 peticiones × 300 = **~1800 ms**.
- En paralelo: 300 (personaje) + 300 (las 5 a la vez) = **~600 ms**.

---

## 6.3 ¿Por qué se relanza `CancellationException`?

Cuando el usuario pulsa "Volver" mientras carga, el ViewModel se destruye y `viewModelScope` cancela sus tareas. La forma en que una coroutine se entera es recibiendo una `CancellationException`.

Si `safeCall` la atrapara como un error normal:
- la coroutine no se detendría bien, y
- se intentaría mostrar un error falso ("Ocurrió un error inesperado") en una pantalla que ya no existe.

Por eso `safeCall` tiene primero `catch (e: CancellationException) { throw e }`.

Ojo: se importa `kotlinx.coroutines.CancellationException`, como dice el enunciado.

---

## 6.4 Tipos de error

| Situación | Excepción | Mensaje que ve el usuario |
|---|---|---|
| Sin internet / modo avión | `UnknownHostException` (es una `IOException`) | "Sin conexión. Revisa tu internet e inténtalo de nuevo." |
| El servidor tarda demasiado | `SocketTimeoutException` (es una `IOException`) | Mismo mensaje de conexión |
| `people/17/` | `HttpException` con código 404 | "No encontramos ese registro en el Holocrón." |
| Error del servidor (500, 503...) | `HttpException` con código 5xx | "El Holocrón no está disponible en este momento. Inténtalo más tarde." |
| Cualquier otro (JSON mal formado, etc.) | Otra `Exception` | "Ocurrió un error inesperado." |

**Camino de un error:** `ApiService` lanza la excepción → `safeCall` la atrapa y devuelve `Result.failure` → el ViewModel usa `fold` y en `onFailure` llama `aMensajeUsuario()` → pone `Error(mensaje)` → la pantalla muestra `ErrorView`.

La app **nunca se cierra** por un error de red, porque todas las llamadas a `api` están dentro de `safeCall`.
