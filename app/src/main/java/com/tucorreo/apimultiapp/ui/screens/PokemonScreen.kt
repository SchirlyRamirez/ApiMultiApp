package com.tucorreo.apimultiapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tucorreo.apimultiapp.ui.components.PokemonCard
import com.tucorreo.apimultiapp.ui.viewmodel.PokemonViewModel
import com.tucorreo.apimultiapp.ui.viewmodel.UiState

@Composable
fun PokemonScreen(
    onPokemonClick: (String) -> Unit = {},
    viewModel: PokemonViewModel = viewModel()
) {
    val uiState by viewModel.pokemonList.collectAsState()
    val allPokemons by viewModel.allPokemons.collectAsState()
    val isLoadingMore by viewModel.isLoadingMore.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Detecta cuando llegamos al final de la lista
    val shouldLoadMore = remember {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            lastVisible >= totalItems - 3 && totalItems > 0
        }
    }

    LaunchedEffect(shouldLoadMore.value) {
        if (shouldLoadMore.value && searchQuery.isEmpty()) {
            viewModel.loadMorePokemons()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "🐾 Pokémon List",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Buscar Pokémon...") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            singleLine = true
        )

        when (val state = uiState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is UiState.Success -> {
                val filteredList = if (searchQuery.isEmpty()) {
                    allPokemons
                } else {
                    allPokemons.filter {
                        it.name.contains(searchQuery.trim(), ignoreCase = true)
                    }
                }

                Text(
                    text = "Mostrando ${filteredList.size} de $totalCount Pokémon",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                LazyColumn(state = listState) {
                    items(filteredList) { pokemon ->
                        PokemonCard(
                            pokemon = pokemon,
                            onClick = { onPokemonClick(pokemon.name) }
                        )
                    }
                    if (isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "😵 Error: ${state.message}", color = Color.Red)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.fetchPokemonList() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }
}