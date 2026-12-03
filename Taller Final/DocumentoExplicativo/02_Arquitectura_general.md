# 2. Arquitectura general

## La idea en una frase

La app está dividida en **dos capas**: la **capa de datos** sabe cómo conseguir la información de Star Wars, y la **capa de UI** sabe cómo mostrarla. La UI le pide datos a la capa de datos, pero la capa de datos **nunca** sabe que existe la UI.

```
  Pantalla (Composable)   →  "el usuario tocó Cargar más"
        ↓ evento
  ViewModel               →  guarda el estado de la pantalla
        ↓ pide datos
  Repository              →  única puerta a los datos
        ↓
  ApiService (Retrofit)   →  hace la petición HTTP
        ↓
  https://swapi.dev/api/
```

Y de regreso:

```
  JSON  →  DTO  →  (mapper)  →  modelo limpio  →  Result  →  ViewModel  →  UiState  →  Pantalla
```

## Las carpetas (paquetes)

Todo está en `Holocron/app/src/main/java/com/manuelacastaneda/holocron/`:

| Carpeta | Qué hay | Capa |
|---|---|---|
| `MainActivity.kt` | Arranca la app y pone el tema y la navegación | — |
| `HolocronApp.kt` | Clase `Application`: crea el `AppContainer` una sola vez | — |
| `di/` | `AppContainer`: crea y comparte el Repository | Transversal |
| `data/remote/` | `RetrofitClient` y `StarWarsApiService` (la conexión a internet) | Datos |
| `data/remote/dto/` | Las clases que copian el JSON tal cual (`PersonajeDto`, etc.) | Datos |
| `data/mapper/` | Funciones que convierten DTO → modelo limpio | Datos |
| `data/model/` | Los modelos limpios que usa la app (`Personaje`, `Pelicula`...) | Datos |
| `data/repository/` | `StarWarsRepository` | Datos |
| `ui/home/`, `ui/personajes/`, `ui/detalle/`, `ui/peliculas/`, `ui/planetas/` | Pantalla + ViewModel + UiState de cada sección | UI |
| `ui/components/` | Piezas que se repiten: carga, error, vacío, barra superior, paginación, formatos | UI |
| `ui/navigation/` | `HolocronNavHost`: las rutas entre pantallas | UI |
| `ui/theme/` | Colores (negro + amarillo) | UI |
| `ui/MensajesError.kt` | Traduce errores técnicos a mensajes en español | UI |

## Los conceptos clave, con palabras sencillas

- **MVVM:** *Model* = los datos y el Repository; *View* = las pantallas Composable; *ViewModel* = el "cerebro" de cada pantalla, que guarda lo que se está mostrando.
- **Flujo unidireccional (UDF):** el **estado baja** (del ViewModel a la pantalla) y los **eventos suben** (de la pantalla al ViewModel). La pantalla nunca cambia el estado por su cuenta: llama a una función del ViewModel, como `viewModel.buscar(texto)`.
- **Fuente única de verdad:** el estado de cada pantalla tiene un solo dueño, su ViewModel. Lo guarda en `_uiState` (privado, se puede cambiar) y lo muestra como `uiState` (público, solo lectura).
- **Inyección de dependencias manual:** el ViewModel no crea el Repository, lo **recibe** en el constructor: `PersonajesViewModel(repository)`. Quien se lo entrega es la `Factory`, que lo saca del `AppContainer`.

## Cómo arranca la app

1. Android crea `HolocronApp` (está registrada en el manifest con `android:name=".HolocronApp"`), que crea el `AppContainer`.
2. Se abre `MainActivity`, que pone el tema `HolocronTema` y el `HolocronNavHost`.
3. El NavHost muestra la ruta inicial `home` → `HomeScreen`.
4. Al pulsar "Personajes", se crea `PersonajesViewModel` con su `Factory`; en su `init` pide la página 1.
