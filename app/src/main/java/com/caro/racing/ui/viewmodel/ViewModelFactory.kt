package com.caro.racing.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.caro.racing.data.repository.GameRepository

class AppViewModelFactory(
    private val repo: GameRepository,
    private val levelId: Int = 1
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(repo) as T
        modelClass.isAssignableFrom(GarageViewModel::class.java) -> GarageViewModel(repo) as T
        modelClass.isAssignableFrom(RaceViewModel::class.java) -> RaceViewModel(repo, levelId) as T
        else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
