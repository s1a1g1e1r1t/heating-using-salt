package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ThermalContent
import com.example.data.ThermalRepository
import com.example.domain.ThermalCalculator
import com.example.localization.AppLanguage
import com.example.localization.stringsFor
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
    val appLanguage: AppLanguage = AppLanguage.UK,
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

    private data class UiExtras(
        val darkMode: Boolean?,
        val language: AppLanguage,
        val cursorTempC: Double,
        val snackbar: String?
    )

    val uiState: StateFlow<ThermalUiState> = combine(
        _input,
        repository.savedPresets,
        repository.guideCheckedIds,
        repository.safetyCheckedIds,
        combine(
            repository.darkModeOverride,
            repository.appLanguageCode,
            _formulaCursorTemp,
            _snackbar
        ) { dark, langCode, cursor, msg ->
            UiExtras(dark, AppLanguage.fromCode(langCode), cursor, msg)
        }
    ) { input, presets, guideChecked, safetyChecked, extras ->
        ThermalUiState(
            input = input,
            result = ThermalCalculator.calculate(input),
            savedPresets = presets,
            guideCheckedIds = guideChecked,
            safetyCheckedIds = safetyChecked,
            darkModeOverride = extras.darkMode,
            appLanguage = extras.language,
            formulaCursorTempC = extras.cursorTempC,
            snackbarMessage = extras.snackbar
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
        val s = stringsFor(uiState.value.appLanguage)
        val rawName = (customName ?: currentInput.presetName).trim()
        val name = if (rawName.isEmpty()) {
            "${s.defaultRoomNamePrefix} ${currentInput.roomAreaM2.toInt()} ${s.unitM2}"
        } else {
            rawName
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
            _snackbar.value = s.msgSavedPreset(name)
        }
    }

    fun loadPreset(preset: SavedCalculation) {
        val s = stringsFor(uiState.value.appLanguage)
        _input.value = preset.input
        _snackbar.value = s.msgLoadedPreset(preset.name)
    }

    fun deletePreset(id: String) {
        val s = stringsFor(uiState.value.appLanguage)
        viewModelScope.launch {
            repository.deletePreset(id)
            _snackbar.value = s.msgDeletedPreset
        }
    }

    fun resetDefaults() {
        val s = stringsFor(uiState.value.appLanguage)
        _input.value = HeatingInput(presetName = s.defaultPresetName)
        _snackbar.value = s.msgResetDefaults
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

    fun toggleLanguage() {
        val next = uiState.value.appLanguage.toggled()
        viewModelScope.launch {
            repository.setLanguageCode(next.code)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setLanguageCode(language.code)
        }
    }

    fun clearSnackbar() {
        _snackbar.value = null
    }
}
