package com.muhasib.network.utils

import com.muhasib.network.models.BaseResponse
import com.muhasib.network.models.NetworkClientConfig
import com.muhasib.shared.network.ResponseResult
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlin.text.orEmpty


inline fun <reified T> HttpResponse.toResponseRequest(json: Json = NetworkClientConfig.jsonConfig) : Flow<ResponseResult<T>> = flow {
    val body = bodyAsText()
    val raw = body.safeDecode<String>().orEmpty().ifBlank { body }
    val result = runCatching {

        if(status.isSuccess()){
           val base = json.parseApiResponse<T>(raw, true)
            base.data?.let {
                ResponseResult.Success(it)
            }?: ResponseResult.Error(
                message = base.message.orEmpty(),
                code = status.value
            )
        }else{
           val error = json.decodeFromString<BaseResponse<Nothing>>(raw)
            ResponseResult.Error(
                message = error.message,
                code = status.value
            )
        }

    }.getOrElse {  throwable ->
        throwable.printStackTrace()
        val message = when{
            throwable  is ResponseException -> throwable.response.status.description
            else -> throwable.message.orEmpty()
        }
        ResponseResult.Error(
            message = message,
            code = status.value
        )
    }

    emit(result)
}


inline fun <reified T> String.safeDecode(): T? {
    if (isBlank()) return null
    return try {
        NetworkClientConfig.jsonConfig.decodeFromString<T>(this)
    } catch (e: Exception) {
        null
    }
}

inline fun <reified T> Json.parseApiResponse(
    raw : String,
    statusCode : Boolean
) : BaseResponse<T>{

    val element = parseToJsonElement(raw)

    return when(element){

        is JsonArray -> BaseResponse(
            status = statusCode,
            data =  decodeFromJsonElement(element)
        )
        is JsonObject -> decodeFromJsonElement(element)
        else -> throw IllegalStateException("Unsupported JSON root")
    }
}
