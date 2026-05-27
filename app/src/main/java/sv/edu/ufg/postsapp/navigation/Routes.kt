package sv.edu.ufg.postsapp.navigation

object Routes {
    const val LISTA   = "posts/lista"
    const val DETALLE = "posts/detalle/{postId}"
    fun detalle(postId: Int) = "posts/detalle/$postId"
}