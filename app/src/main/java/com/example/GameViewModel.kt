package com.example

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    SETUP,
    GAME,
    RESULT,
}

enum class NemState {
    WRAPPED,
    THANH_HOA_PEELED,
    HANOI_PEELED,
}

enum class RoundPhase {
    SPINNING,          // Xoay mâm đầu ván hoặc khi dùng "Xoay lại mâm"
    IDLE,              // Chờ người chơi chọn thao tác
    SHAKING,           // Rung lắc 1 giây trước khi bóc (phóng to theo nấc nguyên)
    PEELING,           // 6 khung hình bóc nem (0..5)
    SAFE_CELEBRATE,    // Trúng nem Thanh Hóa: ăn mừng + pháo giấy hoa rau má
    HANOI_FREEZE,      // Trúng nem Hà Nội: sau khung 6, khựng 0.3s
    HANOI_HIT,         // Rung lắc, mảnh lá bay, chữ "Ơ, nem Hà Nội!" rơi xuống, chờ bấm "Xem kết quả"
    SKIPPING,          // Hoạt ảnh mũi tên pixel bay sang người kế tiếp
}

data class Player(
    val id: Int,
    val name: String,
    val hanoiHits: Int = 0,
    val usedSkip: Boolean = false,
    val usedShuffle: Boolean = false,
)

data class SetupUiState(
    val names: List<String> = listOf("", ""),
    val errorRes: Int? = null,
)

data class RoundResult(
    val loserId: Int,
    val loserName: String,
    val challenge: String,
)

sealed interface GameEvent {
    data object VibrateLight : GameEvent
    data object VibrateStrong : GameEvent
    data object VibrateTick : GameEvent
}

