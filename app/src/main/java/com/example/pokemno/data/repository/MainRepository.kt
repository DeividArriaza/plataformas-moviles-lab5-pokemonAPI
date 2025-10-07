package com.example.pokemno.data.repository

import com.example.pokemno.data.model.PokemonDetail
import com.example.pokemno.data.model.PokemonListResponse
import com.example.pokemno.data.remote.ApiService

class MainRepository(
    private val apiService: ApiService
) {
    suspend fun getPokemonList(limit: Int = 100, offset: Int = 0): PokemonListResponse {
        return apiService.getPokemonList(limit, offset)
    }

    suspend fun getPokemonDetail(name: String): PokemonDetail {
        return apiService.getPokemonDetail(name)
    }
}
