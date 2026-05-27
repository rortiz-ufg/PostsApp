package sv.edu.ufg.postsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import sv.edu.ufg.postsapp.navigation.Routes
import sv.edu.ufg.postsapp.ui.screens.DetallePostScreen
import sv.edu.ufg.postsapp.ui.screens.ListaPostsScreen
import sv.edu.ufg.postsapp.ui.theme.PostsAppTheme
import sv.edu.ufg.postsapp.viewmodel.PostViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val viewModel    : PostViewModel = viewModel()

            NavHost(
                navController    = navController,
                startDestination = Routes.LISTA
            ) {
                composable(Routes.LISTA) {
                    ListaPostsScreen(
                        navController = navController,
                        viewModel     = viewModel
                    )
                }
                composable(
                    route     = Routes.DETALLE,
                    arguments = listOf(navArgument("postId") { type = NavType.IntType })
                ) {
                    DetallePostScreen(
                        navController = navController,
                        viewModel     = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PostsAppTheme {
        Greeting("Android")
    }
}