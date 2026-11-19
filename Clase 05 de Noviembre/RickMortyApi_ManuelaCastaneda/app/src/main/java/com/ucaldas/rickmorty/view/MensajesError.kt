package com.ucaldas.rickmorty.view

import retrofit2.HttpException
import java.io.IOException

fun mensajeDeError(e: Throwable): String = when (e) {
    is IOException -> "sin conexion. revisa tu internet y reintenta."
    is HttpException -> "el servidor respondio con error ${e.code()}. reintenta."
    else -> "no se pudo cargar. reintenta."
}
