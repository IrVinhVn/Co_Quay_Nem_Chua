package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Player
import com.example.R
import com.example.RoundResult
import com.example.Sprites
import com.example.ui.theme.NemButtonGreen
import com.example.ui.theme.NemCardWhite
import com.example.ui.theme.NemChiliRed
import com.example.ui.theme.NemGarlicWhite
import com.example.ui.theme.NemLightGreen
import com.example.ui.theme.NemOutlineInk
import com.example.ui.theme.NemPink
import com.example.ui.theme.NemTextWhite
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun ResultScreen(
    result: RoundResult?,
    players: List<Player>,
    onContinue: () -> Unit,
    onNewGame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Nút Back ở màn hình kết quả: quay về màn hình 1
    BackHandler { onNewGame() }

    val mosaicTick = rememberMosaicTick()
    val scrollState = rememberScrollState()

    val challengeText = result?.challenge.orEmpty()
    // Thử thách hiện từng chữ (typewriter)
    var revealedLength by remember(challengeText) { mutableIntStateOf(0) }
    LaunchedEffect(challengeText) {
        revealedLength = 0
        for (i in 1..challengeText.length) {
            revealedLength = i
            delay(28L)
        }
    }

    // Điểm số nhảy tăng dần từ 0 đến giá trị thực
    var scoreRatio by remember(result) { mutableFloatStateOf(0f) }
    LaunchedEffect(result) {
        scoreRatio = 0f
        val steps = 16
        for (s in 1..steps) {
            scoreRatio = s.toFloat() / steps.toFloat()
            delay(45L)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 540.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Phần nội dung chính có thể cuộn, hai nút phía dưới luôn cố định không bị che kể cả khi 6 người chơi
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                val contentMinHeight = maxHeight
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .heightIn(min = contentMinHeight)
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    // --- TIÊU ĐỀ ---
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(NemOutlineInk)
                            .padding(vertical = 10.dp, horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.result_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 18.sp,
                                color = NemTextWhite,
                            ),
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // --- THẺ NGƯỜI BÓC TRÚNG NEM HÀ NỘI (nem bóc nửa phóng to gấp đôi theo nấc nguyên cỡ ô) ---
                    PixelPanel(
                        backgroundColor = NemPink,
                        shadowOffset = 5.dp,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(NemGarlicWhite)
                                    .border(BorderStroke(2.dp, NemOutlineInk))
                                    .padding(horizontal = 10.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = "???",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 16.sp,
                                        color = NemChiliRed,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                            }
                            PixelSpriteView(
                                sprite = Sprites.getNemSprite(peelFrame = 5, isHanoi = true, blink = false),
                                cellSizeDp = 6.dp,
                                modifier = Modifier.size(144.dp),
                                contentDescription = stringResource(R.string.cd_nem_hanoi),
                                mosaicTick = mosaicTick,
                            )
                            Text(
                                text = stringResource(R.string.result_loser_label),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                    color = NemOutlineInk,
                                ),
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = result?.loserName.orEmpty(),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 32.sp,
                                    lineHeight = 38.sp,
                                    color = NemOutlineInk,
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("result_loser_name"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // --- THỬ THÁCH VUI (HIỆN TỪNG CHỮ, 20sp) ---
                    PixelPanel(
                        backgroundColor = NemGarlicWhite,
                        shadowOffset = 4.dp,
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(NemLightGreen)
                                    .border(BorderStroke(2.dp, NemOutlineInk))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.result_challenge_label),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontSize = 16.sp,
                                        color = NemOutlineInk,
                                    ),
                                )
                            }
                            Text(
                                text = challengeText.take(revealedLength),
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 20.sp,
                                    lineHeight = 27.sp,
                                    color = NemOutlineInk,
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 84.dp)
                                    .testTag("result_challenge_text"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // --- BẢNG ĐIỂM SỐ LẦN BÓC TRÚNG NEM HÀ NỘI (18sp) ---
                    PixelPanel(
                        backgroundColor = NemCardWhite,
                        shadowOffset = 4.dp,
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.result_scoreboard_title),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 18.sp,
                                    lineHeight = 23.sp,
                                    color = NemOutlineInk,
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            players.forEachIndexed { idx, player ->
                                val isLoser = player.id == result?.loserId
                                val shownScore = (player.hanoiHits * scoreRatio).roundToInt()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(if (isLoser) NemPink.copy(alpha = 0.45f) else NemGarlicWhite)
                                        .border(BorderStroke(2.dp, NemOutlineInk))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = "${idx + 1}.",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontSize = 18.sp,
                                                color = NemOutlineInk,
                                            ),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = player.name,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontSize = 18.sp,
                                                    lineHeight = 22.sp,
                                                    color = NemOutlineInk,
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            if (isLoser) {
                                                Text(
                                                    text = "Đi đầu ván sau",
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontSize = 14.sp,
                                                        lineHeight = 18.sp,
                                                        color = NemOutlineInk,
                                                    ),
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(if (shownScore > 0) NemChiliRed else NemLightGreen)
                                            .border(BorderStroke(2.dp, NemOutlineInk))
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = "$shownScore lần",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontSize = 18.sp,
                                                color = if (shownScore > 0) NemTextWhite else NemOutlineInk,
                                            ),
                                            modifier = Modifier.testTag("score_player_${player.id}"),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // --- HAI NÚT CỐ ĐỊNH PHÍA DƯỚI (18sp) ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                PixelButton(
                    text = stringResource(R.string.result_btn_new_game),
                    onClick = onNewGame,
                    backgroundColor = NemLightGreen,
                    pressedColor = NemGarlicWhite,
                    textColor = NemOutlineInk,
                    shadowDepth = 4.dp,
                    minHeight = 60.dp,
                    fontSizeSp = 18f,
                    tag = "new_game_button",
                    modifier = Modifier.weight(1f),
                )
                PixelButton(
                    text = stringResource(R.string.result_btn_continue),
                    onClick = onContinue,
                    backgroundColor = NemButtonGreen,
                    textColor = NemTextWhite,
                    shadowDepth = 4.dp,
                    minHeight = 60.dp,
                    fontSizeSp = 18f,
                    tag = "continue_game_button",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
