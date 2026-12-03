# 7. Bonus elegido: Opción B — Planetas (+15 puntos)

## Por qué esta opción

Es la que mejor demuestra que la arquitectura funciona: se agregó una sección completa **sin tocar** las pantallas que ya existían, solo agregando piezas nuevas en cada capa y **reutilizando** los componentes de estado.

## Qué se agregó, capa por capa

| Capa | Archivo | Qué se agregó |
|---|---|---|
| Datos | `data/remote/dto/PlanetaDto.kt` | Ya existía (se usa para el planeta natal): `name`, `climate`, `population`, `url` |
| Datos | `data/remote/StarWarsApiService.kt` | `getPlanetas(@Query("page") page)` → `GET planets/?page=N` |
| Datos | `data/model/Planeta.kt` | `Planeta(id, nombre, clima: String?, poblacion: Long?)` y `PaginaPlanetas(planetas, hayMas)` |
| Datos | `data/mapper/StarWarsMappers.kt` | `toPlaneta()` y `toPaginaPlanetas()` |
| Datos | `data/repository/StarWarsRepository.kt` | `obtenerPlanetas(pagina)` con `safeCall` |
| UI | `ui/planetas/PlanetasUiState.kt` | `Loading`, `Success(planetas, hayMas, cargandoMas, errorPaginacion)`, `Empty`, `Error` |
| UI | `ui/planetas/PlanetasViewModel.kt` | `init` carga la página 1, `cargarMas()`, `reintentar()` y su `Factory` |
| UI | `ui/planetas/PlanetasScreen.kt` | Lista con tarjetas: nombre, clima y población |
| UI | `ui/home/HomeScreen.kt` | Botón "Planetas" |
| UI | `ui/navigation/HolocronNavHost.kt` | Ruta `planetas` |

## El manejo de `"unknown"` en la población

Así llega en SWAPI: `"population": "200000"` o `"population": "unknown"`.

1. **Mapper:** `population.aLongONull()` quita comas y convierte a número; si es `"unknown"`, queda `null`.
   Se usa `Long` y no `Int` porque hay planetas con poblaciones gigantes (por ejemplo, 1.000.000.000.000) que no caben en un `Int` (máximo unos 2.147 millones).
2. **UI:** `poblacionLegible()` en `Formatos.kt` muestra `"200.000 habitantes"` o `"Desconocida"` si es `null`.

El clima pasa igual: `"unknown"` → `null` con `textoONull()` → "Desconocido" en pantalla. Además `climaLegible()` traduce al español los climas más comunes ("arid" → "Árido", "temperate" → "Templado").

## Qué decir si el profesor pregunta

> "Agregué Planetas siguiendo las mismas capas: endpoint nuevo en el ApiService, modelo limpio, mapper que convierte `unknown` en `null`, función en el Repository con `safeCall`, y en la UI su propio `UiState` y ViewModel con Factory. La pantalla reutiliza `LoadingView`, `ErrorView`, `EmptyView` y `PiePaginacion`, por eso no tuve que repetir código."
