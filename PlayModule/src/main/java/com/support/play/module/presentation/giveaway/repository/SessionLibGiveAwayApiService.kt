package com.support.play.module.presentation.giveaway.repository


import com.support.play.module.foundation.network.SessionLibApiEndpoints
import com.support.play.module.foundation.network.data.SessionLibObjectBaseModel
import com.support.play.module.presentation.giveaway.model.SessionLibReferralsPage
import com.support.play.module.presentation.giveaway.model.SessionLibGiveAwayConfig
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

internal interface SessionLibGiveAwayApiService {

    @POST(SessionLibApiEndpoints.GET_GIVEAWAY_CONFIG)
    suspend fun getGiveAwayConfiguration(@Body params: MutableMap<String, Any>?): Response<SessionLibObjectBaseModel<SessionLibGiveAwayConfig>>

    @POST(SessionLibApiEndpoints.GET_MY_REFERRALS)
    suspend fun getMyReferralsPageDetails(@Body params: MutableMap<String, Any>?): Response<SessionLibObjectBaseModel<SessionLibReferralsPage>>
}