package com.example.pokemno.ui.detail

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    name: String,
    viewModel: com.example.pokemno.ui.MainViewModel,
    onBack: () -> Unit
) {
    // Lanza la carga del Pokémon cuando cambia el nombre
    LaunchedEffect(name) {
        viewModel.loadPokemonDetail(name)
    }

    val detailState by viewModel.pokemonDetailState.collectAsState(initial = com.example.pokemno.ui.DetailUiState.Loading)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(name.replaceFirstChar { it.uppercaseChar() }) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            when (val state = detailState) {
                is com.example.pokemno.ui.DetailUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Cargando detalle...", style = MaterialTheme.typography.bodyLarge)
                    }
                }

                is com.example.pokemno.ui.DetailUiState.Error -> {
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
                            Button(onClick = { viewModel.loadPokemonDetail(name) }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }

                is com.example.pokemno.ui.DetailUiState.Success -> {
                    val p = state.pokemon
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Row 1: Front | Back
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Front", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                AsyncImage(
                                    model = p.sprites.front_default,
                                    contentDescription = "Front",
                                    modifier = Modifier.size(100.dp)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Back", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                AsyncImage(
                                    model = p.sprites.back_default,
                                    contentDescription = "Back",
                                    modifier = Modifier.size(100.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Row 2: Front Shiny | Back Shiny
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Front Shiny", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                AsyncImage(
                                    model = p.sprites.front_shiny,
                                    contentDescription = "Front Shiny",
                                    modifier = Modifier.size(100.dp)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Back Shiny", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                AsyncImage(
                                    model = p.sprites.back_shiny,
                                    contentDescription = "Back Shiny",
                                    modifier = Modifier.size(100.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
