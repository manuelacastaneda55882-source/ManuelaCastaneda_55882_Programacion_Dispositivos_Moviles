# Análisis de robustez — Holocrón Galáctico

**Manuela Castañeda Valencia · Código 55882**

> Para cada escenario: **(a)** qué esperaba, **(b)** qué pasó realmente (con captura) y **(c)** si hubo un bug y cómo lo corregí.

---

## E1 — Sin internet desde el inicio

**Cómo lo probé:** activé el modo avión antes de abrir la app y entré a Personajes.

**(a) Qué esperaba:** que el Repository atrapara la `UnknownHostException` (es una `IOException`) dentro de `safeCall`, devolviera `Result.failure` y el `PersonajesViewModel` emitiera `PersonajesUiState.Error` con el mensaje *"Sin conexión. Revisa tu internet e inténtalo de nuevo."*. Al quitar el modo avión y pulsar "Reintentar", `reintentar()` vuelve a llamar `cargarPrimeraPagina()` y la lista carga.

**(b) Qué pasó realmente:** _(completar)_

![E1 error](screenshots/e1_sin_internet.png) ![E1 reintentar](screenshots/e1_reintentar.png)

**(c) Bug y corrección:** _(completar o escribir "No hubo bug")_

---

## E2 — Se cae la red al paginar

**Cómo lo probé:** cargué la lista, desactivé la red y pulsé "Cargar más".

**(a) Qué esperaba:** que la lista ya cargada se conservara. `cargarMas()` guarda el estado `Success` anterior y, si falla, hace `estado.copy(cargandoMas = false, errorPaginacion = mensaje)`, así que no pasa a `Error` de pantalla completa. Al final de la lista aparece el mensaje y el botón "Intentar de nuevo".

**(b) Qué pasó realmente:** _(completar)_

![E2](screenshots/e2_error_paginacion.png)

**(c) Bug y corrección:** _(completar)_

---

## E3 — Búsqueda sin resultados

**Cómo lo probé:** busqué `xyz`.

**(a) Qué esperaba:** SWAPI responde `{"count":0,"next":null,"previous":null,"results":[]}`, el Repository devuelve una lista vacía y el ViewModel emite `PersonajesUiState.Empty("xyz")`. La pantalla muestra `EmptyView` con *"Ningún registro del Holocrón coincide con «xyz»"*.

**(b) Qué pasó realmente:** _(completar)_

![E3](screenshots/e3_busqueda_vacia.png)

**(c) Bug y corrección:** _(completar)_

---

## E4 — Recurso inexistente

**Cómo lo probé:** agregué temporalmente en `HomeScreen` un botón que navega a `detalle/17` y lo retiré antes de entregar.

**(a) Qué esperaba:** `api.getPersonaje(17)` lanza `HttpException` con código 404, `safeCall` la convierte en `Result.failure` y la pantalla muestra *"No encontramos ese registro en el Holocrón."* con el botón "Reintentar", sin crash.

**(b) Qué pasó realmente:** _(completar)_

![E4](screenshots/e4_404.png)

**(c) Bug y corrección:** _(completar)_

---

## E5 — Rotación durante la carga

**Cómo lo probé:** abrí un detalle y roté el teléfono mientras se veía el indicador de carga.

**(a) Qué esperaba:** al rotar, el `LaunchedEffect(id)` se ejecuta otra vez y llama `cargar(id)`, pero el `DetalleViewModel` sobrevive y ya tiene guardado `idCargado`, así que ignora la llamada. En Logcat (filtro `Holocron`) debe aparecer **una sola vez** `Detalle {id} en ... ms`.

**(b) Qué pasó realmente:** _(completar)_

![E5](screenshots/e5_logcat_rotacion.png)

**(c) Bug y corrección:** _(completar)_

---

## E6 — Secuencial vs. paralelo

Medí el detalle de **Luke Skywalker (id 1)** 3 veces con cada versión, leyendo en Logcat la línea `Detalle 1 en ... ms`. La versión secuencial fue temporal y la eliminé antes de entregar.

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---|---|
| 1 | | |
| 2 | | |
| 3 | | |
| **Promedio** | | |

**Comparación con la estimación del Tema 5:** estimé ~1800 ms en secuencia y ~600 ms en paralelo. _(completar: ¿se acercó?)_

**Por qué puede no coincidir exactamente:** cada petición no tarda siempre 300 ms; depende de la velocidad del internet, de la carga del servidor de SWAPI y de la distancia al servidor. La primera petición suele tardar más porque hay que abrir la conexión (DNS y TLS), y en paralelo el tiempo total depende de la petición **más lenta** del grupo, no del promedio.

---

## Bonus — Opción B: Planetas

**Qué hice:** agregué la sección **Planetas** con la lista paginada de `planets/` (nombre, clima y población).

- **Datos:** `PlanetaDto` (ya existía para el detalle), nuevo endpoint `getPlanetas(@Query("page"))` en `StarWarsApiService`, modelos `Planeta` y `PaginaPlanetas`, mappers `toPlaneta()` y `toPaginaPlanetas()` y la función `obtenerPlanetas(pagina)` en el Repository, que también usa `safeCall` y devuelve `Result`.
- **UI:** `PlanetasUiState` (`Loading`, `Success`, `Empty`, `Error`), `PlanetasViewModel` con `cargarMas()` y `reintentar()` y su `Factory`, `PlanetasScreen` y un botón "Planetas" en Home.
- **Reutilización:** la pantalla usa los mismos `LoadingView`, `ErrorView`, `EmptyView` y `PiePaginacion` que Personajes.
- **`"unknown"` en la población:** `population` llega como `String` (`"200000"`, `"unknown"`). En el mapper se convierte con `aLongONull()` a `Long?` (se usa `Long` porque hay planetas con más de 2.147 millones de habitantes, que no caben en `Int`). En la UI, `poblacionLegible()` muestra el número con separadores de miles o *"Desconocida"* si es `null`. El clima `"unknown"` se convierte en `null` con `textoONull()` y se muestra como "Desconocido".

![Planetas](screenshots/planetas.png)
