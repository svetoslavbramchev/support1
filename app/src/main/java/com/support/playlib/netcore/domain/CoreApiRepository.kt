package com.support.playlib.netcore.domain




import com.support.playlib.netcore.data.CoreApiResult
import com.support.playlib.netcore.data.CoreObjectEntity
import com.support.playlib.netcore.model.AppConfig
import com.support.playlib.netcore.model.SessionInfo
import com.support.playlib.netcore.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlin.coroutines.CoroutineContext

class CoreApiRepository(val repo: CoreApiService): CoreApiResult(), CoroutineScope {

    suspend fun versionCheck(
        param: MutableMap<String, Any>
    ): Flow<CoreObjectEntity<AppConfig>?> {
        return flow<CoreObjectEntity<AppConfig>?> {
            kotlin.runCatching {
                emit(safeApiCall { repo.versionCheck(param) })
            }
        }.flowOn(coroutineContext)
    }


    suspend fun registerDevice(
        param: MutableMap<String, Any>,
        dispatcher: CoroutineContext,
    ): Flow<CoreObjectEntity<SessionInfo>?> {
        return flow<CoreObjectEntity<SessionInfo>?> {
            kotlin.runCatching {
                emit(safeApiCall { repo.registerDevice(param) })
            }
        }.flowOn(dispatcher)
    }

    fun getUser(
        param: MutableMap<String, Any>,
        dispatcher: CoroutineContext,
    ): Flow<CoreObjectEntity<User>?> {
        return flow<CoreObjectEntity<User>?> {
            kotlin.runCatching {
                emit(safeApiCall { repo.getUser(param) })
            }
        }.flowOn(dispatcher)
    }


    override val coroutineContext: CoroutineContext
        get() = Dispatchers.IO


}