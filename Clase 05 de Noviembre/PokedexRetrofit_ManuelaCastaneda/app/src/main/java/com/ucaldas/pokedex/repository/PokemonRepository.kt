package com.ucaldas.pokedex.repository

import com.ucaldas.pokedex.model.PokemonCard
import kotlinx.coroutines.CancellationException

class PokemonRepository(private val api: PokemonApiService) {

    suspend fun getPokemonCards(): Result<List<PokemonCard>> = try {
        val list = api.getPokemonList()
        val cards = list.results.map { item ->
            val sprite = try {
                api.getPokemonDetail(item.name).sprites.front_default
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            PokemonCard(item.name, sprite)
        }
        Result.success(cards)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
