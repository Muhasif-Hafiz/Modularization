package com.muhasib.network.models

import io.ktor.http.HeadersBuilder
import kotlinx.serialization.json.Json

object NetworkClientConfig {


    var jsonConfig : Json = Json {
        prettyPrint = true
        isLenient = true
        ignoreUnknownKeys = true

    }


    internal var addHeader : (HeadersBuilder.()->Unit)?= null



    fun addHeader(block: HeadersBuilder.()->Unit){
        addHeader = block
    }
}