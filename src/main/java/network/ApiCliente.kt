
package network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiCliente {

    // URL del servidor HOKAS
    const val URL_BASE = "https://laspodadoras-d886f6.subhub.tr/tienda_api/"

    // Token de la sesión actual
    @Volatile
    var token: String? = null

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor { cadena ->
            val peticion = cadena.request().newBuilder().apply {
                token?.let {
                    addHeader("X-Token", it)
                }
            }.build()

            cadena.proceed(peticion)
        }
        // Solo para desarrollo
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
        )
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
