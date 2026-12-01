package com.caro.racing.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.caro.racing.data.model.PlayerProgress
import com.caro.racing.data.repository.GameRepository
import kotlinx.coroutines.flow.StateFlow

/** Shared by Menu, Map select and Level select. */
class HomeViewModel(private val repo: GameRepository) : ViewModel() {
    val progress: StateFlow<PlayerProgress> = repo.progress

    fun canClaimDaily(p: PlayerProgress) = p.lastDailyDay != repo.today()

    fun claimDaily(): Int = repo.claimDaily()
}
