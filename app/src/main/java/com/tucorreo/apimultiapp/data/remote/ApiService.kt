package com.tucorreo.apimultiapp.data.remote

import com.tucorreo.apimultiapp.data.model.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokemonApiService {

    @GET("pokemon")
    suspend fun getPokemonList(
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): PokemonListResponse

    @GET("pokemon/{name}")
    suspend fun getPokemonDetail(
        @Path("name") name: String
    ): PokemonDetail
}

interface RickMortyApiService {

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int = 1
    ): CharacterResponse
}

interface DogApiService {

    @GET("breeds/image/random")
    suspend fun getRandomDog(): DogResponse

    @GET("breed/{breed}/images/random")
    suspend fun getRandomDogByBreed(
        @Path("breed") breed: String
    ): DogResponse

    @GET("breeds/list/all")
    suspend fun getAllBreeds(): DogBreedsResponse
}