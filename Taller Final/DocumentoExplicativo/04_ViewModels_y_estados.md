# 4. ViewModels y estados de UI

## 4.1 ¿Qué es un UiState?

Es una `sealed interface` que lista **todo lo que la pantalla puede mostrar**. La pantalla solo puede estar en **un** estado a la vez.

```kotlin
sealed interface PersonajesUiState {
    data object Loading : PersonajesUiState
    data class Success(
        val personajes: List<Personaje>,
        val hayMas: Boolean,
        val cargandoMas: Boolean = false,
        val errorPaginacion: String? = null
    ) : PersonajesUiState
    data class Empty(val consulta: String) : PersonajesUiState
    data class Error(val mensaje: String) : PersonajesUiState
}
```

- `data object`: estado sin datos (solo "cargando").
- `data class`: estado que lleva datos (la lista, el mensaje...).
- `sealed`: no se pueden crear más estados por fuera de este archivo, así que el `when` de la pantalla sabe que estos son **todos**.

Estados de cada pantalla:

| Pantalla | Estados |
|---|---|
| Personajes | `Loading`, `Success(personajes, hayMas, cargandoMas, errorPaginacion)`, `Empty(consulta)`, `Error(mensaje)` |
| Detalle | `Loading`, `Success(detalle)`, `Error(mensaje)` |
| Películas | `Loading`, `Success(peliculas)`, `Error(mensaje)` |
| Planetas (bonus) | `Loading`, `Success(planetas, hayMas, cargandoMas, errorPaginacion)`, `Empty`, `Error(mensaje)` |

---

## 4.2 Lo común a todos los ViewModels

```kotlin
private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()
```

- `_uiState` es **privado** y se puede modificar → solo el ViewModel lo cambia.
- `uiState` es **público** y de **solo lectura** → la pantalla solo lo observa.
- Si se expusiera el `MutableStateFlow`, el profesor quita 5 puntos.

Cada ViewModel tiene una `Factory` en su `companion object`:

```kotlin
val Factory: ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
        PersonajesViewModel(app.container.repository)
    }
}
```

Como el ViewModel pide el Repository en su constructor, Android no sabe crearlo solo. La Factory le explica cómo: saca la `HolocronApp`, toma su `container` y le pasa el `repository`.

Para convertir el `Result` en un estado se usa `fold`:

```kotlin
_uiState.value = repository.obtenerPeliculas().fold(
    onSuccess = { PeliculasUiState.Success(it) },
    onFailure = { PeliculasUiState.Error(it.aMensajeUsuario()) }
)
```

`fold` es como un "si salió bien haz esto, si salió mal haz esto otro".

---

## 4.3 PersonajesViewModel

Variables internas:

| Variable | Para qué |
|---|---|
| `paginaActual` | Qué página fue la última que se cargó |
| `ultimaConsulta` | Qué se buscó por última vez (vacío = lista normal). Sirve para `reintentar()` |
| `trabajoActual` | La coroutine en curso. Si el usuario busca otra cosa, se cancela la anterior para que no llegue tarde y pise el resultado nuevo |

Funciones:

**`init`** → llama `cargarPrimeraPagina()`: pone `Loading`, pide la página 1 y pone `Success` o `Error`.

**`cargarMas()`**
1. Si el estado **no** es `Success`, o `hayMas` es `false`, o ya está `cargandoMas` → no hace nada (así no se duplican cargas si tocas el botón muy rápido).
2. Pone `cargandoMas = true` (aparece el circulito pequeño).
3. Pide `paginaActual + 1`.
4. Si sale bien: **concatena** la lista vieja + los nuevos (filtrando ids repetidos por seguridad), sube `paginaActual` y actualiza `hayMas`.
5. Si sale mal: **conserva la lista** y llena `errorPaginacion`. No pasa a `Error` de pantalla completa.

**`buscar(texto)`**
1. Quita espacios con `trim()` y guarda la consulta en `ultimaConsulta`.
2. Si quedó vacío → vuelve a la lista normal desde la página 1.
3. Si no → `Loading`, busca en el servidor y pone `Empty(consulta)` si la lista llegó vacía o `Success(hayMas = false)` si hay resultados.

**`reintentar()`** → si la última operación fue la lista, la recarga; si fue una búsqueda, repite la búsqueda.

---

## 4.4 DetalleViewModel (sin peticiones duplicadas)

```kotlin
private var idCargado: Int? = null

fun cargar(id: Int) {
    if (id == idCargado) return
    idCargado = id
    pedirDetalle(id)
}

fun reintentar() {
    idCargado?.let { pedirDetalle(it) }
}
```

**El problema:** la pantalla llama `cargar(id)` desde un `LaunchedEffect(id)`. Al rotar el celular, la pantalla se vuelve a crear y el `LaunchedEffect` se ejecuta **otra vez**.

**La solución:** el ViewModel **sobrevive** a la rotación y recuerda `idCargado`. La segunda llamada con el mismo id se ignora con `return`. Así en Logcat aparece una sola vez `Detalle 1 en ... ms`.

`reintentar()` sí fuerza la recarga, porque llama directo a `pedirDetalle` sin revisar `idCargado`.

---

## 4.5 PeliculasViewModel

Carga las películas en el `init` y tiene `reintentar()`. **No ordena nada**: el orden por episodio ya lo hizo el Repository. Ni el ViewModel ni la pantalla reordenan.

---

## 4.6 Traducir errores: `ui/MensajesError.kt`

```kotlin
fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    is HttpException -> when {
        code() == 404 -> "No encontramos ese registro en el Holocrón."
        code() >= 500 -> "El Holocrón no está disponible en este momento. Inténtalo más tarde."
        else -> "No pudimos obtener la información. Inténtalo de nuevo."
    }
    else -> "Ocurrió un error inesperado."
}
```

Está en la capa de **UI** (no en `data/`) porque decidir qué texto ve el usuario es trabajo de la presentación.
