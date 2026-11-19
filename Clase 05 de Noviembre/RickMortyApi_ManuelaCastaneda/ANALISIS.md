# analisis taller 8 - rick & morty

## 1. prediccion (escrita antes de programar)

pregunta: si el repository llama a retrofit sin try/catch desde viewModelScope.launch y desactivo internet antes de volver a cargar, que pasa y por que?

mi prediccion: creo que la app se va a cerrar. retrofit no va a poder resolver el dominio rickandmortyapi.com y va a lanzar una excepcion de red (pienso que una UnknownHostException o algo tipo IOException). como el repository no la atrapa, sube hasta el viewModel, y como dentro del launch tampoco hay nada que la atrape, la corrutina falla y la excepcion termina en el hilo principal y tumba la app.

## 2. contrato del json

url explorada: https://rickandmortyapi.com/api/character

la respuesta trae `info` (count, pages, next, prev) y `results`. cada elemento de `results` es un personaje con `id`, `name`, `status`, `species`, `type`, `gender`, `origin`, `location`, `image`, `episode`, `url` y `created`.

ejemplo real del primer personaje:

```json
{
  "id": 1,
  "name": "Rick Sanchez",
  "status": "Alive",
  "species": "Human",
  "gender": "Male",
  "image": "https://rickandmortyapi.com/api/character/avatar/1.jpeg"
}
```

diferencia con pokeapi: las dos tienen `results`, pero en pokeapi cada item solo trae `name` y `url` (toca hacer otra peticion para sacar la imagen), mientras que en rick & morty cada item ya es el personaje completo con id, estado, especie e imagen.

en el modelo `Personaje` renombre `image` a `imagenUrl` y por eso le puse `@SerializedName("image")`. `gender` e `imagenUrl` los deje nullable porque si el campo no viene gson los deja en null aunque kotlin diga que no es nulo.

## 3. version temporal sin manejo de errores

para el experimento cambie el repository por esta version (solo en mi copia, despues la devolvi):

```kotlin
class PersonajesRepository(private val api: RickMortyApi) {
    suspend fun obtenerPersonajes(): PersonajesResponse = api.obtenerPersonajes()
}
```

y en el viewModel:

```kotlin
fun cargar() {
    viewModelScope.launch {
        _uiState.value = UiState.Loading
        val response = repository.obtenerPersonajes()
        _uiState.value = UiState.Success(response.results)
    }
}
```

pasos que segui:

1. abri la app con internet y cargo la lista.
2. desactive wifi y datos del emulador (modo avion).
3. pulse el boton recargar.
4. busque en logcat filtrando por `AndroidRuntime` / `FATAL EXCEPTION`.

## 4. excepcion observada

> llenar con lo que salga en logcat, no inventarlo

- excepcion: `________________________________`
- mensaje: `________________________________`
- la app se cerro?: ____
- captura: `capturas/03_logcat_crash.png`

## 5. causa tecnica

`api.obtenerPersonajes()` es una funcion suspend; cuando no hay red retrofit/okhttp lanza la excepcion dentro de esa llamada. como el repository no tiene try/catch, la excepcion sube al bloque `viewModelScope.launch`. `launch` no devuelve el error a nadie (no es como `async` que lo guarda), entonces la excepcion no capturada se va al handler de la corrutina y de ahi al handler por defecto del hilo, que en android es el que cierra el proceso. por eso la app crashea en vez de mostrar un mensaje.

ademas la ui quedaba en Loading porque nunca se alcanzaba a publicar otro estado.

## 6. correccion

volvi a dejar el repository devolviendo `Result`:

```kotlin
suspend fun obtenerPersonajes(): Result<PersonajesResponse> =
    try {
        Result.success(api.obtenerPersonajes())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
```

- la `CancellationException` se relanza porque es la forma normal en que se cancela una corrutina (por ejemplo cuando se destruye el viewModel). si la convierto en `Result.failure` la ui mostraria un error que no es real y se romperia la cancelacion estructurada.
- el viewModel hace `fold`: si sale bien publica `UiState.Success(it.results)` y si falla publica `UiState.Error(...)` con boton reintentar.
- ahora con la red apagada la lista pasa a Error sin crash, y al prender la red y pulsar reintentar vuelve a Success.

capturas:
- `capturas/04_error_sin_red.png`
- `capturas/05_exito_reintentar.png`

## 7. error http vs fallo de conexion

- `HttpException`: si hubo respuesta del servidor, solo que con un codigo de error (404, 500...). por ejemplo `character/99999` devuelve 404 porque ese personaje no existe. la red funciona, el problema es la peticion o el servidor.
- `IOException` (UnknownHostException, ConnectException, SocketTimeoutException): no llego respuesta. el problema es de transporte: sin internet, dns, timeout, etc.
- `UnknownHostException` no significa automaticamente que falte el permiso INTERNET; en mi caso el permiso si esta y la excepcion sale por no tener red.

bonus: en `MensajesError.kt` distingo los dos casos con mensajes diferentes:
- IOException -> "sin conexion. revisa tu internet y reintenta."
- HttpException -> "el servidor respondio con error 404. reintenta." (con el codigo que llegue)

para probar el http cambie temporalmente la navegacion para abrir `detalle/99999` (resultado: ______). para probar el de red solo apague el internet (resultado: ______).

## 8. decision del detalle

implemente la opcion **A**: al tocar una fila navego a `detalle/{id}` mandando solo el id. la pantalla de detalle tiene su propio `DetalleViewModel` con estados Loading / Success / Error que llama a `obtenerPersonaje(id)` (`character/{id}`). la peticion se hace desde el viewModel, no desde el composable.

si se abre directamente la ruta de detalle sin haber cargado la lista no pasa nada malo, porque el detalle no depende de la lista: hace su propia peticion con el id. si no hay red muestra Error con reintentar, y si el id no existe la api responde 404 y se muestra el mensaje de error http. con la opcion B en cambio el personaje no estaria en memoria y tocaria manejar ese caso aparte.

## 9. lista final

- [x] permiso INTERNET fuera de `<application>`
- [x] base url termina en `/`
- [x] claves del json verificadas (`id`, `name`, `status`, `species`, `image`)
- [x] llamada suspend desde el viewModel
- [x] `CancellationException` relanzada
- [x] sin `!!`
- [x] estado Error con boton Reintentar
- [x] detalle navegable con navigation compose
- [ ] capturas antes / despues en `capturas/`
