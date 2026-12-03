# 1. Cómo ejecutar el proyecto

## El problema del espacio

Tu disco **C:** está casi lleno (quedaban unos 1,7 GB libres después de compilar), mientras que **D:** tiene unos 180 GB libres. Android Studio, Gradle y el emulador guardan todo en C: por defecto, y por eso fallan.

Tienes tres caminos. Te recomiendo el **Camino A** porque es el que menos espacio gasta.

---

## Camino A (recomendado) — Usar tu celular por cable USB

No necesita emulador (el emulador ocupa varios GB).

1. En el celular: **Ajustes → Acerca del teléfono → toca 7 veces "Número de compilación"**. Se activan las "Opciones de desarrollador".
2. En **Ajustes → Opciones de desarrollador**, activa **Depuración por USB**.
3. Conecta el celular al PC con el cable y acepta el mensaje "¿Permitir depuración USB?".
4. Abre una terminal (PowerShell) y ejecuta:

```powershell
cd "D:\jueves1\Taller Final\Holocron"
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" devices
```

Debe aparecer tu celular con la palabra `device`. Luego:

```powershell
.\gradlew installDebug
```

Eso compila e instala la app en el celular. Ábrela desde el menú: se llama **Holocrón Galáctico**.

Para ver el Logcat (lo necesitas para E5 y E6) sin Android Studio:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" logcat -s Holocron
```

Ahí verás líneas como `Detalle 1 en 640 ms`. Para salir: `Ctrl + C`.

---

## Camino B — Liberar espacio y abrir Android Studio

1. Mover la carpeta de Gradle a D: (ahorra varios GB en C:):
   - Crea la carpeta `D:\gradle-home`.
   - Busca en Windows "Editar las variables de entorno del sistema" → **Variables de entorno** → en "Variables de usuario" pulsa **Nueva**:
     - Nombre: `GRADLE_USER_HOME`
     - Valor: `D:\gradle-home`
   - Después puedes borrar `C:\Users\casta\.gradle\caches` (se vuelve a descargar en D:).
2. Mover los emuladores a D: con otra variable:
   - Nombre: `ANDROID_AVD_HOME` · Valor: `D:\android-avd`
3. Liberar espacio en C: con "Liberador de espacio en disco" (incluye "Archivos temporales").
4. Reinicia el PC, abre Android Studio y elige **File → Open → `D:\jueves1\Taller Final\Holocron`**.
5. Espera a que termine "Gradle Sync" y pulsa el botón verde ▶ (Run).

---

## Camino C — Solo compilar desde la terminal

Si solo quieres comprobar que compila (sin ver la app):

```powershell
cd "D:\jueves1\Taller Final\Holocron"
.\gradlew assembleDebug
.\gradlew testDebugUnitTest
```

El primero genera el APK en `app\build\outputs\apk\debug\app-debug.apk` (ese archivo también se puede pasar al celular e instalar a mano). El segundo corre las pruebas de los mappers.

---

## Versiones usadas (por si el profesor pregunta)

Se usaron las mismas versiones que ya tenía tu Android Studio para no descargar más cosas:

| Herramienta | Versión |
|---|---|
| Gradle | 9.6.0 |
| Android Gradle Plugin | 9.4.1 |
| Kotlin (plugin de Compose) | 2.2.10 |
| compileSdk / targetSdk | 37 |
| minSdk | 26 (lo pide el enunciado) |
| Retrofit + Gson | 2.11.0 (lo pide el enunciado) |
| lifecycle (todas iguales) | 2.9.4 |
| navigation-compose | 2.9.5 |
| coroutines | 1.10.2 |

Las versiones de lifecycle, navigation y coroutines son más nuevas que las del enunciado porque las de 2023 no funcionan bien con el Android Studio actual. El enunciado pide que **todas las `androidx.lifecycle` tengan la misma versión**, y eso se cumple. Las versiones están en `Holocron/gradle/libs.versions.toml`.

Hay un archivo `local.properties` que le dice a Gradle dónde está el SDK de Android (`C:/Users/casta/AppData/Local/Android/Sdk`). No se entrega; Android Studio lo crea solo en cada computador.
