# Documento explicativo — Holocrón Galáctico

**Manuela Castañeda Valencia · Código 55882**

Esta carpeta **no se entrega**. Es para que leas y entiendas el proyecto por partes antes de la sustentación.

## Dónde está cada cosa

```
Taller Final/
 ├── Taller_Final_Investigacion_Holocron.md   (el enunciado del profesor)
 ├── Holocron/                                (EL PROYECTO, esto es lo que se entrega)
 │    ├── app/src/main/java/com/manuelacastaneda/holocron/...  (el código)
 │    ├── README.md            (descripción + "Contrato de la API")
 │    ├── INVESTIGACION.md     (Parte 1, los 6 temas)
 │    ├── ANALISIS.md          (Parte 6, tienes que completar lo que pasó al probar)
 │    └── screenshots/         (vacía: aquí van tus capturas)
 └── DocumentoExplicativo/                    (ESTA carpeta, solo para ti)
```

## Orden de lectura recomendado

| Archivo | De qué trata |
|---|---|
| `01_Como_ejecutar_el_proyecto.md` | Cómo correr la app aunque Android Studio no abra por falta de espacio |
| `02_Arquitectura_general.md` | La idea general: capas, MVVM, el "camino" de los datos |
| `03_Capa_de_datos.md` | DTOs, Retrofit, mappers, Repository, AppContainer |
| `04_ViewModels_y_estados.md` | Los estados de cada pantalla y cómo los maneja cada ViewModel |
| `05_Pantallas_y_navegacion.md` | Los Composables, los componentes reutilizables y la navegación |
| `06_Coroutines_y_errores.md` | Las peticiones en paralelo y el manejo de errores |
| `07_Bonus_Planetas.md` | El reto extra que se eligió (Opción B) |
| `08_Preguntas_de_sustentacion.md` | Respuestas a las 7 preguntas que te va a hacer el profesor, con archivo y línea |
| `09_Lo_que_te_falta_hacer.md` | Lista de lo que solo tú puedes hacer: capturas, pruebas, video, commits |

## Estado actual del proyecto

- El proyecto **compila sin errores ni advertencias** (se compiló desde la terminal, sin Android Studio).
- Las **5 pruebas** de los mappers pasan (las del Checkpoint 3.4 más una de Jabba).
- Se generó el APK: `Holocron/app/build/outputs/apk/debug/app-debug.apk`.
- Se verificó contra la API real que SWAPI responde y que los datos del README son correctos.
- **Falta** que tú la ejecutes en un emulador o celular, tomes las capturas y llenes la parte "qué pasó realmente" de `ANALISIS.md` (ver archivo 09).

## Reglas del enunciado que ya cumple el código

- Sin `!!` en ningún archivo.
- Ningún archivo de `data/` importa algo de `ui/`.
- Ningún Composable llama a Retrofit ni al Repository.
- Todos los ViewModels exponen `StateFlow` (el `MutableStateFlow` es privado).
- El id del personaje sale de la URL, nunca de la posición.
- `BASE_URL` termina en `/` y el permiso `INTERNET` está en el manifest.
- Las películas se ordenan en el Repository, no en la pantalla.
