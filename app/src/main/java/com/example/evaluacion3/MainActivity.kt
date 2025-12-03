package com.example.evaluacion3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.evaluacion3.data.local.AppDatabase
import com.example.evaluacion3.data.remote.RetrofitClient
import com.example.evaluacion3.data.repository.ProductRepository
import com.example.evaluacion3.ui.HomeScreen
import com.example.evaluacion3.ui.ProductDetailScreen
import com.example.evaluacion3.ui.ProductListScreen
import com.example.evaluacion3.ui.ProductViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val context = LocalContext.current

                val db = remember { AppDatabase.getDatabase(context) }
                val dao = remember { db.productDao() }
                val api = remember { RetrofitClient.instance }
                val repository = remember { ProductRepository(api, dao) }

                val viewModel: ProductViewModel = viewModel { ProductViewModel(repository) }

                NavHost(navController = navController, startDestination = "home") {

                    // Ruta Home
                    composable("home") {
                        HomeScreen(navController)
                    }

                    composable(
                        "list_screen/{source}",
                        arguments = listOf(navArgument("source") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val source = backStackEntry.arguments?.getString("source") ?: "API"
                        ProductListScreen(navController, viewModel, source)
                    }

                    composable(
                        "detail_screen/{productId}",
                        arguments = listOf(navArgument("productId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getString("productId") ?: ""
                        ProductDetailScreen(navController, id, viewModel)
                    }
                }
            }
        }
    }
}