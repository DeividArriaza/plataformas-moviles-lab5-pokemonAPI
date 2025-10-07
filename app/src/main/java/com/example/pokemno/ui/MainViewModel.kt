package com.example.pokemno.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokemno.data.model.PokemonDetail
import com.example.pokemno.data.model.PokemonResult
import com.example.pokemno.data.repository.MainRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UiState {
    object Loading : UiState()
    data class Success(val pokemonList: List<PokemonResult>) : UiState()
    data class Error(val message: String) : UiState()
}

sealed class DetailUiState {
    object Loading : DetailUiState()
    data class Success(val pokemon: PokemonDetail) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

class MainViewModel(
    private val repository: MainRepository
) : ViewModel() {

    // Pokemon List State
    private val _pokemonListState = MutableStateFlow<UiState>(UiState.Loading)
    val pokemonListState: StateFlow<UiState> = _pokemonListState.asStateFlow()

    // Pokemon Detail State
    private val _pokemonDetailState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val pokemonDetailState: StateFlow<DetailUiState> = _pokemonDetailState.asStateFlow()

    init {
        loadPokemonList()
    }

    fun loadPokemonList() {
        viewModelScope.launch {
            _pokemonListState.value = UiState.Loading
            try {
                val result = repository.getPokemonList()
                _pokemonListState.value = UiState.Success(result.results)
            } catch (e: Exception) {
                _pokemonListState.value = UiState.Error(
                    e.message ?: "Error desconocido al cargar la lista de Pokémon"
                )
            }
        }
    }

    fun loadPokemonDetail(name: String) {
        viewModelScope.launch {
            _pokemonDetailState.value = DetailUiState.Loading
            try {
                val result = repository.getPokemonDetail(name)
                _pokemonDetailState.value = DetailUiState.Success(result)
            } catch (e: Exception) {
                _pokemonDetailState.value = DetailUiState.Error(
                    e.message ?: "Error desconocido al cargar el detalle del Pokémon"
                )
            }
        }
    }

}
