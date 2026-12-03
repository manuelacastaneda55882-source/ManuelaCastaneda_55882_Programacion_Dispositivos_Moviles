package com.manuelacastaneda.holocron.ui

import retrofit2.HttpException
import java.io.IOException

fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    is HttpException -> when {
        code() == 404 -> "No encontramos ese registro en el Holocrón."
        code() >= 500 -> "El Holocrón no está disponible en este momento. Inténtalo más tarde."
        else -> "No pudimos obtener la información. Inténtalo de nuevo."
    }
    else -> "Ocurrió un error inesperado."
}
