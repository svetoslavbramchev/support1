package com.support.play.module.foundation.config.event

import com.support.play.module.foundation.base.SessionLibAdvanceBaseViewModel
import com.support.play.module.foundation.base.SessionLibViewIntent
import com.support.play.module.foundation.config.model.SessionLibConfig
import com.support.play.module.presentation.chest.model.SessionLibChestConfig
import com.support.play.module.presentation.giveaway.model.SessionLibGiveAwayConfig
import com.support.play.module.presentation.newappslist.model.SessionLibNewAppsConfig


internal sealed class SessionLibConfigEvent : SessionLibViewIntent {

    data object RequestSessionLibConfig : SessionLibConfigEvent()
    data class ResponseSessionLibConfig(val sessionLibConfig: SessionLibConfig?) :
        SessionLibConfigEvent()

    data object RequestNewAppsConfig : SessionLibConfigEvent()
    data class ResponseNewAppsConfig(val newAppsConfig: SessionLibNewAppsConfig?) :
        SessionLibConfigEvent()

    data class RequestChestConfig(val fetchData: Boolean = false) : SessionLibConfigEvent()
    data class ResponseChestConfig(val chestConfig: SessionLibChestConfig?) :
        SessionLibConfigEvent()

    data class RequestGiveAwayConfig(val fetchData: Boolean = false) : SessionLibConfigEvent()
    data class ResponseGiveAwayConfig(val giveAwayConfig: SessionLibGiveAwayConfig?) :
        SessionLibConfigEvent()

    data class ErrorSessionLibConfig(
        val loadingType: SessionLibAdvanceBaseViewModel.LoadingType, val errorMessage: String
    ) : SessionLibConfigEvent()

    data object Empty : SessionLibConfigEvent()
}