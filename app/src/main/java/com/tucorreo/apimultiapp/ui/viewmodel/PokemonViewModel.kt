package com.tucorreo.apimultiapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tucorreo.apimultiapp.data.model.PokemonDetail
import com.tucorreo.apimultiapp.data.model.PokemonItem
import com.tucorreo.apimultiapp.data.model.PokemonListResponse
import com.tucorreo.apimultiapp.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}

class PokemonViewModel : ViewModel() {

    private val repository = PokemonRepository()

    private val _pokemonList = MutableStateFlow<UiState<PokemonListResponse>>(UiState.Loading)
    val pokemonList: StateFlow<UiState<PokemonListResponse>> = _pokemonList

    private val _pokemonDetail = MutableStateFlow<UiState<PokemonDetail>>(UiState.Loading)
    val pokemonDetail: StateFlow<UiState<PokemonDetail>> = _pokemonDetail

    private val _allPokemons = MutableStateFlow<List<PokemonItem>>(emptyList())
    val allPokemons: StateFlow<List<PokemonItem>> = _allPokemons

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore

    private val _totalCount = MutableStateFlow(0)
    val totalCount: StateFlow<Int> = _totalCount

    private var currentOffset = 0
    private val pageSize = 20

    init {
        fetchPokemonList()
    }

    fun fetchPokemonList() {
        viewModelScope.launch {
            _pokemonList.value = UiState.Loading
            currentOffset = 0
            val result = repository.getPokemonList(limit = pageSize, offset = 0)
            if (result.isSuccess) {
                val data = result.getOrNull()!!
                _allPokemons.value = data.results
                _totalCount.value = data.count
                _pokemonList.value = UiState.Success(data)
                currentOffset = pageSize
            } else {
                _pokemonList.value = UiState.Error(result.exceptionOrNull()?.message ?: "Error desconocido")
            }
        }
    }

    fun loadMorePokemons() {
        if (_isLoadingMore.value) return
        viewModelScope.launch {
            _isLoadingMore.value = true
            val result = repository.getPokemonList(limit = pageSize, offset = currentOffset)
            if (result.isSuccess) {
                val newPokemons = result.getOrNull()!!.results
                _allPokemons.value = _allPokemons.value + newPokemons
                currentOffset += pageSize
            }
            _isLoadingMore.value = false
        }
    }

    fun fetchPokemonDetail(name: String) {
        viewModelScope.launch {
            _pokemonDetail.value = UiState.Loading
            val result = repository.getPokemonDetail(name)
            _pokemonDetail.value = if (result.isSuccess) {
                UiState.Success(result.getOrNull()!!)
            } else {
                UiState.Error(result.exceptionOrNull()?.message ?: "Error")
            }
        }
    }
}