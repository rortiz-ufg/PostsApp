package sv.edu.ufg.postsapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import retrofit2.HttpException
import sv.edu.ufg.postsapp.model.Post
import sv.edu.ufg.postsapp.network.NetworkResult
import sv.edu.ufg.postsapp.network.RetrofitClient
import java.io.IOException

/**
 * ViewModel encargado de:
 * - consumir la API
 * - gestionar el estado de la UI
 * - manejar errores de red
 *
 * El ViewModel sobrevive a cambios de configuración como rotaciones de pantalla.
 */
class PostViewModel : ViewModel() {

    // ─────────────────────────────────────────────
    // Estado de la lista de posts
    // ─────────────────────────────────────────────

    /**
     * MutableStateFlow privado.
     *
     * Solo el ViewModel puede modificarlo.
     */
    private val _postsState =
        MutableStateFlow<NetworkResult<List<Post>>>(
            NetworkResult.Loading
        )

    /**
     * Estado público observable por la UI.
     *
     * asStateFlow():
     * expone únicamente lectura.
     */
    val postsState:
            StateFlow<NetworkResult<List<Post>>> =
        _postsState.asStateFlow()

    // ─────────────────────────────────────────────
    // Estado del detalle de un post
    // ─────────────────────────────────────────────

    private val _detalleState =
        MutableStateFlow<NetworkResult<Post>>(
            NetworkResult.Loading
        )

    val detalleState:
            StateFlow<NetworkResult<Post>> =
        _detalleState.asStateFlow()

    // ─────────────────────────────────────────────
    // Inicialización
    // ─────────────────────────────────────────────

    /**
     * init:
     * Se ejecuta automáticamente al crear el ViewModel.
     *
     * Aquí se cargan los posts iniciales.
     */
    init {
        cargarPosts()
    }

    // ─────────────────────────────────────────────
    // Obtener lista de posts
    // ─────────────────────────────────────────────

    /**
     * Consume la API para obtener todos los posts.
     */
    fun cargarPosts() {

        /**
         * viewModelScope:
         * Ejecuta la corrutina respetando el ciclo de vida del ViewModel.
         */
        viewModelScope.launch {

            // Indica estado de carga
            _postsState.value = NetworkResult.Loading

            try {

                /**
                 * Llamada suspendida a la API.
                 */
                val posts =
                    RetrofitClient
                        .apiService
                        .getPosts()

                // Estado exitoso
                _postsState.value =
                    NetworkResult.Success(posts)

            } catch (e: IOException) {

                /**
                 * Error de conexión:
                 * internet desactivado, timeout, etc.
                 */
                _postsState.value =
                    NetworkResult.Error(
                        "Sin conexión a internet"
                    )

            } catch (e: HttpException) {

                /**
                 * Error HTTP:
                 * 404, 500, 401, etc.
                 */
                _postsState.value =
                    NetworkResult.Error(
                        "Error del servidor: ${e.code()}"
                    )

            } catch (e: Exception) {

                /**
                 * Cualquier otro error inesperado.
                 */
                _postsState.value =
                    NetworkResult.Error(
                        "Error inesperado: ${e.message}"
                    )
            }
        }
    }

    // ─────────────────────────────────────────────
    // Obtener detalle de un post
    // ─────────────────────────────────────────────

    /**
     * Obtiene un post específico por ID.
     */
    fun cargarDetalle(id: Int) {

        viewModelScope.launch {

            // Estado de carga
            _detalleState.value =
                NetworkResult.Loading

            try {

                val post =
                    RetrofitClient
                        .apiService
                        .getPostById(id)

                // Estado exitoso
                _detalleState.value =
                    NetworkResult.Success(post)

            } catch (e: IOException) {

                // Problemas de conexión
                _detalleState.value =
                    NetworkResult.Error(
                        "Sin conexión a internet"
                    )

            } catch (e: Exception) {

                // Otros errores
                _detalleState.value =
                    NetworkResult.Error(
                        "Error: ${e.message}"
                    )
            }
        }
    }

    // ─────────────────────────────────────────────
    // Crear nuevo post
    // ─────────────────────────────────────────────

    /**
     * Envía un nuevo post al servidor.
     */
    fun crearPost(
        titulo: String,
        cuerpo: String
    ) {

        // Validación básica
        if (
            titulo.isBlank() ||
            cuerpo.isBlank()
        ) return

        viewModelScope.launch {

            try {

                /**
                 * Objeto Post enviado al servidor.
                 *
                 * id = 0 porque el servidor normalmente genera el ID.
                 */
                val nuevoPost = Post(
                    userId = 1,
                    id = 0,
                    title = titulo.trim(),
                    body = cuerpo.trim()
                )

                /**
                 * Petición POST a la API.
                 */
                val respuesta =
                    RetrofitClient
                        .apiService
                        .crearPost(nuevoPost)

                /**
                 * Obtiene la lista actual de posts almacenada en el estado.
                 */
                val listaActual =
                    (_postsState.value
                            as? NetworkResult.Success)
                        ?.data
                        .orEmpty()

                /**
                 * Agrega el nuevo post al inicio de la lista.
                 */
                _postsState.value =
                    NetworkResult.Success(
                        listOf(respuesta) + listaActual
                    )

            } catch (e: Exception) {

                /**
                 * En este ejemplo no se interrumpe la UI si falla la creación del post.
                 *
                 * Aquí normalmente se podría:
                 * - mostrar un Snackbar
                 * - guardar logs
                 * - actualizar un estado de error
                 */
            }
        }
    }
}