package com.muhasib.shared.network

sealed class ResponseResult<out T>{

    data class Success<T>(val data : T) : ResponseResult<T>()
    data class Error<T>(val message : String, val code : Int) : ResponseResult<T>()
    data class Loading<T>(val isLoading : Boolean) : ResponseResult<T>()
}

suspend fun  <T>ResponseResult<T>.withSuccess(block : suspend(ResponseResult.Success<T>) ->Unit){
   if(this is ResponseResult.Success) block(this)
}
suspend fun <T> ResponseResult<T>.withError(block : suspend(ResponseResult.Error<T>)-> Unit){
    if(this is ResponseResult.Error) block(this)
}