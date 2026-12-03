# 5. Pantallas y navegación

## 5.1 Regla de las pantallas

Un Composable **solo dibuja** el estado y **avisa** al ViewModel cuando el usuario hace algo. No llama a Retrofit, no llama al Repository, no ordena datos y no usa `try/catch` de red. Si lo hiciera, el profesor pone 0 en "Capa de datos".

Patrón que siguen todas las pantallas:

```kotlin
val estado by viewModel.uiState.collectAsStateWithLifecycle()

when (val actual = estado) {
    Loading  -> LoadingView()
    is Error -> ErrorView(actual.mensaje, viewModel::reintentar)
    is Empty -> EmptyView("...")
    is Success -> ...dibujar la lista...
}
```

- `collectAsStateWithLifecycle()`: escucha el `StateFlow`. Cada vez que el ViewModel cambia el estado, la pantalla se redibuja sola. Deja de escuchar cuando la app está en segundo plano (ahorra batería).
- `viewModel::reintentar`: pasa la función del ViewModel como acción del botón.

---

## 5.2 Componentes reutilizables (`ui/components/`)

| Archivo | Qué tiene |
|---|---|
| `EstadosComunes.kt` | `LoadingView()` (circulito de carga centrado), `ErrorView(mensaje, onReintentar)` (ícono de advertencia, mensaje y botón "Reintentar"), `EmptyView(mensaje)` (ícono de lupa y texto). Cada uno tiene su `@Preview` para verlo en el panel de vista previa de Android Studio |
| `BarraSuperior.kt` | La barra de arriba con el título y el botón "Volver" (flecha + texto) |
| `PiePaginacion.kt` | Lo que va al final de las listas: botón "Cargar más", o circulito si está cargando, o mensaje de error con "Intentar de nuevo". Si ya no hay más páginas, no muestra nada |
| `Formatos.kt` | Convierte datos en textos bonitos: `alturaLegible` ("172 cm" o "Desconocido"), `masaLegible` ("1.358 kg"), `generoLegible` ("male" → "Masculino"), `fechaLegible` ("1977-05-25" → "25 de mayo de 1977"), `poblacionLegible`, `climaLegible` |

Aquí es donde `null` se convierte en **"Desconocido"**. El mapper convierte `"unknown"` → `null` (dato), y la UI convierte `null` → `"Desconocido"` (texto para mostrar).

---

## 5.3 Pantalla por pantalla

### HomeScreen (`ui/home/`)
Ícono de estrella, el título "Holocrón Galáctico" y tres botones: **Personajes**, **Películas** y **Planetas** (bonus). Recibe tres funciones (`onPersonajes`, `onPeliculas`, `onPlanetas`) que le pasa el NavHost. No tiene ViewModel porque no consume red.

### PersonajesScreen (`ui/personajes/`)
- Arriba: `BarraBusqueda` con un `OutlinedTextField` y el botón **Buscar**. También se puede buscar con la tecla de búsqueda del teclado. La "X" limpia el texto y vuelve a la lista completa.
- El texto escrito vive en `rememberSaveable` (es estado del cuadro de texto, sobrevive a la rotación), pero **la búsqueda la hace el ViewModel** con `viewModel.buscar(texto)`.
- La lista es un `LazyColumn` con `items(personajes, key = { it.id })`. La `key` usa el id real para que Compose no confunda filas.
- Cada fila (`FilaPersonaje`) muestra nombre y género; al tocarla llama `onPersonajeClick(personaje.id)`.
- Al final de la lista va `PiePaginacion`.

### DetalleScreen (`ui/detalle/`)
- Recibe solo el `id`.
- `LaunchedEffect(id) { viewModel.cargar(id) }` pide los datos al entrar.
- Muestra el nombre en amarillo, una tarjeta con altura, peso, año de nacimiento, género y planeta natal, y otra tarjeta con los títulos de las películas.
- Se puede desplazar hacia abajo (`verticalScroll`) por si no cabe todo.

Ejemplos que pide el Checkpoint 5.4:
- Luke Skywalker → planeta *Tatooine*, 4 películas.
- Wilhuff Tarkin → peso *Desconocido*.
- Jabba Desilijic Tiure → peso *1.358 kg*.

### PeliculasScreen (`ui/peliculas/`)
Una tarjeta por película: **"Episodio 1 — The Phantom Menace"**, el director y la fecha de estreno en español. Aparecen del 1 al 6 porque ya vienen ordenadas del Repository.

### PlanetasScreen (`ui/planetas/`) — bonus
Ver archivo 07.

---

## 5.4 Tema visual (`ui/theme/Tema.kt`)

Tema oscuro con acentos amarillos estilo Star Wars:

| Nombre | Color |
|---|---|
| `AmarilloHolocron` | `#FFE81F` (botones, títulos, íconos) |
| `FondoEspacio` | `#0B0B10` (fondo casi negro) |
| `SuperficieNave` | `#1B1B24` (tarjetas) |
| `GrisEstelar` | `#B8B8C8` (textos secundarios) |

---

## 5.5 Navegación (`ui/navigation/HolocronNavHost.kt`)

```kotlin
object Rutas {
    const val HOME = "home"
    const val PERSONAJES = "personajes"
    const val DETALLE = "detalle/{id}"
    const val PELICULAS = "peliculas"
    const val PLANETAS = "planetas"
    fun detalle(id: Int) = "detalle/$id"
}
```

- `NavHost(startDestination = "home")` define las pantallas.
- Al tocar un personaje: `navController.navigate("detalle/1")`. **Solo se pasa el id**, nunca el objeto completo.
- La ruta del detalle declara `navArgument("id") { type = NavType.IntType }` para que el id llegue como número.
- Todas las pantallas menos Home tienen "Volver", que hace `navController.popBackStack()`.
- `volver` revisa primero `previousBackStackEntry != null`: si tocas "Volver" dos veces muy rápido, no se sale de Home y no queda la pantalla en negro.
