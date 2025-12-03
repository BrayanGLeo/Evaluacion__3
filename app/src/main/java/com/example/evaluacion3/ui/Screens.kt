package com.example.evaluacion3.ui

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.evaluacion3.data.model.Product
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

const val BASE_IMAGE_URL = "https://raw.githubusercontent.com/chalalo1533/ServicioRest/refs/heads/master/"

@Composable
fun HomeScreen(navController: NavController) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Gestor Híbrido", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(32.dp))

        Button(
            modifier = Modifier.fillMaxWidth(0.8f).height(60.dp),
            onClick = {
                if (isInternetAvailable(context)) {
                    navController.navigate("list_screen/API")
                } else {
                    Toast.makeText(context, "Sin conexión a Internet", Toast.LENGTH_SHORT).show()
                }
            }
        ) { Text("Cargar desde Rest API") }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth(0.8f).height(60.dp),
            onClick = { navController.navigate("list_screen/LOCAL") }
        ) { Text("Cargar desde Base de Datos Local") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    navController: NavController,
    viewModel: ProductViewModel,
    sourceType: String
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(sourceType) {
        if (sourceType == "API") viewModel.loadFromApi() else viewModel.loadFromDb()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (sourceType == "API") "API Remota" else "BD Local") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                },
                actions = {
                    if (sourceType == "LOCAL" && state.products.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.deleteAllProducts()
                            Toast.makeText(context, "Base de datos limpiada", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar Todo")
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (sourceType == "API" && state.products.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        viewModel.saveToDb()
                        Toast.makeText(context, "Todos guardados en BD Local", Toast.LENGTH_SHORT).show()
                    },
                    icon = { Icon(Icons.Default.Save, null) },
                    text = { Text("Almacenar Todos") }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (state.error != null) {
                Text(
                    text = state.error!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn {
                    items(state.products) { product ->
                        ProductItem(
                            product = product,
                            canDelete = sourceType == "LOCAL",
                            canSave = sourceType == "API",
                            onDeleteClick = {
                                viewModel.deleteProduct(product)
                                Toast.makeText(context, "Producto eliminado", Toast.LENGTH_SHORT).show()
                            },
                            onSaveClick = {
                                viewModel.saveSingleProduct(product)
                                Toast.makeText(context, "Producto guardado", Toast.LENGTH_SHORT).show()
                            },
                            onClick = {
                                val safeId = product.id ?: product.dbId.toString()
                                val encodedId = URLEncoder.encode(safeId, StandardCharsets.UTF_8.toString())
                                navController.navigate("detail_screen/$encodedId")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItem(
    product: Product,
    canDelete: Boolean = false,
    canSave: Boolean = false,
    onDeleteClick: () -> Unit = {},
    onSaveClick: () -> Unit = {},
    onClick: () -> Unit
) {
    val imageUrl = remember(product.imagen) {
        if (product.imagen.isNullOrEmpty()) {
            null
        } else if (product.imagen.startsWith("http")) {
            product.imagen
        } else {
            BASE_IMAGE_URL + product.imagen
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth().padding(8.dp).clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    contentScale = ContentScale.Crop,
                    error = painterResource(android.R.drawable.ic_menu_report_image)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(product.nombre ?: "Sin Nombre", fontWeight = FontWeight.Bold)
                    Text("$ ${product.precio ?: 0}", color = MaterialTheme.colorScheme.primary)
                }
            }

            Row {
                if (canSave) {
                    IconButton(onClick = { onSaveClick() }) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Guardar en BD",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (canDelete) {
                    IconButton(onClick = { onDeleteClick() }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    navController: NavController,
    productId: String,
    viewModel: ProductViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val product = state.products.find { it.id == productId || it.dbId.toString() == productId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Volver")
                    }
                }
            )
        }
    ) { padding ->
        if (product != null) {
            val imageUrl = if (product.imagen?.startsWith("http") == true) product.imagen else BASE_IMAGE_URL + product.imagen

            Column(modifier = Modifier.padding(padding).padding(16.dp)) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(250.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(product.nombre ?: "Sin Nombre", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("$ ${product.precio ?: 0}", fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Descripción", fontWeight = FontWeight.Bold)
                Text(product.descripcion ?: "Sin descripción disponible")
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Producto no encontrado")
            }
        }
    }
}

fun isInternetAvailable(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val capabilities = cm.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
fun painterResource(id: Int): androidx.compose.ui.graphics.painter.Painter {
    return androidx.compose.ui.res.painterResource(id)
}