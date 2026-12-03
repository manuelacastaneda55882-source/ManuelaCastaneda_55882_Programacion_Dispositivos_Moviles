# 9. Lo que te falta hacer (solo tú puedes hacerlo)

El código, el README, la investigación y la estructura de `ANALISIS.md` están listos. Esto requiere que **ejecutes la app** y tomes tus propias pruebas.

## Lista de tareas

- [ ] **Ejecutar la app** (ver archivo 01).
- [ ] **Capturas del navegador** (Parte 2) y guardarlas en `Holocron/screenshots/`:
  - `people17_navegador.png` → abre `https://swapi.dev/api/people/17/`
  - `search_xyz_navegador.png` → abre `https://swapi.dev/api/people/?search=xyz`
- [ ] **Capturas de las pantallas**: `home.png`, `personajes.png`, `detalle.png`, `peliculas.png`, `planetas.png`.
- [ ] **Probar E1 a E5** y en `ANALISIS.md` reemplazar cada `_(completar)_` con lo que pasó realmente. Los nombres de las capturas ya están escritos ahí.
- [ ] **Experimento E6** (ver abajo) y llenar la tabla.
- [ ] **Commits de Git** (ver abajo).
- [ ] **Video** de máximo 3 minutos: Home → Personajes → buscar → Cargar más → Detalle → Volver → Películas → modo avión → Reintentar.
- [ ] Revisar la **lista de verificación** de la sección 10 del enunciado.

---

## Cómo hacer el escenario E4 (temporal)

En `ui/home/HomeScreen.kt`, la función `HomeScreen` recibe `onPersonajes`, `onPeliculas`, `onPlanetas`. Para la prueba, lo más fácil es cambiar **temporalmente** en `ui/navigation/HolocronNavHost.kt`:

```kotlin
onPlanetas = { navController.navigate(Rutas.PLANETAS) }
```

por:

```kotlin
onPlanetas = { navController.navigate("detalle/17") }
```

Pulsas "Planetas", debe salir *"No encontramos ese registro en el Holocrón."*. Tomas la captura y **lo devuelves como estaba**.

---

## Cómo hacer el experimento E6

1. En `data/repository/StarWarsRepository.kt`, pega **temporalmente** esta función debajo de `obtenerDetalle`:

```kotlin
suspend fun obtenerDetalleSecuencial(id: Int): Result<DetallePersonaje> = safeCall {
    val inicio = System.currentTimeMillis()
    val dto = api.getPersonaje(id)
    val planeta = api.getPlaneta(dto.homeworld.idDesdeUrl())
    val titulos = mutableListOf<String>()
    for (url in dto.films) {
        titulos.add(api.getPelicula(url.idDesdeUrl()).title)
    }
    val detalle = dto.toDetalle(planeta = planeta.name, peliculas = titulos)
    Log.d("Holocron", "Detalle SECUENCIAL $id en ${System.currentTimeMillis() - inicio} ms")
    detalle
}
```

2. En `ui/detalle/DetalleViewModel.kt`, dentro de `pedirDetalle`, cambia temporalmente `repository.obtenerDetalle(id)` por `repository.obtenerDetalleSecuencial(id)`.
3. Abre el detalle de **Luke Skywalker** 3 veces (entra, Volver, entra otra vez...) y anota los milisegundos de Logcat (`adb logcat -s Holocron`).
4. Vuelve a poner `obtenerDetalle(id)` y repite 3 veces.
5. Llena la tabla de `ANALISIS.md` y calcula los promedios.
6. **Borra** la función secuencial antes de entregar.

---

## Commits de Git (uno por parte)

El enunciado pide un commit por parte. Desde PowerShell, dentro de `Holocron`:

```powershell
cd "D:\jueves1\Taller Final\Holocron"
git init
git add .
git commit -m "Parte 1 a 5: investigación, contrato de la API, capa de datos, viewmodels y UI"
```

Después de hacer las pruebas:

```powershell
git add .
git commit -m "Parte 6: robustez"
```

El `.gitignore` ya excluye `build/` y `local.properties`.

Si entregas en `.zip`, comprime la carpeta `Holocron` **sin** las carpetas `build/`, `app/build/` y `.gradle/`.

---

## Detalle para tener en cuenta

Al buscar, el enunciado dice que los resultados de búsqueda se muestran con `hayMas = false` (sin "Cargar más"). Por eso una búsqueda muy general, como `a`, solo muestra los primeros 10 resultados que devuelve SWAPI. Es el comportamiento pedido.
