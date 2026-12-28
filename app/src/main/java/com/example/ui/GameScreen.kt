package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.GameUiState
import com.example.NemState
import com.example.R
import com.example.RoundPhase
import com.example.Sprites
import com.example.ui.theme.NemButtonGreen
import com.example.ui.theme.NemCardWhite
import com.example.ui.theme.NemChiliRed
import com.example.ui.theme.NemFlowerPurple
import com.example.ui.theme.NemGarlicWhite
import com.example.ui.theme.NemHighlight
import com.example.ui.theme.NemLeafDark
import com.example.ui.theme.NemLeafLight
import com.example.ui.theme.NemLightGreen
import com.example.ui.theme.NemOutlineInk
import com.example.ui.theme.NemPink
import com.example.ui.theme.NemPlateShadow
import com.example.ui.theme.NemTextWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameScreen(
    uiState: GameUiState,
    onPeelNem: () -> Unit,
    onSkip: () -> Unit,
    onShuffle: () -> Unit,
    onSeeResult: () -> Unit,
    onRequestExit: () -> Unit,
    onDismissExit: () -> Unit,
    onConfirmExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onRequestExit() }

    val mosaicTick = rememberMosaicTick()
    val scrollState = rememberScrollState()

    val infiniteTransition = rememberInfiniteTransition(label = "game_loop")
    val idleClock by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 100000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "idle_clock",
    )

    // Rung lắc toàn khung nhẹ khi trúng nem Hà Nội (sau khi khựng 0.3s)
    val screenShake = remember { Animatable(0f) }
    LaunchedEffect(uiState.hanoiBurstToken) {
        if (uiState.hanoiBurstToken > 0) {
            val offsets = listOf(10f, -10f, 8f, -8f, 6f, -6f, 4f, -3f, 2f, 0f)
            for (v in offsets) {
                screenShake.snapTo(v)
                kotlinx.coroutines.delay(45L)
            }
        }
    }

    // Chữ "Ơ, nem Hà Nội!" rơi xuống và nảy
    val hanoiDropY = remember { Animatable(-70f) }
    LaunchedEffect(uiState.hanoiBurstToken) {
        if (uiState.hanoiBurstToken > 0) {
            hanoiDropY.snapTo(-70f)
            hanoiDropY.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        }
    }

    // Pháo giấy hoa rau má (Thanh Hóa)
    val safeBurstProgress = remember { Animatable(1f) }
    LaunchedEffect(uiState.safeBurstToken) {
        if (uiState.safeBurstToken > 0) {
            safeBurstProgress.snapTo(0f)
            safeBurstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1100, easing = LinearEasing),
            )
        }
    }

    // Mảnh lá pixel văng ra (Hà Nội)
    val hanoiBurstProgress = remember { Animatable(1f) }
    LaunchedEffect(uiState.hanoiBurstToken) {
        if (uiState.hanoiBurstToken > 0) {
            hanoiBurstProgress.snapTo(0f)
            hanoiBurstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 950, easing = LinearEasing),
            )
        }
    }

    // Mũi tên "Nhường nem" bay sang tên người kế tiếp
    val skipArrowProgress = remember { Animatable(0f) }
    LaunchedEffect(uiState.phase) {
        if (uiState.phase == RoundPhase.SKIPPING) {
            skipArrowProgress.snapTo(0f)
            skipArrowProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 780, easing = LinearEasing),
            )
        }
    }

    val currentPlayer = uiState.currentPlayer
    val canPeel = uiState.phase == RoundPhase.IDLE
    val canSkip = uiState.phase == RoundPhase.IDLE &&
        currentPlayer?.usedSkip == false &&
        !uiState.mustPeelThisTurn
    val canShuffle = uiState.phase == RoundPhase.IDLE &&
        currentPlayer?.usedShuffle == false

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .offset {
                val sx = if (uiState.phase == RoundPhase.HANOI_FREEZE) 0 else screenShake.value.roundToInt()
                intOffsetOf(sx, 0)
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        val availableHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .verticalScroll(scrollState)
                .heightIn(min = availableHeight)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // --- NHÓM TRÊN: BẢNG TÊN + THÔNG BÁO ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedContent(
                    targetState = Triple(
                        uiState.turnSlideToken,
                        currentPlayer?.name ?: "",
                        uiState.chanceText,
                    ),
                    transitionSpec = {
                        (slideInHorizontally(animationSpec = tween(260)) { it / 2 } + fadeIn(tween(220)))
                            .togetherWith(
                                slideOutHorizontally(animationSpec = tween(200)) { -it / 2 } + fadeOut(tween(180)),
                            )
                    },
                    label = "turn_banner_slide",
                ) { (_, playerName, chanceText) ->
                    PixelPanel(
                        backgroundColor = if (uiState.phase == RoundPhase.HANOI_HIT) {
                            NemPink
                        } else {
                            NemLightGreen
                        },
                        shadowOffset = 4.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.game_turn_label),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 18.sp,
                                    color = NemOutlineInk,
                                ),
                            )
                            Text(
                                text = playerName,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 28.sp,
                                    lineHeight = 34.sp,
                                    color = NemOutlineInk,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("current_player_name"),
                            )
                            // Xếp "Tỉ lệ" và "Còn lại" thành 2 dòng rõ ràng, cỡ 16sp, không cắt chữ
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(NemGarlicWhite)
                                        .border(BorderStroke(2.dp, NemOutlineInk))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = stringResource(R.string.game_chance_label, chanceText),
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = 16.sp,
                                            lineHeight = 20.sp,
                                            color = if (uiState.remainingNem <= 2) NemChiliRed else NemOutlineInk,
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.testTag("chance_text"),
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(NemGarlicWhite)
                                        .border(BorderStroke(2.dp, NemOutlineInk))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = stringResource(R.string.game_remaining_label, uiState.remainingNem),
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = 16.sp,
                                            lineHeight = 20.sp,
                                            color = NemOutlineInk,
                                        ),
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // --- THANH THÔNG BÁO TRẠNG THÁI / MŨI TÊN NHƯỜNG NEM ---
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    contentAlignment = Alignment.Center,
                ) {
                when (uiState.phase) {
                    RoundPhase.SKIPPING -> {
                        SkipArrowBanner(
                            fromName = uiState.skipFromName,
                            toName = uiState.skipToName,
                            progress = skipArrowProgress.value,
                        )
                    }
                    RoundPhase.HANOI_HIT -> {
                        Box(
                            modifier = Modifier
                                .offset { intOffsetOf(0, hanoiDropY.value.roundToInt()) }
                                .background(NemChiliRed)
                                .border(BorderStroke(3.dp, NemOutlineInk))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("hanoi_hit_banner"),
                        ) {
                            Text(
                                text = stringResource(R.string.game_msg_hanoi),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = NemTextWhite,
                                ),
                            )
                        }
                    }
                    RoundPhase.SAFE_CELEBRATE -> {
                        val bounce = (sin(idleClock * 16f) * 3f).roundToInt()
                        Box(
                            modifier = Modifier
                                .offset { intOffsetOf(0, bounce) }
                                .background(NemButtonGreen)
                                .border(BorderStroke(3.dp, NemOutlineInk))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("thanh_hoa_banner"),
                        ) {
                            Text(
                                text = stringResource(R.string.game_msg_thanh_hoa),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = NemTextWhite,
                                ),
                            )
                        }
                    }
                    else -> {
                        if (uiState.statusBanner.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .background(NemGarlicWhite)
                                    .border(BorderStroke(2.dp, NemOutlineInk))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = uiState.statusBanner,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 14.sp,
                                        lineHeight = 18.sp,
                                        color = NemOutlineInk,
                                    ),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
            }

            // --- MÂM TRÒN PIXEL VỚI 6 CÁI NEM (to gần hết chiều ngang) ---
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .padding(horizontal = 2.dp, vertical = 4.dp)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center,
            ) {
                val plateDesc = stringResource(R.string.cd_nem_plate)
                val isFrozen = uiState.phase == RoundPhase.HANOI_FREEZE

                // Mọi thứ dừng cứng trong 0.3s khi HANOI_FREEZE (kể cả nhịp nhún)
                val timeSec = if (isFrozen) 0f else idleClock * 100f

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .semantics { contentDescription = plateDesc },
                ) {
                    val w = size.width
                    val h = size.height
                    val centerX = (w / 2f).roundToInt()
                    val centerY = (h / 2f).roundToInt()
                    val nemNominalPx = minOf(w, h) * 0.21f
                    val baseCell = computeSharedCellSize(nemNominalPx)

                    // --- 1. Vẽ mâm tròn kiểu pixel to gần hết chiều ngang ---
                    val outerRadius = (minOf(w, h) * 0.485f).roundToInt()
                    val step = max(2, baseCell)
                    drawPixelFilledCircle(centerX + step, centerY + step, outerRadius, step, NemOutlineInk)
                    drawPixelFilledCircle(centerX, centerY, outerRadius, step, NemOutlineInk)
                    drawPixelFilledCircle(centerX, centerY, outerRadius - step * 2, step, NemLightGreen)
                    drawPixelFilledCircle(centerX, centerY, outerRadius - step * 4, step, NemPlateShadow)
                    drawPixelFilledCircle(centerX, centerY, outerRadius - step * 5, step, NemGarlicWhite.copy(alpha = 0.78f))

                    // Hoa rau má nhỏ trang trí ở tâm mâm
                    val flowerCell = max(2, baseCell)
                    val flowerSize = 8 * flowerCell
                    drawPixelSprite(
                        sprite = Sprites.RAU_MA_FLOWER,
                        topLeftX = centerX - flowerSize / 2,
                        topLeftY = centerY - flowerSize / 2,
                        cellSize = flowerCell,
                    )

                    // --- 2. Kéo 6 nem gọn vào trong lòng mâm, không cái nào đè lên viền ---
                    val innerFloorRadius = outerRadius - step * 5
                    val orbitRadius = (innerFloorRadius * 0.68f).roundToInt()
                    val spinOffsetAngle = if (uiState.phase == RoundPhase.SPINNING) {
                        uiState.spinProgress * 4f * PI.toFloat() // quay 2 vòng rồi chậm dần + nảy nhẹ
                    } else {
                        0f
                    }

                    // Vẽ các nem thường trước, nem đang bóc / sắp bóc vẽ sau để luôn nổi trên cùng
                    val drawOrder = (0..5).sortedBy { idx ->
                        when (idx) {
                            uiState.peelingNemIndex -> 2
                            uiState.nextNemIndex -> 1
                            else -> 0
                        }
                    }

                    for (idx in drawOrder) {
                        val baseAngle = (-PI / 2.0 + idx * (2.0 * PI / 6.0)).toFloat() + spinOffsetAngle
                        val slotCenterX = centerX + (cos(baseAngle) * orbitRadius).roundToInt()
                        val slotCenterY = centerY + (sin(baseAngle) * orbitRadius).roundToInt()

                        val isTargetPeeling = idx == uiState.peelingNemIndex &&
                            (uiState.phase == RoundPhase.SHAKING ||
                                uiState.phase == RoundPhase.PEELING ||
                                uiState.phase == RoundPhase.SAFE_CELEBRATE ||
                                uiState.phase == RoundPhase.HANOI_FREEZE)

                        val isNextHighlight = idx == uiState.nextNemIndex &&
                            uiState.nemStates.getOrNull(idx) == NemState.WRAPPED &&
                            uiState.phase == RoundPhase.IDLE

                        // Xác định cỡ ô (phóng to theo nấc nguyên khi sắp bóc)
                        val cellForNem = when {
                            isTargetPeeling && uiState.phase == RoundPhase.SHAKING -> baseCell + 1
                            isTargetPeeling && uiState.phase == RoundPhase.PEELING -> baseCell + 1
                            isTargetPeeling && uiState.phase == RoundPhase.SAFE_CELEBRATE -> baseCell + 1
                            isTargetPeeling && uiState.phase == RoundPhase.HANOI_FREEZE -> baseCell + 1
                            uiState.nemStates.getOrNull(idx) == NemState.HANOI_PEELED &&
                                uiState.phase == RoundPhase.HANOI_HIT -> baseCell + 1
                            else -> baseCell
                        }
                        val currentSpriteSize = 24 * cellForNem

                        // Độ nhún nhảy lệch nhịp / rung lắc trước khi bóc / ăn mừng
                        val idleBob = if (uiState.phase == RoundPhase.IDLE || uiState.phase == RoundPhase.SPINNING) {
                            (sin(timeSec * 3.8f + idx * 1.3f) * (baseCell * 0.7f)).roundToInt()
                        } else {
                            0
                        }
                        val shakeX = if (isTargetPeeling && uiState.phase == RoundPhase.SHAKING) {
                            // Càng ít nem còn lại càng rung mạnh!
                            val intensity = (7 - uiState.remainingNem).coerceIn(1, 6)
                            val amp = baseCell * (0.7f + intensity * 0.35f)
                            (sin(timeSec * 52f) * amp).roundToInt()
                        } else {
                            0
                        }
                        val celebrateBounce = if (isTargetPeeling && uiState.phase == RoundPhase.SAFE_CELEBRATE) {
                            -(kotlin.math.abs(sin(timeSec * 12f)) * baseCell * 2.5f).roundToInt()
                        } else {
                            0
                        }

                        // Chớp mắt định kỳ (lệch nhịp mỗi nem)
                        val blinkCycle = ((timeSec + idx * 1.7f) % 4.6f)
                        val shouldBlink = !isFrozen &&
                            !isTargetPeeling &&
                            blinkCycle > 4.35f

                        val nemState = uiState.nemStates.getOrNull(idx) ?: NemState.WRAPPED
                        val sprite = when {
                            isTargetPeeling && uiState.phase == RoundPhase.SHAKING ->
                                Sprites.getNemSprite(0, isHanoi = false, blink = false)
                            isTargetPeeling && uiState.phase == RoundPhase.PEELING ->
                                Sprites.getNemSprite(uiState.peelFrame, isHanoi = uiState.pendingIsHanoi, blink = false)
                            isTargetPeeling && uiState.phase == RoundPhase.HANOI_FREEZE ->
                                Sprites.getNemSprite(5, isHanoi = true, blink = false)
                            isTargetPeeling && uiState.phase == RoundPhase.SAFE_CELEBRATE ->
                                Sprites.getNemSprite(5, isHanoi = false, blink = false)
                            nemState == NemState.THANH_HOA_PEELED ->
                                Sprites.getNemSprite(5, isHanoi = false, blink = shouldBlink)
                            nemState == NemState.HANOI_PEELED ->
                                Sprites.getNemSprite(5, isHanoi = true, blink = false)
                            else ->
                                Sprites.getNemSprite(0, isHanoi = false, blink = shouldBlink)
                        }

                        val drawX = slotCenterX - currentSpriteSize / 2 + shakeX
                        val drawY = slotCenterY - currentSpriteSize / 2 + idleBob + celebrateBounce

                        // Viền sáng gọn sát thân cái nem sắp bóc (cột 4..19) để không lấn ra viền mâm
                        if (isNextHighlight) {
                            val pulse = ((timeSec * 3f).toInt() % 2 == 0)
                            val hlColor = if (pulse) NemHighlight else NemGarlicWhite
                            val hlLeft = drawX + cellForNem * 3
                            val hlTop = drawY
                            val hlW = cellForNem * 18
                            val hlH = currentSpriteSize
                            drawRect(
                                color = NemOutlineInk,
                                topLeft = Offset((hlLeft - baseCell * 2).toFloat(), (hlTop - baseCell).toFloat()),
                                size = Size((hlW + baseCell * 4).toFloat(), (hlH + baseCell * 2).toFloat()),
                            )
                            drawRect(
                                color = hlColor,
                                topLeft = Offset((hlLeft - baseCell).toFloat(), hlTop.toFloat()),
                                size = Size((hlW + baseCell * 2).toFloat(), hlH.toFloat()),
                            )
                            drawRect(
                                color = NemLightGreen,
                                topLeft = Offset(hlLeft.toFloat(), (hlTop + baseCell).toFloat()),
                                size = Size(hlW.toFloat(), (hlH - baseCell * 2).toFloat()),
                            )
                        }

                        // Vẽ sprite nem (luôn đứng thẳng)
                        val showMosaic = (isTargetPeeling && uiState.peelFrame >= 4 && uiState.pendingIsHanoi) ||
                            nemState == NemState.HANOI_PEELED

                        drawPixelSprite(
                            sprite = sprite,
                            topLeftX = drawX,
                            topLeftY = drawY,
                            cellSize = cellForNem,
                            mosaicTick = mosaicTick,
                            mosaicSeed = idx + 1,
                        )

                        // Mũi tên nhỏ báo vị trí sắp bóc trên nem highlight
                        if (isNextHighlight) {
                            val arrowW = baseCell * 5
                            val arrowH = baseCell * 3
                            val ax = slotCenterX - arrowW / 2
                            val ay = drawY - arrowH - baseCell * 3 + ((sin(timeSec * 8f) * baseCell).roundToInt())
                            drawRect(NemOutlineInk, Offset(ax.toFloat(), ay.toFloat()), Size(arrowW.toFloat(), baseCell.toFloat()))
                            drawRect(NemHighlight, Offset((ax + baseCell).toFloat(), (ay + baseCell).toFloat()), Size((baseCell * 3).toFloat(), baseCell.toFloat()))
                            drawRect(NemOutlineInk, Offset((ax + baseCell * 2).toFloat(), (ay + baseCell * 2).toFloat()), Size(baseCell.toFloat(), baseCell.toFloat()))
                        }

                        // Dấu "???" pixel nhỏ phía trên nem Hà Nội khi mosaic đã hiện
                        if (showMosaic) {
                            drawPixelQuestionMarks(
                                centerX = slotCenterX + shakeX,
                                bottomY = drawY - baseCell,
                                pixelSize = max(2, baseCell - 1),
                                color = NemChiliRed,
                                outlineColor = NemGarlicWhite,
                            )
                        }
                    }

                    // --- 3. Hiệu ứng pháo giấy hoa rau má khi trúng nem Thanh Hóa ---
                    if (safeBurstProgress.value < 1f) {
                        val p = safeBurstProgress.value
                        val originIdx = uiState.peelingNemIndex.takeIf { it in 0..5 } ?: uiState.nextNemIndex
                        val a = (-PI / 2.0 + originIdx * (2.0 * PI / 6.0)).toFloat()
                        val ox = centerX + cos(a) * orbitRadius
                        val oy = centerY + sin(a) * orbitRadius
                        val burstCell = max(2, baseCell)
                        for (i in 0 until 12) {
                            val dir = (i * (2.0 * PI / 12.0)).toFloat()
                            val dist = (p * outerRadius * 0.85f)
                            val fx = (ox + cos(dir) * dist).roundToInt()
                            val fy = (oy + sin(dir) * dist + p * p * outerRadius * 0.35f).roundToInt()
                            drawPixelSprite(
                                sprite = Sprites.RAU_MA_FLOWER,
                                topLeftX = fx - burstCell * 4,
                                topLeftY = fy - burstCell * 4,
                                cellSize = burstCell,
                                alpha = (1f - p).coerceIn(0f, 1f),
                            )
                        }
                    }

                    // --- 4. Mảnh lá pixel văng ra khi trúng nem Hà Nội ---
                    if (hanoiBurstProgress.value < 1f) {
                        val p = hanoiBurstProgress.value
                        val originIdx = uiState.peelingNemIndex.takeIf { it in 0..5 } ?: uiState.hanoiIndex
                        val a = (-PI / 2.0 + originIdx * (2.0 * PI / 6.0)).toFloat()
                        val ox = centerX + cos(a) * orbitRadius
                        val oy = centerY + sin(a) * orbitRadius
                        val shard = max(3, baseCell * 2)
                        for (i in 0 until 10) {
                            val dir = (i * (2.0 * PI / 10.0) + 0.3).toFloat()
                            val dist = p * outerRadius * 0.9f
                            val lx = (ox + cos(dir) * dist).roundToInt()
                            val ly = (oy + sin(dir) * dist + p * p * outerRadius * 0.45f).roundToInt()
                            val color = if (i % 2 == 0) NemLeafDark else NemLeafLight
                            drawRect(
                                color = NemOutlineInk.copy(alpha = (1f - p).coerceIn(0f, 1f)),
                                topLeft = Offset((lx - 2).toFloat(), (ly - 2).toFloat()),
                                size = Size((shard + 4).toFloat(), (shard + 4).toFloat()),
                            )
                            drawRect(
                                color = color.copy(alpha = (1f - p).coerceIn(0f, 1f)),
                                topLeft = Offset(lx.toFloat(), ly.toFloat()),
                                size = Size(shard.toFloat(), shard.toFloat()),
                            )
                        }
                    }
                }
            }

            // --- CÁC NÚT ĐIỀU KHIỂN (cao hơn, chữ lớn rõ ràng) ---
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (uiState.canShowSeeResultButton) {
                    PixelButton(
                        text = stringResource(R.string.game_btn_see_result),
                        onClick = onSeeResult,
                        backgroundColor = NemChiliRed,
                        pressedColor = Color(0xFFA62929),
                        textColor = NemTextWhite,
                        shadowDepth = 5.dp,
                        minHeight = 72.dp,
                        fontSizeSp = 22f,
                        tag = "see_result_button",
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    PixelButton(
                        text = stringResource(R.string.game_btn_peel),
                        onClick = onPeelNem,
                        enabled = canPeel,
                        shadowDepth = 5.dp,
                        minHeight = 72.dp,
                        fontSizeSp = 22f,
                        tag = "peel_nem_button",
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val skipSubtitle = when {
                            currentPlayer?.usedSkip == true -> "Đã dùng"
                            uiState.mustPeelThisTurn -> "Phải bóc!"
                            else -> "1 lần/ván"
                        }
                        PixelButton(
                            text = stringResource(R.string.game_btn_skip),
                            subtitle = skipSubtitle,
                            onClick = onSkip,
                            enabled = canSkip,
                            backgroundColor = NemFlowerPurple,
                            pressedColor = Color(0xFF8F5D83),
                            textColor = NemTextWhite,
                            shadowDepth = 4.dp,
                            minHeight = 72.dp,
                            fontSizeSp = 16f,
                            subtitleFontSizeSp = 14f,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            tag = "skip_nem_button",
                            modifier = Modifier.weight(1f),
                        )

                        val shuffleSubtitle = if (currentPlayer?.usedShuffle == true) "Đã dùng" else "1 lần/ván"
                        PixelButton(
                            text = stringResource(R.string.game_btn_shuffle),
                            subtitle = shuffleSubtitle,
                            onClick = onShuffle,
                            enabled = canShuffle,
                            backgroundColor = NemLightGreen,
                            pressedColor = NemPlateShadow,
                            textColor = NemOutlineInk,
                            shadowDepth = 4.dp,
                            minHeight = 72.dp,
                            fontSizeSp = 16f,
                            subtitleFontSizeSp = 14f,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            tag = "shuffle_plate_button",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (uiState.mustPeelThisTurn && uiState.phase == RoundPhase.IDLE) {
                        Text(
                            text = stringResource(R.string.game_must_peel_hint),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                lineHeight = 18.sp,
                                color = NemChiliRed,
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }

    // --- HỘP THOẠI XÁC NHẬN THOÁT VÁN ---
    if (uiState.showExitDialog) {
        Dialog(onDismissRequest = onDismissExit) {
            PixelPanel(
                backgroundColor = NemCardWhite,
                shadowOffset = 6.dp,
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = stringResource(R.string.game_exit_title),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = NemOutlineInk,
                        ),
                        textAlign = TextAlign.Center,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        PixelButton(
                            text = stringResource(R.string.game_exit_stay),
                            onClick = onDismissExit,
                            backgroundColor = NemButtonGreen,
                            shadowDepth = 3.dp,
                            tag = "exit_stay_button",
                            modifier = Modifier.weight(1f),
                        )
                        PixelButton(
                            text = stringResource(R.string.game_exit_confirm),
                            onClick = onConfirmExit,
                            backgroundColor = NemChiliRed,
                            pressedColor = Color(0xFFA62929),
                            shadowDepth = 3.dp,
                            tag = "exit_confirm_button",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SkipArrowBanner(
    fromName: String,
    toName: String,
    progress: Float,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NemGarlicWhite)
            .border(BorderStroke(2.dp, NemOutlineInk))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = fromName,
            style = MaterialTheme.typography.labelMedium.copy(color = NemOutlineInk),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 100.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(28.dp)
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val arrowW = 28.dp
                val travel = (maxWidth - arrowW).coerceAtLeast(0.dp)
                Box(
                    modifier = Modifier
                        .offset(x = travel * progress)
                        .align(Alignment.CenterStart),
                ) {
                    PixelSpriteView(
                        sprite = Sprites.PIXEL_ARROW_RIGHT,
                        cellSizeDp = 2.dp,
                        modifier = Modifier.size(arrowW),
                        contentDescription = stringResource(R.string.cd_skip_arrow),
                    )
                }
            }
        }
        Text(
            text = toName,
            style = MaterialTheme.typography.labelMedium.copy(color = NemFlowerPurple),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 100.dp),
        )
    }
}

/**
 * Vẽ hình tròn pixel dạng dải ngang bậc thang, tuyệt đối không anti-alias, không gradient.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPixelFilledCircle(
    cx: Int,
    cy: Int,
    radius: Int,
    step: Int,
    color: Color,
) {
    val safeStep = max(2, step)
    val r2 = radius * radius
    var dy = -radius
    while (dy <= radius) {
        val inside = r2 - dy * dy
        if (inside >= 0) {
            val rawHalf = floor(kotlin.math.sqrt(inside.toDouble())).toInt()
            val snappedHalf = (rawHalf / safeStep) * safeStep
            if (snappedHalf > 0) {
                drawRect(
                    color = color,
                    topLeft = Offset((cx - snappedHalf).toFloat(), (cy + dy).toFloat()),
                    size = Size((snappedHalf * 2).toFloat(), safeStep.toFloat()),
                )
            }
        }
        dy += safeStep
    }
}

/**
 * Vẽ cụm dấu "???" pixel nhỏ phía trên nem Hà Nội khi bóc lộ mosaic.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPixelQuestionMarks(
    centerX: Int,
    bottomY: Int,
    pixelSize: Int,
    color: Color,
    outlineColor: Color,
) {
    val q = listOf(
        ".KK.",
        "K..K",
        "..K.",
        ".K..",
        "....",
        ".K..",
    )
    val p = max(2, pixelSize)
    val charW = 4 * p
    val gap = p
    val totalW = charW * 3 + gap * 2
    val totalH = q.size * p
    val startX = centerX - totalW / 2
    val startY = bottomY - totalH - p

    // Nền hộp nhỏ cho rõ nét trên mọi vị trí mâm
    drawRect(
        color = NemOutlineInk,
        topLeft = Offset((startX - p).toFloat(), (startY - p).toFloat()),
        size = Size((totalW + p * 2).toFloat(), (totalH + p * 2).toFloat()),
    )
    drawRect(
        color = outlineColor,
        topLeft = Offset(startX.toFloat(), startY.toFloat()),
        size = Size(totalW.toFloat(), totalH.toFloat()),
    )

    for (i in 0 until 3) {
        val ox = startX + i * (charW + gap)
        for (r in q.indices) {
            for (c in q[r].indices) {
                if (q[r][c] == 'K') {
                    drawRect(
                        color = color,
                        topLeft = Offset((ox + c * p).toFloat(), (startY + r * p).toFloat()),
                        size = Size(p.toFloat(), p.toFloat()),
                    )
                }
            }
        }
    }
}
