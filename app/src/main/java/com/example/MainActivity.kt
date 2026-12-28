package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.GameScreen
import com.example.ui.NemSceneTransitionOverlay
import com.example.ui.PixelRauMaBackground
import com.example.ui.ResultScreen
import com.example.ui.SetupScreen
import com.example.ui.theme.CoQuayNemChuaTheme
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CoQuayNemChuaTheme {
                CoQuayNemChuaApp()
            }
        }
    }
}

@Composable
private fun CoQuayNemChuaApp(
    viewModel: GameViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Quản lý màn chuyển cảnh ~1.2 giây độc lập hoàn toàn với hanoiIndex
    var transitionToken by remember { mutableIntStateOf(0) }
    var isTransitioning by remember { mutableStateOf(false) }
    var transitionIsHanoi by remember { mutableStateOf(false) }
    var pendingNavigation by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun triggerTransition(action: () -> Unit) {
        if (isTransitioning) return
        isTransitioning = true
        // 75% nem Thanh Hóa, 25% nem Hà Nội che mờ — ngẫu nhiên độc lập hoàn toàn với hanoiIndex
        transitionIsHanoi = Random.nextFloat() < 0.25f
        pendingNavigation = action
        transitionToken += 1
    }

    // Rung máy một lần theo từng sự kiện từ ViewModel
    LaunchedEffect(uiState.eventToken) {
        when (uiState.pendingEvent) {
            GameEvent.VibrateLight -> VibrationHelper.vibrateLight(context)
            GameEvent.VibrateStrong -> VibrationHelper.vibrateStrong(context)
            GameEvent.VibrateTick -> VibrationHelper.vibrateTick(context)
            null -> Unit
        }
        if (uiState.pendingEvent != null) {
            viewModel.consumeEvent()
        }
    }

    PixelRauMaBackground(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (uiState.screen) {
                AppScreen.SETUP -> {
                    SetupScreen(
                        setupState = uiState.setup,
                        onNameChange = viewModel::updateSetupName,
                        onAddPlayer = viewModel::addSetupPlayer,
                        onRemovePlayer = viewModel::removeSetupPlayer,
                        onStartGame = {
                            if (!isTransitioning && viewModel.validateSetup()) {
                                triggerTransition { viewModel.startFromSetup() }
                            }
                        },
                    )
                }
                AppScreen.GAME -> {
                    GameScreen(
                        uiState = uiState,
                        onPeelNem = viewModel::peelNem,
                        onSkip = viewModel::useSkip,
                        onShuffle = viewModel::useShuffle,
                        onSeeResult = {
                            if (uiState.canShowSeeResultButton) {
                                triggerTransition { viewModel.openResultScreen() }
                            }
                        },
                        onRequestExit = {
                            if (!isTransitioning) viewModel.requestExitDialog()
                        },
                        onDismissExit = viewModel::dismissExitDialog,
                        onConfirmExit = {
                            if (!isTransitioning) {
                                viewModel.dismissExitDialog()
                                triggerTransition { viewModel.confirmExitToSetup() }
                            }
                        },
                    )
                }
                AppScreen.RESULT -> {
                    ResultScreen(
                        result = uiState.roundResult,
                        players = uiState.players,
                        onContinue = { triggerTransition { viewModel.continueNextRound() } },
                        onNewGame = { triggerTransition { viewModel.startNewGame() } },
                    )
                }
            }

            // Màn chuyển cảnh pixel art ~1,2 giây (khóa chạm khi đang chuyển)
            if (isTransitioning) {
                NemSceneTransitionOverlay(
                    transitionToken = transitionToken,
                    isHanoi = transitionIsHanoi,
                    onMidpointSwitch = {
                        pendingNavigation?.invoke()
                        pendingNavigation = null
                    },
                    onFinished = {
                        isTransitioning = false
                    },
                )
            }
        }
    }
}
