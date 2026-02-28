package com.muhasib.network

import com.muhasib.network.models.NetworkClientConfig
import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.url
import io.ktor.http.Headers
import io.ktor.serialization.kotlinx.json.json

abstract class BaseClient(
    private val baseUrl: String
) {

    protected val client: HttpClient = HttpClient {

        defaultRequest {
            url(baseUrl)
        }

        install(ContentNegotiation) {
            json(
                NetworkClientConfig.jsonConfig
            )
        }

        install(Logging) {
            logger = Logger.SIMPLE
            level = LogLevel.ALL
        }

        install(HttpTimeout) {
            requestTimeoutMillis = 300_000
            connectTimeoutMillis = 300_000
            socketTimeoutMillis = 300_000
        }

        expectSuccess = false
    }


    fun HttpRequestBuilder.addHeadersFromConfig(){

        NetworkClientConfig.addHeader?.let { addHeaders ->
            headers.appendAll(Headers.build { addHeaders() })
        }
    }


    suspend fun get(
        path: String,
        params: Map<String, String> = emptyMap(),
        headers: Map<String, String> = emptyMap()
    ) = client.get {
        url("$baseUrl$path")
        params.forEach { (k, v) -> parameter(k, v) }
        headers.forEach { (k, v) -> header(k, v) }
        this.addHeadersFromConfig()
    }

}