data class GameUiState(
    val screen: AppScreen = AppScreen.SETUP,
    val setup: SetupUiState = SetupUiState(),
    val players: List<Player> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val nextNemIndex: Int = 0,
    val hanoiIndex: Int = 0,
    val nemStates: List<NemState> = List(6) { NemState.WRAPPED },
    val phase: RoundPhase = RoundPhase.IDLE,
    val peelingNemIndex: Int = -1,
    val peelFrame: Int = 0,            // 0..5 (tương ứng khung hình 1..6)
    val pendingIsHanoi: Boolean = false,
    val mustPeelThisTurn: Boolean = false, // Sau khi dùng "Xoay lại mâm", khóa nút "Nhường nem" đến hết lượt đó
    val spinToken: Int = 0,
    val spinProgress: Float = 0f,      // 0..1 dùng để quay 6 nem quanh mâm
    val statusBanner: String = "",
    val skipFromName: String = "",
    val skipToName: String = "",
    val safeBurstToken: Int = 0,
    val hanoiBurstToken: Int = 0,
    val turnSlideToken: Int = 0,
    val roundResult: RoundResult? = null,
    val showExitDialog: Boolean = false,
    val pendingEvent: GameEvent? = null,
    val eventToken: Int = 0,
    val usedChallengeIndices: Set<Int> = emptySet(),
) {
    val currentPlayer: Player?
        get() = players.getOrNull(currentPlayerIndex)

    val remainingNem: Int
        get() = (6 - nextNemIndex).coerceAtLeast(1)

    val chanceText: String
        get() = "1/$remainingNem"

    val isBusy: Boolean
        get() = phase == RoundPhase.SPINNING ||
            phase == RoundPhase.SHAKING ||
            phase == RoundPhase.PEELING ||
            phase == RoundPhase.SAFE_CELEBRATE ||
            phase == RoundPhase.HANOI_FREEZE ||
            phase == RoundPhase.SKIPPING

    val canShowSeeResultButton: Boolean
        get() = phase == RoundPhase.HANOI_HIT
}

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null
    private var nextPlayerId = 1
    private val random = Random.Default

    // --- SETUP ---
    fun updateSetupName(index: Int, value: String) {
        val clipped = value.take(12)
        _uiState.update { state ->
            val updated = state.setup.names.toMutableList()
            if (index in updated.indices) {
                updated[index] = clipped
            }
            state.copy(setup = state.setup.copy(names = updated, errorRes = null))
        }
    }

    fun addSetupPlayer() {
        _uiState.update { state ->
            if (state.setup.names.size >= 6) return@update state
            state.copy(setup = state.setup.copy(names = state.setup.names + "", errorRes = null))
        }
    }

    fun removeSetupPlayer(index: Int) {
        _uiState.update { state ->
            if (state.setup.names.size <= 2) {
                return@update state.copy(setup = state.setup.copy(errorRes = R.string.setup_error_min))
            }
            val updated = state.setup.names.toMutableList()
            if (index in updated.indices) {
                updated.removeAt(index)
            }
            state.copy(setup = state.setup.copy(names = updated, errorRes = null))
        }
    }

    fun validateSetup(): Boolean {
        val rawNames = _uiState.value.setup.names.map { it.trim() }
        if (rawNames.size < 2) {
            _uiState.update { it.copy(setup = it.setup.copy(errorRes = R.string.setup_error_min)) }
            return false
        }
        if (rawNames.any { it.isEmpty() }) {
            _uiState.update { it.copy(setup = it.setup.copy(errorRes = R.string.setup_error_empty)) }
            return false
        }
        if (rawNames.any { it.length > 12 }) {
            _uiState.update { it.copy(setup = it.setup.copy(errorRes = R.string.setup_error_too_long)) }
            return false
        }
        val normalized = rawNames.map { it.lowercase() }
        if (normalized.toSet().size != normalized.size) {
            _uiState.update { it.copy(setup = it.setup.copy(errorRes = R.string.setup_error_duplicate)) }
            return false
        }
        return true
    }

    fun startFromSetup() {
        if (!validateSetup()) return
        val rawNames = _uiState.value.setup.names.map { it.trim() }

        val players = rawNames.map { name ->
            Player(id = nextPlayerId++, name = name)
        }
        val firstHanoi = random.nextInt(6)
        _uiState.update {
            it.copy(
                screen = AppScreen.GAME,
                players = players,
                currentPlayerIndex = 0,
                nextNemIndex = 0,
                hanoiIndex = firstHanoi,
                nemStates = List(6) { NemState.WRAPPED },
                phase = RoundPhase.SPINNING,
                peelingNemIndex = -1,
                peelFrame = 0,
                pendingIsHanoi = false,
                mustPeelThisTurn = false,
                spinToken = it.spinToken + 1,
                spinProgress = 0f,
                statusBanner = "Đang xoay mâm nem…",
                roundResult = null,
                showExitDialog = false,
                turnSlideToken = it.turnSlideToken + 1,
                usedChallengeIndices = emptySet(),
            )
        }
        launchSpinAnimation(afterStatus = "")
    }

    // --- GAME ACTIONS ---
    fun peelNem() {
        val state = _uiState.value
        if (state.screen != AppScreen.GAME || state.phase != RoundPhase.IDLE) return
        val nemIdx = state.nextNemIndex
        if (nemIdx !in 0..5) return

        // Kết quả được xác định NGAY TRONG VIEWMODEL trước khi chạy hoạt ảnh
        val isHanoi = (nemIdx == state.hanoiIndex)

        activeJob?.cancel()
        _uiState.update {
            it.copy(
                phase = RoundPhase.SHAKING,
                peelingNemIndex = nemIdx,
                peelFrame = 0,
                pendingIsHanoi = isHanoi,
                statusBanner = "Đang bóc lá chuối…",
            )
        }

        activeJob = viewModelScope.launch {
            // 1. Rung lắc 1 giây trước khi bóc (phóng to theo nấc nguyên trong UI)
            delay(1000L)

            // 2. Chạy 6 khung hình bóc nem (0..5), tốc độ ~10 khung/giây (mỗi khung ~110ms)
            // Khung 0..3 giống hệt nhau ở mọi nem.
            // Từ khung 4 (khung thứ 5), nem Hà Nội lập tức có mosaic che phủ!
            _uiState.update { it.copy(phase = RoundPhase.PEELING) }
            for (frame in 0..5) {
                _uiState.update { it.copy(peelFrame = frame) }
                if (frame < 5) {
                    delay(120L)
                } else {
                    delay(180L)
                }
            }

            if (isHanoi) {
                // Trúng nem Hà Nội:
                // Cập nhật nem trên mâm sang trạng thái bóc nửa Hà Nội ngay lập tức
                // Sau khung 6 màn hình khựng 0,3 giây
                _uiState.update { s ->
                    val updatedNems = s.nemStates.toMutableList()
                    updatedNems[nemIdx] = NemState.HANOI_PEELED
                    s.copy(
                        nemStates = updatedNems,
                        phase = RoundPhase.HANOI_FREEZE,
                        peelFrame = 5,
                    )
                }
                delay(300L)

                // Sau khi khựng: rung lắc, mảnh lá bay, chữ "Ơ, nem Hà Nội!" rơi xuống, rung mạnh
                // Cộng điểm bóc trúng cho người chơi hiện tại (chỉ tính 1 lần duy nhất tại đây)
                _uiState.update { s ->
                    val idx = s.currentPlayerIndex
                    val updatedPlayers = s.players.mapIndexed { i, p ->
                        if (i == idx) p.copy(hanoiHits = p.hanoiHits + 1) else p
                    }
                    val loser = updatedPlayers.getOrNull(idx)
                    val (challengeText, updatedUsed) = pickNextChallenge(s.usedChallengeIndices)
                    val result = if (loser != null) {
                        RoundResult(
                            loserId = loser.id,
                            loserName = loser.name,
                            challenge = challengeText,
                        )
                    } else {
                        null
                    }
                    s.copy(
                        players = updatedPlayers,
                        phase = RoundPhase.HANOI_HIT,
                        statusBanner = "Ơ, nem Hà Nội!",
                        hanoiBurstToken = s.hanoiBurstToken + 1,
                        roundResult = result,
                        usedChallengeIndices = updatedUsed,
                        pendingEvent = GameEvent.VibrateStrong,
                        eventToken = s.eventToken + 1,
                    )
                }
            } else {
                // Trúng nem Thanh Hóa: ăn mừng + hoa rau má bắn ra + rung nhẹ
                _uiState.update { s ->
                    val updatedNems = s.nemStates.toMutableList()
                    updatedNems[nemIdx] = NemState.THANH_HOA_PEELED
                    s.copy(
                        nemStates = updatedNems,
                        phase = RoundPhase.SAFE_CELEBRATE,
                        peelFrame = 5,
                        statusBanner = "Chuẩn nem Thanh Hóa!",
                        safeBurstToken = s.safeBurstToken + 1,
                        pendingEvent = GameEvent.VibrateLight,
                        eventToken = s.eventToken + 1,
                    )
                }
                delay(1250L)

                // Chuyển sang nem tiếp theo và người chơi tiếp theo
                _uiState.update { s ->
                    val nextPlayer = (s.currentPlayerIndex + 1) % s.players.size
                    val nextNem = (s.nextNemIndex + 1).coerceAtMost(5)
                    s.copy(
                        currentPlayerIndex = nextPlayer,
                        nextNemIndex = nextNem,
                        peelingNemIndex = -1,
                        peelFrame = 0,
                        mustPeelThisTurn = false,
                        phase = RoundPhase.IDLE,
                        statusBanner = "",
                        turnSlideToken = s.turnSlideToken + 1,
                    )
                }
            }
        }
    }

    fun useSkip() {
        val state = _uiState.value
        if (state.screen != AppScreen.GAME || state.phase != RoundPhase.IDLE) return
        val current = state.currentPlayer ?: return
        if (current.usedSkip || state.mustPeelThisTurn) return

        val nextPlayerIndex = (state.currentPlayerIndex + 1) % state.players.size
        val nextName = state.players.getOrNull(nextPlayerIndex)?.name ?: ""

        activeJob?.cancel()
        _uiState.update { s ->
            val updatedPlayers = s.players.mapIndexed { i, p ->
                if (i == s.currentPlayerIndex) p.copy(usedSkip = true) else p
            }
            s.copy(
                players = updatedPlayers,
                phase = RoundPhase.SKIPPING,
                skipFromName = current.name,
                skipToName = nextName,
                statusBanner = "Đã nhường nem cho $nextName!",
                pendingEvent = GameEvent.VibrateTick,
                eventToken = s.eventToken + 1,
            )
        }

        activeJob = viewModelScope.launch {
            delay(850L)
            // Giữ nguyên nextNemIndex và hanoiIndex, chỉ chuyển lượt
            _uiState.update { s ->
                s.copy(
                    currentPlayerIndex = nextPlayerIndex,
                    mustPeelThisTurn = false,
                    phase = RoundPhase.IDLE,
                    statusBanner = "",
                    turnSlideToken = s.turnSlideToken + 1,
                )
            }
        }
    }

    fun useShuffle() {
        val state = _uiState.value
        if (state.screen != AppScreen.GAME || state.phase != RoundPhase.IDLE) return
        val current = state.currentPlayer ?: return
        if (current.usedShuffle) return

        // Reset đủ 6 nem chưa bóc, nextNemIndex = 0, random lại hanoiIndex, giữ nguyên lượt, khóa Nhường nem đến hết lượt
        val newHanoi = random.nextInt(6)
        _uiState.update { s ->
            val updatedPlayers = s.players.mapIndexed { i, p ->
                if (i == s.currentPlayerIndex) p.copy(usedShuffle = true) else p
            }
            s.copy(
                players = updatedPlayers,
                nextNemIndex = 0,
                hanoiIndex = newHanoi,
                nemStates = List(6) { NemState.WRAPPED },
                peelingNemIndex = -1,
                peelFrame = 0,
                mustPeelThisTurn = true,
                phase = RoundPhase.SPINNING,
                spinToken = s.spinToken + 1,
                spinProgress = 0f,
                statusBanner = "Đang xoay mâm nem…",
                pendingEvent = GameEvent.VibrateTick,
                eventToken = s.eventToken + 1,
            )
        }
        launchSpinAnimation(afterStatus = "Đã xoay lại mâm! Phải bóc nhé!")
    }

    private fun launchSpinAnimation(afterStatus: String) {
        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            val totalMs = 2000L
            val stepMs = 16L
            var elapsed = 0L
            while (elapsed < totalMs) {
                val t = elapsed.toFloat() / totalMs.toFloat()
                // Nhanh rồi chậm dần (cubic ease-out) + nảy nhẹ cuối
                val eased = 1f - (1f - t) * (1f - t) * (1f - t)
                _uiState.update { it.copy(spinProgress = eased) }
                delay(stepMs)
                elapsed += stepMs
            }
            // Nảy nhẹ khi dừng
            _uiState.update { it.copy(spinProgress = 1.02f) }
            delay(65L)
            _uiState.update { it.copy(spinProgress = 0.99f) }
            delay(55L)
            _uiState.update {
                it.copy(
                    spinProgress = 1f,
                    phase = RoundPhase.IDLE,
                    statusBanner = afterStatus,
                )
            }
        }
    }

    fun openResultScreen() {
        val state = _uiState.value
        if (state.phase != RoundPhase.HANOI_HIT) return
        _uiState.update { it.copy(screen = AppScreen.RESULT, showExitDialog = false) }
    }

    fun continueNextRound() {
        val state = _uiState.value
        val loserId = state.roundResult?.loserId
        val loserIndex = state.players.indexOfFirst { it.id == loserId }.takeIf { it >= 0 } ?: 0
        val resetPlayers = state.players.map { it.copy(usedSkip = false, usedShuffle = false) }
        val newHanoi = random.nextInt(6)

        _uiState.update { s ->
            s.copy(
                screen = AppScreen.GAME,
                players = resetPlayers,
                currentPlayerIndex = loserIndex,
                nextNemIndex = 0,
                hanoiIndex = newHanoi,
                nemStates = List(6) { NemState.WRAPPED },
                phase = RoundPhase.SPINNING,
                peelingNemIndex = -1,
                peelFrame = 0,
                pendingIsHanoi = false,
                mustPeelThisTurn = false,
                spinToken = s.spinToken + 1,
                spinProgress = 0f,
                statusBanner = "Đang xoay mâm nem…",
                roundResult = null,
                showExitDialog = false,
                turnSlideToken = s.turnSlideToken + 1,
            )
        }
        launchSpinAnimation(afterStatus = "")
    }

    fun startNewGame() {
        activeJob?.cancel()
        _uiState.update {
            GameUiState(
                screen = AppScreen.SETUP,
                setup = SetupUiState(names = listOf("", "")),
            )
        }
    }

    // --- BACK HANDLING ---
    fun requestExitDialog() {
        _uiState.update { it.copy(showExitDialog = true) }
    }

    fun dismissExitDialog() {
        _uiState.update { it.copy(showExitDialog = false) }
    }

    fun confirmExitToSetup() {
        startNewGame()
    }

    fun consumeEvent() {
        _uiState.update { it.copy(pendingEvent = null) }
    }

    private fun pickNextChallenge(used: Set<Int>): Pair<String, Set<Int>> {
        val pool = if (used.size >= Challenges.ALL.size) emptySet() else used
        val available = Challenges.ALL.indices.filter { it !in pool }
        val chosenIndex = available.random(random)
        return Challenges.ALL[chosenIndex] to (pool + chosenIndex)
    }

    override fun onCleared() {
        super.onCleared()
        activeJob?.cancel()
    }
}
