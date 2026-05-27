package sv.edu.ufg.postsapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import sv.edu.ufg.postsapp.network.NetworkResult
import sv.edu.ufg.postsapp.viewmodel.PostViewModel

private val Indigo      = Color(0xFF3949AB)
private val IndigoClaro = Color(0xFFE8EAF6)
private val TextoGris   = Color(0xFF757575)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePostScreen(
    navController: NavController,
    viewModel    : PostViewModel = viewModel()
) {
    val detalleState by viewModel.detalleState.collectAsState()

    Scaffold(
        containerColor = Color(0xFFF5F6FF),
        topBar = {
            TopAppBar(
                title = { Text("Detalle del post") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->

        when (val state = detalleState) {

            is NetworkResult.Loading -> {
                Box(
                    modifier         = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Indigo)
                }
            }

            is NetworkResult.Error -> {
                Box(
                    modifier         = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.message, color = Color(0xFFE53935))
                }
            }

            is NetworkResult.Success -> {
                val post = state.data
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Chip con el ID del post
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = IndigoClaro
                    ) {
                        Text(
                            text     = "Post #${post.id}  ·  Usuario ${post.userId}",
                            fontSize = 12.sp,
                            color    = Indigo,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text       = post.title.replaceFirstChar { it.uppercase() },
                        fontSize   = 22.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 30.sp
                    )

                    HorizontalDivider(color = Color(0xFFE0E0E0))

                    Text(
                        text       = post.body,
                        fontSize   = 16.sp,
                        color      = TextoGris,
                        lineHeight = 24.sp
                    )
                }
            }
        }
    }
}