package com.example.pokemno.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pokemno.data.model.PokemonResult

/**
 * Extrae el id numérico al final de la URL devuelta por la API:
 * Ej: https://pokeapi.co/api/v2/pokemon/25/  -> "25"
 */
private fun extractIdFromUrl(url: String): String {
    return url.trimEnd('/').split('/').lastOrNull() ?: ""
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    onPokemonSelected: (String) -> Unit,
    viewModel: com.example.pokemno.ui.MainViewModel
) {
    // Usamos collectAsState() en vez de .value directo (más correcto en Compose)
    val uiState by viewModel.pokemonListState.collectAsState(initial = com.example.pokemno.ui.UiState.Loading)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pokédex") }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(8.dp)
        ) {
            when (val state = uiState) {
                is com.example.pokemno.ui.UiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Cargando...", style = MaterialTheme.typography.bodyLarge)
                    }
                }

                is com.example.pokemno.ui.UiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "Error: ${state.message}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadPokemonList() }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }

                is com.example.pokemno.ui.UiState.Success -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(state.pokemonList) { p: PokemonResult ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .clickable { onPokemonSelected(p.name) },
                                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    val id = extractIdFromUrl(p.url)

                                    AsyncImage(
                                        model = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png",
                                        contentDescription = p.name,
                                        modifier = Modifier.size(48.dp)
                                    )

                                    Spacer(modifier = Modifier.width(16.dp))

                                    Text(
                                        text = p.name.replaceFirstChar { it.uppercaseChar() },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
