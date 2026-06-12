package com.tucorreo.apimultiapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PokemonDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pokemons: List<PokemonEntity>)

    @Query("SELECT * FROM pokemon_table")
    suspend fun getAllPokemons(): List<PokemonEntity>

    @Query("DELETE FROM pokemon_table")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM pokemon_table")
    suspend fun getCount(): Int
}