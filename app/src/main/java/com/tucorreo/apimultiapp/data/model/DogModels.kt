package com.tucorreo.apimultiapp.data.model

data class DogResponse(
    val message: String,
    val status: String
)

data class DogBreedsResponse(
    val message: Map<String, List<String>>,
    val status: String
)