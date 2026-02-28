package com.muhasib.data.datasource.remote

import com.muhasib.data.endpoints.TEST_END_POINT
import com.muhasib.network.NetworkClient
import com.muhasib.shared.network.ResponseResult
import com.muhasib.network.utils.toResponseRequest
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.net.SocketTimeoutException
import java.nio.channels.UnresolvedAddressException

interface TestDatasource {


    suspend fun getTestData(): Flow<ResponseResult<String>>


}


class TestDataSourceImpl : TestDatasource {
    override suspend fun getTestData(): Flow<ResponseResult<String>> = runSafe {
        NetworkClient.ModularizationClient.get(TEST_END_POINT).toResponseRequest()
    }
}


inline fun <T> runSafe(
    crossinline block: suspend () -> Flow<ResponseResult<T>>,
): Flow<ResponseResult<T>> = flow {
    try {
        block().collect { emit(it) }
    } catch (e: Exception) {
        when (e) {
            is SocketTimeoutException, is HttpRequestTimeoutException, is UnresolvedAddressException -> {
                emit(ResponseResult.Error("error", -1))
            }

            else -> throw e
        }
    }
}.flowOn(Dispatchers.IO)