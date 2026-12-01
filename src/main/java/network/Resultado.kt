package network

import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException

sealed class Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}

// Ejecuta una peticion y devuelve Exito o Error, sin que la app se cierre si falla
suspend fun <T> llamar(peticion: suspend () -> Response<T>): Resultado<T> {
    return try {
        val respuesta = peticion()
        val cuerpo = respuesta.body()
        if (respuesta.isSuccessful && cuerpo != null) {
            Resultado.Exito(cuerpo)
        } else {
            val json = respuesta.errorBody()?.string()
            val mensaje = try {
                Gson().fromJson(json, ErrorDto::class.java)?.error
            } catch (e: Exception) {
                null
            }
            Resultado.Error(mensaje ?: "Error ${respuesta.code()}")
        }
    } catch (e: IOException) {
        Resultado.Error("No se pudo conectar con el servidor. Revisa que esté encendido y la dirección.")
    } catch (e: Exception) {
        Resultado.Error(e.message ?: "Error inesperado")
    }
}