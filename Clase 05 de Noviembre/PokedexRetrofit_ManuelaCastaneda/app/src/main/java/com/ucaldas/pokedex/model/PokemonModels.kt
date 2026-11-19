package com.ucaldas.pokedex.model

data class PokemonItem(val name: String, val url: String)

data class PokemonListResponse(val results: List<PokemonItem>)

data class PokemonSprites(val front_default: String?)

data class PokemonDetail(val sprites: PokemonSprites)

data class PokemonCard(val name: String, val imageUrl: String?)
