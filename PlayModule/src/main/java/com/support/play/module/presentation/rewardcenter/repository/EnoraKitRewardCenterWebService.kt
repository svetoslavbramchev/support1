package com.support.play.module.presentation.rewardcenter.repository


import com.support.play.module.foundation.netcore.EnoraKitWebEndpoints
import com.support.play.module.foundation.netcore.payload.EnoraKitCoreObjectModel
import com.support.play.module.presentation.rewardcenter.model.EnoraKitInviteScreen
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenterConfig
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

internal interface EnoraKitRewardCenterWebService {

    @POST(EnoraKitWebEndpoints.GET_GIVEAWAY_CONFIG)
    suspend fun getGiveAwayConfiguration(@Body params: MutableMap<String, Any>?): Response<EnoraKitCoreObjectModel<EnoraKitRewardCenterConfig>>

    @POST(EnoraKitWebEndpoints.GET_MY_REFERRALS)
    suspend fun getMyReferralsPageDetails(@Body params: MutableMap<String, Any>?): Response<EnoraKitCoreObjectModel<EnoraKitInviteScreen>>
}