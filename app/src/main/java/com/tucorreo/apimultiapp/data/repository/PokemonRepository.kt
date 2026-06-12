package com.tucorreo.apimultiapp.data.repository

import com.tucorreo.apimultiapp.data.model.PokemonDetail
import com.tucorreo.apimultiapp.data.model.PokemonItem
import com.tucorreo.apimultiapp.data.model.PokemonListResponse
import com.tucorreo.apimultiapp.data.remote.RetrofitInstance

class PokemonRepository {

    private val api = RetrofitInstance.pokemonApi

    // Caché en memoria
    private var cachedPokemons: List<PokemonItem> = emptyList()
    private var cachedCount: Int = 0

    suspend fun getPokemonList(limit: Int = 20, offset: Int = 0): Result<PokemonListResponse> {
        return try {
            val response = api.getPokemonList(limit = limit, offset = offset)
            // Guardamos en caché
            if (offset == 0) {
                cachedPokemons = response.results
                cachedCount = response.count
            }
            Result.success(response)
        } catch (e: Exception) {
            // Si falla la red usamos el caché
            if (cachedPokemons.isNotEmpty()) {
                Result.success(PokemonListResponse(count = cachedCount, results = cachedPokemons))
            } else {
                Result.failure(e)
            }
        }
    }

    suspend fun getPokemonDetail(name: String): Result<PokemonDetail> {
        return try {
            Result.success(api.getPokemonDetail(name))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}