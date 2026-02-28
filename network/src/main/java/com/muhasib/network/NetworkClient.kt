package com.muhasib.network

sealed class NetworkClient(baseUrl : String) : BaseClient(baseUrl){

    object PokemonClient : NetworkClient("https://pokemon.com/")
    object DoremonClient : NetworkClient("https://doremon.com/")
    object ModularizationClient : NetworkClient("")
}