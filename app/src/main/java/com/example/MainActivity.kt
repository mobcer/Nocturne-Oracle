package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.OracleStage
import com.example.model.stringsFor
import com.example.ui.components.NocturneTopBar
import com.example.ui.screens.AnswerRevealScreen
import com.example.ui.screens.CatLoadingScreen
import com.example.ui.screens.GelOrbScreen
import com.example.ui.screens.PlasmaMenuScreen
import com.example.ui.theme.NocturneOracleTheme
import com.example.ui.theme.NocturneVoid
import com.example.viewmodel.OracleViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: OracleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            NocturneOracleTheme(language = uiState.language) {
                NocturneOracleApp(
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onHostResume()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onHostPause()
    }
}

@Composable
private fun NocturneOracleApp(
    viewModel: OracleViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = stringsFor(state.language)

    BackHandler(
        enabled = state.stage == OracleStage.Orb ||
            state.stage == OracleStage.Answer ||
            state.stage == OracleStage.Revealing
    ) {
        viewModel.onNavigateBackToMenu()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NocturneVoid)
    ) {
        AnimatedContent(
            targetState = when (state.stage) {
                OracleStage.Loading -> "loading"
                OracleStage.Menu -> "menu"
                OracleStage.Orb, OracleStage.Revealing -> "orb"
                OracleStage.Answer -> "answer"
            },
            transitionSpec = {
                (fadeIn(animationSpec = tween(720, easing = FastOutSlowInEasing)) +
                    scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(720, easing = FastOutSlowInEasing)
                    )) togetherWith fadeOut(
                    animationSpec = tween(520, easing = FastOutSlowInEasing)
                )
            },
            label = "stage_transition"
        ) { screenKey ->
            when (screenKey) {
                "loading" -> CatLoadingScreen(
                    onEyesGlow = viewModel::onCatEyesGlow,
                    onLoadingComplete = viewModel::onLoadingComplete
                )

                "menu" -> PlasmaMenuScreen(
                    strings = strings,
                    onStartClicked = viewModel::onStartClicked
                )

                "orb" -> GelOrbScreen(
                    strings = strings,
                    shakeProgress = state.shakeProgress,
                    isHolding = state.isHoldingOrb,
                    orbImpulse = state.orbImpulse,
                    revealPhase = state.revealPhase,
                    isRevealing = state.stage == OracleStage.Revealing,
                    onHoldChanged = viewModel::onOrbHoldChanged
                )

                "answer" -> AnswerRevealScreen(
                    language = state.language,
                    strings = strings,
                    answer = state.currentAnswer,
                    repeatVisible = state.repeatVisible,
                    onRepeatClicked = viewModel::onRepeatClicked
                )
            }
        }

        // Persistent discreet top corner controls visible after the loading intro
        if (state.stage != OracleStage.Loading) {
            NocturneTopBar(
                strings = strings,
                isMuted = state.isMuted,
                onToggleLanguage = viewModel::onToggleLanguage,
                onToggleMute = viewModel::onToggleMute,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}
