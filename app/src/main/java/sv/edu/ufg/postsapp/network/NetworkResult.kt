package sv.edu.ufg.postsapp.network

/**
 * Sealed class utilizada para representar
 * los diferentes estados de una petición de red.
 *
 * Permite manejar de forma segura:
 * - carga de datos
 * - éxito
 * - errores
 *
 * El uso de sealed class ayuda a que el when
 * sea exhaustivo, evitando estados no controlados.
 *
 * <out T> indica que la clase puede trabajar
 * con cualquier tipo de dato.
 */
sealed class NetworkResult<out T> {

    /**
     * Estado de carga.
     *
     * Se utiliza mientras la petición todavía está en proceso.
     *
     * object:
     * Singleton -> existe una sola instancia.
     */
    object Loading : NetworkResult<Nothing>()

    /**
     * Estado exitoso.
     *
     * Contiene los datos obtenidos desde la API o fuente remota.
     *
     * data:
     * información recibida.
     */
    data class Success<T>(
        val data: T
    ) : NetworkResult<T>()

    /**
     * Estado de error.
     *
     * Guarda un mensaje descriptivo del problema ocurrido.
     */
    data class Error(
        val message: String
    ) : NetworkResult<Nothing>()
}