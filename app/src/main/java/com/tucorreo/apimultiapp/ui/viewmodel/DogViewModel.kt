package com.tucorreo.apimultiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tucorreo.apimultiapp.data.model.DogResponse
import com.tucorreo.apimultiapp.data.repository.DogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DogViewModel : ViewModel() {

    private val repository = DogRepository()

    private val _dog = MutableStateFlow<UiState<DogResponse>>(UiState.Loading)
    val dog: StateFlow<UiState<DogResponse>> = _dog

    private val _breeds = MutableStateFlow<List<String>>(emptyList())
    val breeds: StateFlow<List<String>> = _breeds

    private val _selectedBreed = MutableStateFlow<String?>(null)
    val selectedBreed: StateFlow<String?> = _selectedBreed

    init {
        fetchRandomDog()
        fetchAllBreeds()
    }

    fun fetchRandomDog() {
        viewModelScope.launch {
            _dog.value = UiState.Loading
            val result = repository.getRandomDog()
            _dog.value = if (result.isSuccess) {
                UiState.Success(result.getOrNull()!!)
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Error")
            }
        }
    }

    fun fetchDogByBreed(breed: String) {
        viewModelScope.launch {
            _selectedBreed.value = breed
            _dog.value = UiState.Loading
            val result = repository.getRandomDogByBreed(breed)
            _dog.value = if (result.isSuccess) {
                UiState.Success(result.getOrNull()!!)
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Error")
            }
        }
    }

    private fun fetchAllBreeds() {
        viewModelScope.launch {
            val result = repository.getAllBreeds()
            if (result.isSuccess) {
                _breeds.value = result.getOrNull()!!.message.keys.toList().sorted()
            }
        }
    }
}