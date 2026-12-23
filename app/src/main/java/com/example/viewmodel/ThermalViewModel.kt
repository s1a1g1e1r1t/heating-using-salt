package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ThermalContent
import com.example.data.ThermalRepository
import com.example.domain.ThermalCalculator
import com.example.model.ContainerOption
import com.example.model.HeatingInput
import com.example.model.HeatingResult
import com.example.model.InsulationLevel
import com.example.model.RecipeSource
import com.example.model.SaltMixtureType
import com.example.model.SavedCalculation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ThermalUiState(
    val input: HeatingInput = HeatingInput(),
    val result: HeatingResult = ThermalCalculator.calculate(HeatingInput()),
    val savedPresets: List<SavedCalculation> = emptyList(),
    val guideCheckedIds: Set<String> = emptySet(),
    val safetyCheckedIds: Set<String> = emptySet(),
    val darkModeOverride: Boolean? = null,
    val formulaCursorTempC: Double = 32.4,
    val snackbarMessage: String? = null
) {
    val isSafetyReady: Boolean
        get() = ThermalContent.preLaunchSafetyChecks
            .filter { it.isCritical }
            .all { it.id in safetyCheckedIds }

    val guideProgress: Float
        get() = if (ThermalContent.guideChecklist.isEmpty()) 0f
        else guideCheckedIds.size.toFloat() / ThermalContent.guideChecklist.size.toFloat()

    val safetyProgress: Float
        get() = if (ThermalContent.preLaunchSafetyChecks.isEmpty()) 0f
        else safetyCheckedIds.size.toFloat() / ThermalContent.preLaunchSafetyChecks.size.toFloat()
}

class ThermalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ThermalRepository(application.applicationContext)

    private val _input = MutableStateFlow(HeatingInput())
    private val _formulaCursorTemp = MutableStateFlow(32.4)
    private val _snackbar = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ThermalUiState> = combine(
        _input,
        repository.savedPresets,
        repository.guideCheckedIds,
        repository.safetyCheckedIds,
        combine(
            repository.darkModeOverride,
            _formulaCursorTemp,
            _snackbar
        ) { dark, cursor, msg -> Triple(dark, cursor, msg) }
    ) { input, presets, guideChecked, safetyChecked, extras ->
        ThermalUiState(
            input = input,
            result = ThermalCalculator.calculate(input),
            savedPresets = presets,
            guideCheckedIds = guideChecked,
            safetyCheckedIds = safetyChecked,
            darkModeOverride = extras.first,
            formulaCursorTempC = extras.second,
            snackbarMessage = extras.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThermalUiState()
    )

    fun updateArea(area: Double) {
        _input.update { it.copy(roomAreaM2 = area.coerceIn(6.0, 120.0)) }
    }

    fun updateCeilingHeight(height: Double) {
        _input.update { it.copy(ceilingHeightM = height.coerceIn(2.0, 4.0)) }
    }

    fun updateInsulation(level: InsulationLevel) {
        _input.update { it.copy(insulation = level) }
    }

    fun updateOutdoorTemp(tempC: Double) {
        _input.update { it.copy(outdoorTempC = tempC.coerceIn(-30.0, 10.0)) }
    }

    fun updateIndoorTemp(tempC: Double) {
        _input.update { it.copy(indoorTargetTempC = tempC.coerceIn(14.0, 26.0)) }
    }

    fun updateDuration(hours: Double) {
        _input.update { it.copy(durationHours = hours.coerceIn(1.0, 16.0)) }
    }

    fun updateSaltShare(fraction: Double) {
        _input.update { it.copy(saltShareFraction = fraction.coerceIn(0.15, 1.0)) }
    }

    fun updateSaltTempRange(minC: Double, maxC: Double) {
        val safeMin = minC.coerceIn(10.0, 40.0)
        val safeMax = maxC.coerceIn(safeMin + 5.0, 68.0)
        _input.update { it.copy(saltMinTempC = safeMin, saltMaxTempC = safeMax) }
    }

    fun updateMixtureType(type: SaltMixtureType) {
        _input.update { it.copy(mixtureType = type) }
    }

    fun updateContainerOption(option: ContainerOption) {
        _input.update { it.copy(containerOption = option) }
    }

    fun updateRecipeSource(source: RecipeSource) {
        _input.update { it.copy(recipeSource = source) }
    }

    fun updateHeadspace(fraction: Double) {
        _input.update { it.copy(headspaceFraction = fraction.coerceIn(0.12, 0.30)) }
    }

    fun updateStoveEfficiency(eff: Double) {
        _input.update { it.copy(stoveEfficiency = eff.coerceIn(0.40, 0.85)) }
    }

    fun updatePresetName(name: String) {
        _input.update { it.copy(presetName = name) }
    }

    fun updateFormulaCursorTemp(tempC: Double) {
        _formulaCursorTemp.value = tempC.coerceIn(10.0, 60.0)
    }

    fun saveCurrentPreset(customName: String? = null) {
        val currentInput = _input.value
        val result = ThermalCalculator.calculate(currentInput)
        val name = (customName ?: currentInput.presetName).trim().ifEmpty {
            "Кімната ${currentInput.roomAreaM2.toInt()} м²"
        }
        val preset = SavedCalculation(
            id = UUID.randomUUID().toString(),
            name = name,
            timestampMillis = System.currentTimeMillis(),
            input = currentInput.copy(presetName = name),
            requiredSaltKg = result.requiredSaltKg,
            totalEnergyKWh = result.totalEnergyKWh,
            containerCount = result.containerCount
        )
        viewModelScope.launch {
            repository.savePreset(preset)
            _snackbar.value = "Збережено: «$name»"
        }
    }

    fun loadPreset(preset: SavedCalculation) {
        _input.value = preset.input
        _snackbar.value = "Завантажено «${preset.name}»"
    }

    fun deletePreset(id: String) {
        viewModelScope.launch {
            repository.deletePreset(id)
            _snackbar.value = "Розрахунок видалено"
        }
    }

    fun resetDefaults() {
        _input.value = HeatingInput()
        _snackbar.value = "Параметри скинуто до типових"
    }

    fun toggleGuideCheck(itemId: String) {
        viewModelScope.launch {
            repository.toggleGuideCheck(itemId)
        }
    }

    fun toggleSafetyCheck(itemId: String) {
        viewModelScope.launch {
            repository.toggleSafetyCheck(itemId)
        }
    }

    fun resetSafetyChecks() {
        viewModelScope.launch {
            repository.resetSafetyChecks()
        }
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        viewModelScope.launch {
            repository.setDarkMode(!currentlyDark)
        }
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }
}
