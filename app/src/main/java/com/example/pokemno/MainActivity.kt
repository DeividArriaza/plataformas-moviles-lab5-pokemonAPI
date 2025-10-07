package com.example.pokemno

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.pokemno.data.remote.RetrofitClient
import com.example.pokemno.data.repository.MainRepository
import com.example.pokemno.ui.MainViewModel
import com.example.pokemno.ui.detail.PokemonDetailScreen
import com.example.pokemno.ui.list.PokemonListScreen
import com.example.pokemno.ui.theme.PokemnoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Reemplaza enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Create dependencies manually (simple dependency injection)
        val repository = MainRepository(RetrofitClient.apiService)

        setContent {
            PokemnoTheme {
                val navController = rememberNavController()
                val viewModel = remember { MainViewModel(repository) }
                
                NavHost(navController = navController, startDestination = "list") {
                    composable("list") {
                        PokemonListScreen(
                            onPokemonSelected = { name -> 
                                navController.navigate("detail/$name")
                            },
                            viewModel = viewModel
                        )
                    }
                    composable("detail/{name}") { backStackEntry ->
                        val name = backStackEntry.arguments?.getString("name") ?: ""
                        PokemonDetailScreen(
                            name = name,
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
