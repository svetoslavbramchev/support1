package com.support.playlib.netcore.domain




import com.support.playlib.netcore.data.BaseApiResponse
import com.support.playlib.netcore.data.ObjectBaseModel
import com.support.playlib.netcore.model.AppConfig
import com.support.playlib.netcore.model.SessionInfo
import com.support.playlib.netcore.model.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlin.coroutines.CoroutineContext

class GeneralRepository(val repo: GeneralApiService): BaseApiResponse(), CoroutineScope {

    suspend fun versionCheck(
        param: MutableMap<String, Any>
    ): Flow<ObjectBaseModel<AppConfig>?> {
        return flow<ObjectBaseModel<AppConfig>?> {
            kotlin.runCatching {
                emit(safeApiCall { repo.versionCheck(param) })
            }
        }.flowOn(coroutineContext)
    }


    suspend fun registerDevice(
        param: MutableMap<String, Any>,
        dispatcher: CoroutineContext,
    ): Flow<ObjectBaseModel<SessionInfo>?> {
        return flow<ObjectBaseModel<SessionInfo>?> {
            kotlin.runCatching {
                emit(safeApiCall { repo.registerDevice(param) })
            }
        }.flowOn(dispatcher)
    }

    fun getUser(
        param: MutableMap<String, Any>,
        dispatcher: CoroutineContext,
    ): Flow<ObjectBaseModel<User>?> {
        return flow<ObjectBaseModel<User>?> {
            kotlin.runCatching {
                emit(safeApiCall { repo.getUser(param) })
            }
        }.flowOn(dispatcher)
    }


    override val coroutineContext: CoroutineContext
        get() = Dispatchers.IO


}