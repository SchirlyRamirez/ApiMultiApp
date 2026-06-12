package com.tucorreo.apimultiapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tucorreo.apimultiapp.ui.components.DogCard
import com.tucorreo.apimultiapp.ui.viewmodel.DogViewModel
import com.tucorreo.apimultiapp.ui.viewmodel.UiState

@Composable
fun DogScreen(viewModel: DogViewModel = viewModel()) {

    val uiState by viewModel.dog.collectAsState()
    val breeds by viewModel.breeds.collectAsState()
    val selectedBreed by viewModel.selectedBreed.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🐶 Perritos",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )

        // Selector de razas
        if (breeds.isNotEmpty()) {
            Text(
                text = "Selecciona una raza:",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(breeds) { breed ->
                    FilterChip(
                        selected = selectedBreed == breed,
                        onClick = { viewModel.fetchDogByBreed(breed) },
                        label = { Text(breed.replaceFirstChar { it.uppercase() }) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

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
                DogCard(imageUrl = state.data.message)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = {
                    if (selectedBreed != null) {
                        viewModel.fetchDogByBreed(selectedBreed!!)
                    } else {
                        viewModel.fetchRandomDog()
                    }
                }) {
                    Text("🔀 Otro perrito")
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
                        Button(onClick = { viewModel.fetchRandomDog() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }
}