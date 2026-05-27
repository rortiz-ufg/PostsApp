package sv.edu.ufg.postsapp.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import sv.edu.ufg.postsapp.model.Post

/**
 * Interface que define los endpoints
 * de la API REST.
 *
 * Retrofit utiliza esta interfaz para generar automáticamente las peticiones HTTP.
 */
interface ApiService {

    /**
     * Obtiene la lista completa de publicaciones.
     *
     * @GET:
     * Indica que se realizará una petición HTTP GET.
     *
     * "posts":
     * Endpoint relativo de la API.
     *
     * suspend:
     * Permite ejecutar la petición dentro de una corrutina sin bloquear el hilo principal.
     */
    @GET("posts")
    suspend fun getPosts(): List<Post>

    /**
     * Obtiene un post específico por su ID.
     *
     * {id} representa un parámetro dinámico dentro de la URL.
     *
     * @Path:
     * Reemplaza automáticamente el valor dentro del endpoint.
     *
     * Ejemplo:
     * posts/5
     */
    @GET("posts/{id}")
    suspend fun getPostById(

        // Valor que sustituirá {id}
        @Path("id") id: Int

    ): Post

    /**
     * Crea una nueva publicación en el servidor.
     *
     * @POST:
     * Indica una petición HTTP POST.
     *
     * @Body:
     * Convierte automáticamente el objeto Post en JSON para enviarlo al servidor.
     */
    @POST("posts")
    suspend fun crearPost(

        // Datos enviados en el cuerpo de la petición
        @Body post: Post

    ): Post
}