package com.sepfol.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sepfol.app.data.preferences.AppPreferencesRepository
import com.sepfol.app.data.preferences.LiquidColor
import com.sepfol.app.data.preferences.SepFolTheme
import com.sepfol.app.data.preferences.ThemeMode
import com.sepfol.app.data.preferences.WorkspaceType
import com.sepfol.app.domain.model.TimerMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MainAppUiState(
    val activeWorkspace: WorkspaceType = WorkspaceType.FILES,
    val currentTheme: SepFolTheme = SepFolTheme.INDIGO,
    val liquidGlassColor: LiquidColor = LiquidColor.VIOLET,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val geminiApiKey: String = "",
    // Study Timer State
    val isTimerRunning: Boolean = false,
    val timerElapsedSeconds: Int = 0,
    val timerMode: TimerMode = TimerMode.STOPWATCH,
    val timerTargetSeconds: Int = 1500, // 25 minutes default for Pomodoro
    val isTimerVisible: Boolean = false
)

sealed interface MainAppSideEffect {
    data class ShowSnackbar(val message: String) : MainAppSideEffect
    data class TimerFinished(val mode: TimerMode) : MainAppSideEffect
    data object TriggerHaptic : MainAppSideEffect
}

class MainAppViewModel(
    private val prefsRepository: AppPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainAppUiState())
    val uiState: StateFlow<MainAppUiState> = _uiState.asStateFlow()

    private val _sideEffect = Channel<MainAppSideEffect>(Channel.BUFFERED)
    val sideEffect: Flow<MainAppSideEffect> = _sideEffect.receiveAsFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            combine(
                prefsRepository.activeWorkspace,
                prefsRepository.currentTheme,
                prefsRepository.liquidGlassColor,
                prefsRepository.themeMode,
                prefsRepository.geminiApiKey
            ) { workspace, theme, liquid, mode, apiKey ->
                _uiState.update { current ->
                    current.copy(
                        activeWorkspace = workspace,
                        currentTheme = theme,
                        liquidGlassColor = liquid,
                        themeMode = mode,
                        geminiApiKey = apiKey
                    )
                }
            }.collect {}
        }
    }

    fun setActiveWorkspace(workspace: WorkspaceType) {
        viewModelScope.launch {
            prefsRepository.setActiveWorkspace(workspace)
        }
    }

    fun setTheme(theme: SepFolTheme) {
        viewModelScope.launch {
            prefsRepository.setCurrentTheme(theme)
        }
    }

    fun setLiquidGlassColor(color: LiquidColor) {
        viewModelScope.launch {
            prefsRepository.setLiquidGlassColor(color)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepository.setThemeMode(mode)
        }
    }

    fun setGeminiApiKey(apiKey: String) {
        viewModelScope.launch {
            prefsRepository.setGeminiApiKey(apiKey.trim())
            _sideEffect.send(MainAppSideEffect.ShowSnackbar("Gemini API Key saved securely"))
        }
    }

    fun toggleTimerVisibility() {
        _uiState.update { it.copy(isTimerVisible = !it.isTimerVisible) }
    }

    fun setTimerVisible(visible: Boolean) {
        _uiState.update { it.copy(isTimerVisible = visible) }
    }

    fun setTimerMode(mode: TimerMode) {
        pauseTimer()
        _uiState.update {
            it.copy(
                timerMode = mode,
                timerElapsedSeconds = if (mode == TimerMode.POMODORO) it.timerTargetSeconds else 0
            )
        }
    }

    fun setPomodoroTargetMinutes(minutes: Int) {
        val targetSecs = minutes.coerceIn(1, 180) * 60
        _uiState.update {
            it.copy(
                timerTargetSeconds = targetSecs,
                timerElapsedSeconds = if (it.timerMode == TimerMode.POMODORO && !it.isTimerRunning) targetSecs else it.timerElapsedSeconds
            )
        }
    }

    fun toggleTimer() {
        if (_uiState.value.isTimerRunning) {
            pauseTimer()
        } else {
            startTimer()
        }
    }

    fun resetTimer() {
        pauseTimer()
        _uiState.update {
            it.copy(
                timerElapsedSeconds = if (it.timerMode == TimerMode.POMODORO) it.timerTargetSeconds else 0,
                isTimerRunning = false
            )
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(isTimerRunning = true) }

        timerJob = viewModelScope.launch {
            while (isActive && _uiState.value.isTimerRunning) {
                delay(1000L)
                val currentState = _uiState.value
                when (currentState.timerMode) {
                    TimerMode.STOPWATCH -> {
                        _uiState.update { it.copy(timerElapsedSeconds = it.timerElapsedSeconds + 1) }
                    }
                    TimerMode.POMODORO -> {
                        if (currentState.timerElapsedSeconds > 1) {
                            _uiState.update { it.copy(timerElapsedSeconds = it.timerElapsedSeconds - 1) }
                        } else {
                            // Pomodoro Finished
                            _uiState.update { it.copy(timerElapsedSeconds = 0, isTimerRunning = false) }
                            _sideEffect.send(MainAppSideEffect.TimerFinished(TimerMode.POMODORO))
                            _sideEffect.send(MainAppSideEffect.ShowSnackbar("Pomodoro study session complete! Take a break."))
                            break
                        }
                    }
                }
            }
        }
    }

    private fun pauseTimer() {
        timerJob?.cancel()
        timerJob = null
        _uiState.update { it.copy(isTimerRunning = false) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
