package com.tucorreo.apimultiapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tucorreo.apimultiapp.ui.components.CharacterCard
import com.tucorreo.apimultiapp.ui.viewmodel.RickMortyViewModel
import com.tucorreo.apimultiapp.ui.viewmodel.UiState

@Composable
fun RickMortyScreen(viewModel: RickMortyViewModel = viewModel()) {

    val uiState by viewModel.characters.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "🛸 Rick & Morty",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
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
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    items(state.data) { character ->
                        CharacterCard(character = character)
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
                        Button(onClick = { viewModel.fetchCharacters() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }
}