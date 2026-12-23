package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.OggAudioPlayer
import com.example.data.OracleRepository
import com.example.model.AppLanguage
import com.example.model.OracleEntry
import com.example.model.OracleStage
import com.example.model.OracleUiState
import com.example.model.OrbImpulse
import com.example.sensor.ShakeSensorController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OracleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = OracleRepository(application)
    private val audioPlayer = OggAudioPlayer(application)
    private val sensorController = ShakeSensorController(application) { x, y, intensity ->
        handlePhysicalShake(x, y, intensity)
    }

    private val _uiState = MutableStateFlow(OracleUiState())
    val uiState: StateFlow<OracleUiState> = _uiState.asStateFlow()

    private var allEntries: List<OracleEntry> = emptyList()
    private val shuffleDeck = ArrayDeque<OracleEntry>()

    private var holdJob: Job? = null
    private var decayJob: Job? = null
    private var revealJob: Job? = null
    private var impulseSeq: Long = 0L
    private var isForeground: Boolean = true
    private var isTriggerLocked: Boolean = false

    init {
        viewModelScope.launch {
            val savedLang = repository.languageFlow.first()
            val savedMuted = repository.isMutedFlow.first()
            audioPlayer.setMuted(savedMuted)
            _uiState.update { it.copy(language = savedLang, isMuted = savedMuted) }
        }

        viewModelScope.launch {
            val loaded = repository.loadEntries()
            allEntries = loaded
            refillShuffleDeck()
            _uiState.update {
                it.copy(
                    isDatasetReady = loaded.isNotEmpty(),
                    totalAnswersCount = loaded.size
                )
            }
        }
    }

    fun onCatEyesGlow() {
        audioPlayer.playCatIntro()
    }

    fun onLoadingComplete() {
        if (_uiState.value.stage != OracleStage.Loading) return
        _uiState.update { it.copy(stage = OracleStage.Menu) }
    }

    fun onStartClicked() {
        audioPlayer.playStart()
        audioPlayer.duckForReveal(false)
        isTriggerLocked = false
        _uiState.update {
            it.copy(
                stage = OracleStage.Orb,
                shakeProgress = 0f,
                isHoldingOrb = false,
                revealPhase = 0f,
                repeatVisible = false
            )
        }
        if (isForeground) {
            sensorController.start()
        }
    }

    fun onRepeatClicked() {
        if (_uiState.value.stage != OracleStage.Answer) return
        audioPlayer.playRepeat()
        audioPlayer.duckForReveal(false)
        revealJob?.cancel()
        isTriggerLocked = false
        _uiState.update {
            it.copy(
                stage = OracleStage.Orb,
                shakeProgress = 0f,
                isHoldingOrb = false,
                revealPhase = 0f,
                repeatVisible = false
            )
        }
        if (isForeground) {
            sensorController.start()
        }
    }

    fun onNavigateBackToMenu() {
        val current = _uiState.value.stage
        if (current == OracleStage.Orb || current == OracleStage.Answer || current == OracleStage.Revealing) {
            sensorController.stop()
            holdJob?.cancel()
            decayJob?.cancel()
            revealJob?.cancel()
            audioPlayer.duckForReveal(false)
            isTriggerLocked = false
            _uiState.update {
                it.copy(
                    stage = OracleStage.Menu,
                    shakeProgress = 0f,
                    isHoldingOrb = false,
                    revealPhase = 0f,
                    repeatVisible = false
                )
            }
        }
    }

    fun onToggleLanguage() {
        val next = _uiState.value.language.toggled()
        _uiState.update { it.copy(language = next) }
        viewModelScope.launch { repository.saveLanguage(next) }
    }

    fun onToggleMute() {
        val next = !_uiState.value.isMuted
        audioPlayer.setMuted(next)
        _uiState.update { it.copy(isMuted = next) }
        viewModelScope.launch { repository.saveMuted(next) }
    }

    fun onOrbHoldChanged(holding: Boolean) {
        if (_uiState.value.stage != OracleStage.Orb || isTriggerLocked) return
        _uiState.update { it.copy(isHoldingOrb = holding) }

        if (holding) {
            decayJob?.cancel()
            audioPlayer.playGelChargePulse()
            holdJob?.cancel()
            holdJob = viewModelScope.launch {
                val tickMs = 16L
                while (true) {
                    val cur = _uiState.value
                    if (cur.stage != OracleStage.Orb || !cur.isHoldingOrb || isTriggerLocked) break
                    val nextProgress = (cur.shakeProgress + 0.016f).coerceAtMost(1f)
                    impulseSeq++
                    val jitterX = kotlin.math.sin(impulseSeq * 0.85f) * 0.35f
                    val jitterY = kotlin.math.cos(impulseSeq * 1.15f) * 0.35f
                    _uiState.update {
                        it.copy(
                            shakeProgress = nextProgress,
                            orbImpulse = OrbImpulse(jitterX, jitterY, impulseSeq)
                        )
                    }
                    if (nextProgress > 0.25f) {
                        audioPlayer.playGelChargePulse()
                    }
                    if (nextProgress >= 1f) {
                        triggerRevealSequence()
                        break
                    }
                    delay(tickMs)
                }
            }
        } else {
            holdJob?.cancel()
            startProgressDecay()
        }
    }

    private fun handlePhysicalShake(x: Float, y: Float, intensity: Float) {
        val state = _uiState.value
        if (state.stage != OracleStage.Orb || isTriggerLocked) return

        impulseSeq++
        val addedProgress = if (intensity > 0.18f) intensity * 0.16f else 0f
        val nextProgress = (state.shakeProgress + addedProgress).coerceAtMost(1f)

        _uiState.update {
            it.copy(
                shakeProgress = nextProgress,
                orbImpulse = OrbImpulse(x, y, impulseSeq)
            )
        }

        if (intensity > 0.28f) {
            audioPlayer.playGelChargePulse()
        }

        if (nextProgress >= 1f) {
            triggerRevealSequence()
        } else {
            startProgressDecay()
        }
    }

    private fun startProgressDecay() {
        decayJob?.cancel()
        decayJob = viewModelScope.launch {
            delay(480L)
            while (true) {
                val cur = _uiState.value
                if (cur.stage != OracleStage.Orb || cur.isHoldingOrb || isTriggerLocked) break
                val next = (cur.shakeProgress - 0.025f).coerceAtLeast(0f)
                _uiState.update { it.copy(shakeProgress = next) }
                if (next <= 0f) break
                delay(24L)
            }
        }
    }

    private fun triggerRevealSequence() {
        if (isTriggerLocked) return
        isTriggerLocked = true
        holdJob?.cancel()
        decayJob?.cancel()
        sensorController.stop()

        val nextEntry = drawNextAnswer()
        audioPlayer.playCrackShatter()

        _uiState.update {
            it.copy(
                stage = OracleStage.Revealing,
                isHoldingOrb = false,
                currentAnswer = nextEntry,
                revealPhase = 0f,
                repeatVisible = false
            )
        }

        revealJob?.cancel()
        revealJob = viewModelScope.launch {
            // Ripple (0..0.32) -> Crack (0.32..0.72) -> Vanish/Mist (0.72..1.0)
            val totalMs = 1350L
            val steps = 54
            val stepDelay = totalMs / steps
            for (i in 1..steps) {
                val p = i.toFloat() / steps
                _uiState.update { it.copy(revealPhase = p) }
                delay(stepDelay)
            }

            // Transition smoothly to spotlight Answer Reveal
            audioPlayer.duckForReveal(true)
            audioPlayer.playReveal()
            _uiState.update {
                it.copy(
                    stage = OracleStage.Answer,
                    revealPhase = 1f,
                    repeatVisible = false
                )
            }

            // Let the floating spotlight answer breathe before REPEAT appears slowly
            delay(1150L)
            _uiState.update { it.copy(repeatVisible = true) }
        }
    }

    private fun drawNextAnswer(): OracleEntry {
        if (allEntries.isEmpty()) {
            return OracleEntry(
                id = 0,
                origin = "original",
                en = "Trust the quietest star in the room",
                fa = "به آرام ترین ستاره اتاق اعتماد کن"
            )
        }
        if (shuffleDeck.isEmpty()) {
            refillShuffleDeck()
        }
        return shuffleDeck.removeFirst()
    }

    private fun refillShuffleDeck() {
        shuffleDeck.clear()
        val shuffled = allEntries.shuffled()
        shuffleDeck.addAll(shuffled)
    }

    fun onHostResume() {
        isForeground = true
        audioPlayer.onResume()
        if (_uiState.value.stage == OracleStage.Orb && !isTriggerLocked) {
            sensorController.start()
        }
    }

    fun onHostPause() {
        isForeground = false
        sensorController.stop()
        audioPlayer.onPause()
    }

    override fun onCleared() {
        super.onCleared()
        sensorController.stop()
        audioPlayer.release()
    }
}
