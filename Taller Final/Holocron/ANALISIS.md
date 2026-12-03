# Análisis de robustez — Holocrón Galáctico

**Manuela Castañeda Valencia · Código 55882**

> Para cada escenario: **(a)** qué esperaba, **(b)** qué pasó realmente (con captura) y **(c)** si hubo un bug y cómo lo corregí.

---

## E1 — Sin internet desde el inicio

**cómo lo probé:** puse el celular en modo avión antes de abrir la app y entré a personajes.

**(a) qué esperaba:** que el repository atrapara la `UnknownHostException` (que es una `IOException`) dentro de `safeCall`, devolviera `Result.failure` y que el `PersonajesViewModel` pasara a `PersonajesUiState.Error` con el mensaje *"Sin conexión. Revisa tu internet e inténtalo de nuevo."*. después, al quitar el modo avión y darle a "Reintentar", `reintentar()` vuelve a llamar `cargarPrimeraPagina()` y la lista carga.

**(b) qué pasó realmente:** pasó lo que esperaba. con el modo avión puesto, en logcat salió `GET people/?page=1` y de una `Fallo de red: UnknownHostException`. en la pantalla de personajes salió el ícono de alerta, el mensaje *"Sin conexión. Revisa tu internet e inténtalo de nuevo."* y el botón "Reintentar", y la app no se cerró. quité el modo avión, le di a "Reintentar", se volvió a hacer `GET people/?page=1` y ya cargó la lista (luke skywalker, c-3po, r2-d2…).

![E1 error](screenshots/e1_sin_internet.png) ![E1 reintentar](screenshots/e1_reintentar.png)

**(c) bug y corrección:** no hubo bug.

---

## E2 — Se cae la red al paginar

**cómo lo probé:** cargué la lista, quité la red y le di a "Cargar más".

**(a) qué esperaba:** que la lista que ya estaba cargada se quedara. `cargarMas()` guarda el estado `Success` anterior y, si falla, hace `estado.copy(cargandoMas = false, errorPaginacion = mensaje)`, entonces no pasa a `Error` de pantalla completa. al final de la lista tiene que salir el mensaje y el botón "Intentar de nuevo".

**(b) qué pasó realmente:** pasó lo que esperaba. con la primera página ya cargada puse el modo avión y le di a "Cargar más". en logcat salió `GET people/?page=2` y `Fallo de red: UnknownHostException`. los 10 personajes que ya estaban **se quedaron** y al final de la lista salió *"Sin conexión. Revisa tu internet e inténtalo de nuevo."* con el botón "Intentar de nuevo", sin el error de pantalla completa. cuando quité el modo avión y le di a "Intentar de nuevo", pidió otra vez la página 2 y los personajes nuevos (han solo, greedo…) se agregaron debajo de los que ya estaban.

![E2](screenshots/e2_error_paginacion.png) ![E2 recuperado](screenshots/e2_recuperado.png)

**(c) bug y corrección:** no hubo bug.

---

## E3 — Búsqueda sin resultados

**cómo lo probé:** busqué `xyz`.

**(a) qué esperaba:** que swapi respondiera `{"count":0,"next":null,"previous":null,"results":[]}`, que el repository devolviera una lista vacía y que el viewmodel pasara a `PersonajesUiState.Empty("xyz")`. en la pantalla tiene que salir `EmptyView` con *"Ningún registro del Holocrón coincide con «xyz»"*.

**(b) qué pasó realmente:** pasó lo que esperaba. en el navegador, `https://swapi.dev/api/people/?search=xyz` respondió `{"count":0,"next":null,"previous":null,"results":[]}` (captura `search_xyz_navegador.png`). en la app, en logcat salió `GET people/?search=xyz` y en la pantalla salió la lupa con el texto *"Ningún registro del Holocrón coincide con «xyz»"*, sin error y sin quedar la pantalla en blanco.

![E3](screenshots/e3_busqueda_vacia.png)

**(c) bug y corrección:** no hubo bug.

---

## E4 — Recurso inexistente

**cómo lo probé:** cambié por un momento en `HolocronNavHost.kt` lo que hace el botón "Planetas" para que me llevara a `detalle/17`, le di al botón y después dejé el código como estaba.

**(a) qué esperaba:** que `api.getPersonaje(17)` lanzara una `HttpException` con código 404, que `safeCall` la convirtiera en `Result.failure` y que en la pantalla saliera *"No encontramos ese registro en el Holocrón."* con el botón "Reintentar", sin que la app se cerrara.

**(b) qué pasó realmente:** pasó lo que esperaba. en el navegador, `https://swapi.dev/api/people/17/` responde `{"detail":"Not found."}` con código 404 (captura `people17_navegador.png`). en la app, en logcat salió `Fallo de red: HttpException` y en la pantalla de detalle salió *"No encontramos ese registro en el Holocrón."* con el botón "Reintentar". la app no se cerró.

