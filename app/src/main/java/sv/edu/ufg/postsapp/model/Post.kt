package sv.edu.ufg.postsapp.model

// JSON que devuelve JSONPlaceholder:
// { "userId": 1, "id": 1, "title": "...", "body": "..." }

/**
 * Data class que representa una publicación (Post)
 * obtenida desde la API.
 *
 * Las data class en Kotlin se utilizan principalmente
 * para almacenar datos de forma sencilla.
 *
 * Kotlin genera automáticamente:
 * - toString()
 * - equals()
 * - hashCode()
 * - copy()
 */
data class Post(

    /**
     * ID del usuario propietario de la publicación.
     *
     * Permite identificar qué usuario creó el post.
     */
    val userId: Int,

    /**
     * Identificador único de la publicación.
     */
    val id: Int,

    /**
     * Título de la publicación.
     */
    val title: String,

    /**
     * Contenido o cuerpo principal del post.
     */
    val body: String
)