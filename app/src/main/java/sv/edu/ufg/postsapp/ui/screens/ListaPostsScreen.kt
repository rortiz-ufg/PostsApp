package sv.edu.ufg.postsapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import sv.edu.ufg.postsapp.model.Post
import sv.edu.ufg.postsapp.navigation.Routes
import sv.edu.ufg.postsapp.network.NetworkResult
import sv.edu.ufg.postsapp.viewmodel.PostViewModel

private val Indigo      = Color(0xFF3949AB)
private val IndigoClaro = Color(0xFFE8EAF6)
private val TextoOscuro = Color(0xFF1A1A2E)
private val TextoGris   = Color(0xFF757575)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaPostsScreen(
    navController: NavController,
    viewModel    : PostViewModel = viewModel()
) {
    val postsState by viewModel.postsState.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color(0xFFF5F6FF),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📋 PostsApp", fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                        Text("JSONPlaceholder API", fontSize = 11.sp, color = TextoGris)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick        = { mostrarDialogo = true },
                containerColor = Indigo
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo post", tint = Color.White)
            }
        }
    ) { padding ->

        // ── Gestión de los tres estados de red ────────────────────────────
        when (val state = postsState) {

            is NetworkResult.Loading -> {
                Box(
                    modifier         = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = Indigo)
                        Text("Cargando posts...", color = TextoGris)
                    }
                }
            }

            is NetworkResult.Error -> {
                Box(
                    modifier         = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier            = Modifier.padding(32.dp)
                    ) {
                        Text("⚠️", fontSize = 48.sp)
                        Text(
                            text       = state.message,
                            color      = Color(0xFFE53935),
                            fontWeight = FontWeight.Medium
                        )
                        Button(
                            onClick = { viewModel.cargarPosts() },
                            colors  = ButtonDefaults.buttonColors(containerColor = Indigo)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is NetworkResult.Success -> {
                LazyColumn(
                    modifier            = Modifier.padding(padding),
                    contentPadding      = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.data, key = { it.id }) { post ->
                        TarjetaPost(
                            post    = post,
                            onClick = {
                                viewModel.cargarDetalle(post.id)
                                navController.navigate(Routes.detalle(post.id))
                            }
                        )
                    }
                }
            }
        }
    }

    if (mostrarDialogo) {
        DialogoNuevoPost(
            onConfirmar = { titulo, cuerpo ->
                viewModel.crearPost(titulo, cuerpo)
                mostrarDialogo = false
            },
            onCancelar = { mostrarDialogo = false }
        )
    }
}

@Composable
private fun TarjetaPost(post: Post, onClick: () -> Unit) {
    Card(
        onClick   = onClick,
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                shape    = RoundedCornerShape(10.dp),
                color    = IndigoClaro,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text       = "#${post.id}",
                        fontSize   = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Indigo
                    )
                }
            }
            Column {
                Text(
                    text       = post.title.replaceFirstChar { it.uppercase() },
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = TextoOscuro,
                    maxLines   = 2,
                    overflow   = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text     = post.body,
                    fontSize = 13.sp,
                    color    = TextoGris,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DialogoNuevoPost(
    onConfirmar: (String, String) -> Unit,
    onCancelar : () -> Unit
) {
    var titulo by remember { mutableStateOf("") }
    var cuerpo by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Nuevo post", fontWeight = FontWeight.Bold) },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value         = titulo,
                    onValueChange = { titulo = it },
                    label         = { Text("Título") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true
                )
                OutlinedTextField(
                    value         = cuerpo,
                    onValueChange = { cuerpo = it },
                    label         = { Text("Contenido") },
                    modifier      = Modifier.fillMaxWidth().height(100.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmar(titulo, cuerpo) },
                enabled = titulo.isNotBlank() && cuerpo.isNotBlank(),
                colors  = ButtonDefaults.buttonColors(containerColor = Indigo)
            ) { Text("Publicar") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}