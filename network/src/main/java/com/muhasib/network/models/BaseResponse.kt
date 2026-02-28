package com.muhasib.network.models

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class BaseResponse<T>(
    val status : Boolean,
    val error : JsonElement? = null,
    val message: String = "",
    val data: T? = null,
)