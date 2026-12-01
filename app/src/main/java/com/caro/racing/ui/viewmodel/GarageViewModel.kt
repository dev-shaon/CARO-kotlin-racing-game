package com.caro.racing.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.caro.racing.data.model.Part
import com.caro.racing.data.model.PartCategory
import com.caro.racing.data.model.PlayerProgress
import com.caro.racing.data.model.PurchaseResult
import com.caro.racing.data.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class GarageTab { CARS, PARTS }

data class GarageUiState(
    val previewCarId: Int,
    val tab: GarageTab = GarageTab.CARS,
    val category: PartCategory = PartCategory.ENGINE
)

class GarageViewModel(private val repo: GameRepository) : ViewModel() {
    val progress: StateFlow<PlayerProgress> = repo.progress
    private val _ui = MutableStateFlow(GarageUiState(previewCarId = repo.progress.value.selectedCarId))
    val ui: StateFlow<GarageUiState> = _ui.asStateFlow()

    fun preview(id: Int) { _ui.value = _ui.value.copy(previewCarId = id) }
    fun setTab(t: GarageTab) { _ui.value = _ui.value.copy(tab = t) }
    fun setCategory(c: PartCategory) { _ui.value = _ui.value.copy(category = c) }

    fun buyPreviewCar(): String = when (repo.buyCar(_ui.value.previewCarId)) {
        PurchaseResult.SUCCESS -> "Car unlocked!"
        PurchaseResult.NOT_ENOUGH -> "Not enough diamonds"
        else -> "Already owned"
    }

    fun selectPreviewCar(): String =
        if (repo.selectCar(_ui.value.previewCarId)) "Car selected" else "Unlock this car first"

    fun buyPart(part: Part): String = when (repo.buyPart(part)) {
        PurchaseResult.SUCCESS -> "${part.name} purchased"
        PurchaseResult.NOT_ENOUGH -> "Not enough diamonds"
        else -> "Already owned"
    }

    fun equip(part: Part): String =
        if (repo.equipPart(_ui.value.previewCarId, part) == PurchaseResult.SUCCESS) "${part.name} equipped"
        else "Unlock this car first"

    fun unequip(part: Part) = repo.unequipPart(_ui.value.previewCarId, part)
}
