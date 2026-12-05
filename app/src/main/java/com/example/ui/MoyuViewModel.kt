package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RelaxHapticEngine
import com.example.audio.RelaxSoundEngine
import com.example.data.MoyuPreferences
import com.example.data.MoyuPreferencesRepository
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionStats(
  val totalChillActions: Int = 0,
  val woodfishTaps: Int = 0,
  val bubblesPopped: Int = 0,
  val fishPetted: Int = 0,
  val zenStrokes: Int = 0,
)

class MoyuViewModel(application: Application) : AndroidViewModel(application) {
  private val prefsRepo = MoyuPreferencesRepository(application)
  val soundEngine = RelaxSoundEngine()
  private val hapticEngine = RelaxHapticEngine(application)

  val preferences: StateFlow<MoyuPreferences> =
    prefsRepo.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = MoyuPreferences(),
    )

  private val _sessionStats = MutableStateFlow(SessionStats())
  val sessionStats: StateFlow<SessionStats> = _sessionStats.asStateFlow()

  private val _isBossMode = MutableStateFlow(false)
  val isBossMode: StateFlow<Boolean> = _isBossMode.asStateFlow()

  fun toggleBossMode() {
    _isBossMode.update { !it }
  }

  fun exitBossMode() {
    _isBossMode.value = false
  }

  fun toggleSound() {
    val next = !preferences.value.soundEnabled
    viewModelScope.launch { prefsRepo.setSoundEnabled(next) }
  }

  fun toggleHaptics() {
    val next = !preferences.value.hapticsEnabled
    if (next) {
      hapticEngine.vibrateBubblePop(true)
    }
    viewModelScope.launch { prefsRepo.setHapticsEnabled(next) }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepo.setThemeMode(mode) }
  }

  fun setWoodfishPhraseIndex(index: Int) {
    viewModelScope.launch { prefsRepo.setWoodfishPhraseIndex(index) }
  }

  fun recordWoodfishTap(fromUser: Boolean = true) {
    val prefs = preferences.value
    soundEngine.playWoodblock(prefs.soundEnabled)
    if (fromUser) {
      hapticEngine.vibrateWoodfish(prefs.hapticsEnabled)
    }
    _sessionStats.update {
      it.copy(
        totalChillActions = it.totalChillActions + 1,
        woodfishTaps = it.woodfishTaps + 1,
      )
    }
  }

  fun recordBubblePop() {
    val prefs = preferences.value
    soundEngine.playBubblePop(prefs.soundEnabled)
    hapticEngine.vibrateBubblePop(prefs.hapticsEnabled)
    _sessionStats.update {
      it.copy(
        totalChillActions = it.totalChillActions + 1,
        bubblesPopped = it.bubblesPopped + 1,
      )
    }
  }

  fun recordBubbleSheetCleared() {
    val prefs = preferences.value
    soundEngine.playChime(prefs.soundEnabled)
    hapticEngine.vibrateFishPet(prefs.hapticsEnabled)
  }

  fun recordFishPet(bonus: Int = 1) {
    val prefs = preferences.value
    soundEngine.playWaterPlink(prefs.soundEnabled)
    hapticEngine.vibrateFishPet(prefs.hapticsEnabled)
    _sessionStats.update {
      it.copy(
        totalChillActions = it.totalChillActions + bonus,
        fishPetted = it.fishPetted + 1,
      )
    }
  }

  fun recordWaterRipple() {
    val prefs = preferences.value
    soundEngine.playWaterPlink(prefs.soundEnabled)
    hapticEngine.vibrateWaterRipple(prefs.hapticsEnabled)
  }

  fun recordZenStroke() {
    hapticEngine.vibrateWaterRipple(preferences.value.hapticsEnabled)
    _sessionStats.update {
      it.copy(
        totalChillActions = it.totalChillActions + 1,
        zenStrokes = it.zenStrokes + 1,
      )
    }
  }

  fun recordZenClear() {
    val prefs = preferences.value
    soundEngine.playChime(prefs.soundEnabled)
    hapticEngine.vibrateSandClear(prefs.hapticsEnabled)
  }
}
