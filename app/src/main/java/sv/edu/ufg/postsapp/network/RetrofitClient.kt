package sv.edu.ufg.postsapp.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Objeto Singleton encargado de configurar Retrofit.
 *
 * object:
 * Garantiza que exista una única instancia durante toda la ejecución de la aplicación.
 */
object RetrofitClient {

    /**
     * URL base de la API.
     *
     * Todas las rutas definidas en ApiService se concatenarán automáticamente a esta URL.
     */
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    /**
     * Interceptor de logs HTTP.
     *
     * Permite visualizar en Logcat:
     * - URLs
     * - Headers
     * - Body de solicitudes
     * - Respuestas del servidor
     *
     * Muy útil durante desarrollo y depuración.
     */
    private val loggingInterceptor =
        HttpLoggingInterceptor().apply {

            /**
             * BODY:
             * Muestra toda la información
             * de la petición y respuesta.
             */
            level = HttpLoggingInterceptor.Level.BODY
        }

    /**
     * Cliente HTTP personalizado.
     *
     * Aquí se pueden agregar:
     * - interceptores
     * - autenticación
     * - timeouts
     * - caché
     */
    private val httpClient = OkHttpClient.Builder()

        // Agrega el interceptor de logs
        .addInterceptor(loggingInterceptor)

        // Construye el cliente HTTP
        .build()

    /**
     * Instancia principal de Retrofit.
     *
     * Retrofit se encarga de:
     * - realizar peticiones HTTP
     * - convertir JSON en objetos Kotlin
     * - integrar corrutinas
     */
    private val retrofit = Retrofit.Builder()

        // URL base de la API
        .baseUrl(BASE_URL)

        // Cliente HTTP personalizado
        .client(httpClient)

        /**
         * Convertidor Gson.
         *
         * Permite transformar automáticamente:
         *
         * JSON  ↔  Objetos Kotlin
         */
        .addConverterFactory(
            GsonConverterFactory.create()
        )

        // Construye Retrofit
        .build()

    /**
     * Implementación automática de ApiService.
     *
     * Retrofit genera internamente el código necesario para consumir la API.
     */
    val apiService: ApiService =
        retrofit.create(ApiService::class.java)
}