![E4](screenshots/e4_404.png)

**(c) bug y corrección:** en la app no hubo bug. lo único que noté es que el log dice "Fallo de red" aunque un 404 no es un problema de red sino que el registro no existe, pero eso es solo el texto del log y no cambia nada de lo que ve el usuario.

---

## E5 — Rotación durante la carga

**cómo lo probé:** abrí el detalle de darth vader (id 4) y giré la pantalla a horizontal mientras estaba cargando. como la carga es muy rápida, usé `adb shell settings put system user_rotation 1` justo después de tocar el personaje para que el giro cayera en plena carga.

**(a) qué esperaba:** que al girar, el `LaunchedEffect(id)` se ejecutara otra vez y llamara `cargar(id)`, pero como el `DetalleViewModel` sobrevive y ya tiene guardado `idCargado`, ignora esa llamada. en logcat (filtro `Holocron`) tiene que salir **una sola vez** `Detalle {id} en ... ms`.

**(b) qué pasó realmente:** pasó lo que esperaba. la pantalla giró a las 20:48:49.367 y la carga terminó a las 20:48:49.935, o sea que el giro fue en medio de la carga. en logcat salió **una sola vez** `Detalle 4 en 705 ms`, entonces el `DetalleViewModel` sobrevivió al giro y no volvió a pedir los datos. el detalle se vio completo en horizontal (202 cm, 136 kg, 41.9BBY).

![E5](screenshots/e5_logcat_rotacion.png) ![E5 horizontal](screenshots/e5_rotacion_detalle.png)

**(c) bug y corrección:** no hubo bug.

---

## E6 — Secuencial vs. paralelo

medí el detalle de **luke skywalker (id 1)** 3 veces con cada versión y leí el tiempo en logcat, en la línea `Detalle 1 en ... ms`. la versión secuencial la puse solo para la prueba y la borré antes de entregar.

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---|---|
| 1 | 702 | 346 |
| 2 | 618 | 380 |
| 3 | 711 | 353 |
| **Promedio** | **677** | **360** |

![E6](screenshots/e6_logcat_tiempos.png)

la versión en paralelo fue **como 1,9 veces más rápida** (677 ms contra 360 ms). en otra ronda que hice antes, la versión en paralelo también dio parecido (338, 397 y 309 ms).

**comparación con la estimación del tema 5:** yo había estimado ~1800 ms en secuencia y ~600 ms en paralelo. la **proporción** se acercó un poco, pero los **tiempos** no, los dos salieron mucho más bajos. la estimación suponía 300 ms por petición: para luke son 6 peticiones (1 personaje + 1 planeta + 4 películas), entonces en secuencia serían 6 × 300 = 1800 ms y en paralelo 2 rondas × 300 = 600 ms, o sea 3 veces más rápido. en la prueba real cada petición se demoró más o menos 113 ms (677 / 6), por eso todo fue más rápido, y el paralelo salió 1,9 veces más rápido y no 3.

**por qué puede no coincidir exactamente:** las peticiones no se demoran siempre 300 ms, eso depende de la velocidad del internet, de qué tan ocupado esté el servidor de swapi y de qué tan lejos esté. la primera petición casi siempre se demora más porque toca abrir la conexión (dns y tls), y en paralelo el tiempo total depende de la petición **más lenta** del grupo, no del promedio.

---

## Bonus — Opción B: Planetas

**qué hice:** agregué la sección **planetas** con la lista paginada de `planets/` (nombre, clima y población).

- **datos:** el `PlanetaDto` (que ya existía para el detalle), un endpoint nuevo `getPlanetas(@Query("page"))` en `StarWarsApiService`, los modelos `Planeta` y `PaginaPlanetas`, los mappers `toPlaneta()` y `toPaginaPlanetas()` y la función `obtenerPlanetas(pagina)` en el repository, que también usa `safeCall` y devuelve `Result`.
- **ui:** `PlanetasUiState` (`Loading`, `Success`, `Empty`, `Error`), `PlanetasViewModel` con `cargarMas()`, `reintentar()` y su `Factory`, la `PlanetasScreen` y un botón "Planetas" en el home.
- **reutilización:** la pantalla usa los mismos `LoadingView`, `ErrorView`, `EmptyView` y `PiePaginacion` que personajes.
- **el `"unknown"` en la población:** `population` llega como `String` (`"200000"`, `"unknown"`). en el mapper lo paso a `Long?` con `aLongONull()` (uso `Long` porque hay planetas con más de 2.147 millones de habitantes y eso no cabe en un `Int`). en la ui, `poblacionLegible()` muestra el número con puntos de miles o *"Desconocida"* si es `null`. el clima `"unknown"` lo paso a `null` con `textoONull()` y se muestra como "Desconocido".

![Planetas](screenshots/planetas.png)
