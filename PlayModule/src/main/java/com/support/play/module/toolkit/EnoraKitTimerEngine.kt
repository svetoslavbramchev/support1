package com.support.play.module.toolkit

import com.support.play.module.presentation.vault.model.EnoraKitVaultItem
import com.support.play.module.presentation.rewardcenter.model.EnoraKitRewardCenterConfig

internal sealed class EnoraKitTimerEngine {

    data class Chest(val chestItem: EnoraKitVaultItem) : EnoraKitTimerEngine()

    data class Giveaway(val config: EnoraKitRewardCenterConfig) : EnoraKitTimerEngine()
}