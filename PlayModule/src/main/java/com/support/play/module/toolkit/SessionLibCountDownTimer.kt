package com.support.play.module.toolkit

import com.support.play.module.presentation.chest.model.SessionLibChestItem
import com.support.play.module.presentation.giveaway.model.SessionLibGiveAwayConfig

internal sealed class SessionLibCountDownTimer {

    data class Chest(val chestItem: SessionLibChestItem) : SessionLibCountDownTimer()

    data class Giveaway(val config: SessionLibGiveAwayConfig) : SessionLibCountDownTimer()
}