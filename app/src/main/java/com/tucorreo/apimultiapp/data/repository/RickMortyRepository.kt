package com.tucorreo.apimultiapp.data.repository

import com.tucorreo.apimultiapp.data.model.CharacterResponse
import com.tucorreo.apimultiapp.data.remote.RetrofitInstance

class RickMortyRepository {

    private val api = RetrofitInstance.rickMortyApi

    suspend fun getCharacters(): Result<CharacterResponse> {
        return try {
            Result.success(api.getCharacters())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}