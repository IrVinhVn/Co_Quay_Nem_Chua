package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.SetupUiState
import com.example.Sprites
import com.example.ui.theme.NemCardWhite
import com.example.ui.theme.NemChiliRed
import com.example.ui.theme.NemGarlicWhite
import com.example.ui.theme.NemLightGreen
import com.example.ui.theme.NemOutlineInk
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SetupScreen(
    setupState: SetupUiState,
    onNameChange: (Int, String) -> Unit,
    onAddPlayer: () -> Unit,
    onRemovePlayer: (Int) -> Unit,
    onStartGame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    val infiniteTransition = rememberInfiniteTransition(label = "setup_idle")
    val idlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "setup_bob",
    )
    val leftBob = (sin(idlePhase) * 4f).roundToInt()
    val rightBob = (sin(idlePhase + 1.8f) * 4f).roundToInt()
    val leftBlink = idlePhase in 4.6f..4.9f
    val rightBlink = idlePhase in 1.4f..1.7f

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Banner tiêu đề game với 2 bé nem pixel nhún nhảy và chớp mắt
            PixelPanel(
                backgroundColor = NemLightGreen,
                shadowOffset = 5.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(modifier = Modifier.offset { intOffsetOf(0, leftBob) }) {
                            PixelSpriteView(
                                sprite = Sprites.getNemSprite(0, isHanoi = false, blink = leftBlink),
                                cellSizeDp = 2.dp,
                                modifier = Modifier.size(48.dp),
                                contentDescription = stringResource(R.string.cd_nem_wrapped),
                            )
                        }
                        PixelSpriteView(
                            sprite = Sprites.RAU_MA_FLOWER,
                            cellSizeDp = 2.dp,
                            modifier = Modifier.size(18.dp),
                            contentDescription = null,
                        )
                        Box(modifier = Modifier.offset { intOffsetOf(0, rightBob) }) {
                            PixelSpriteView(
                                sprite = Sprites.getNemSprite(0, isHanoi = false, blink = rightBlink),
                                cellSizeDp = 2.dp,
                                modifier = Modifier.size(48.dp),
                                contentDescription = stringResource(R.string.cd_nem_wrapped),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.app_name).uppercase(),
                        style = MaterialTheme.typography.displaySmall.copy(
                            color = NemOutlineInk,
                            fontSize = 24.sp,
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .background(NemGarlicWhite)
                            .border(BorderStroke(2.dp, NemOutlineInk))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.game_subtitle),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = NemOutlineInk,
                            ),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Thẻ nhập tên 2-6 người chơi
            PixelPanel(
                backgroundColor = NemCardWhite,
                shadowOffset = 5.dp,
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.setup_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = NemOutlineInk,
                            ),
                        )
                        Box(
                            modifier = Modifier
                                .background(NemLightGreen)
                                .border(BorderStroke(2.dp, NemOutlineInk))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "${setupState.names.size}/6",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = NemOutlineInk,
                                ),
                            )
                        }
                    }

                    setupState.names.forEachIndexed { index, name ->
                        val isLast = index == setupState.names.lastIndex
                        PlayerNameInputRow(
                            index = index,
                            value = name,
                            canRemove = setupState.names.size > 2,
                            isLast = isLast,
                            onValueChange = { onNameChange(index, it) },
                            onRemove = { onRemovePlayer(index) },
                            onDone = {
                                focusManager.clearFocus()
                                onStartGame()
                            },
                        )
                    }

                    if (setupState.errorRes != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NemChiliRed.copy(alpha = 0.14f))
                                .border(BorderStroke(2.dp, NemChiliRed))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("setup_error_text"),
                        ) {
                            Text(
                                text = stringResource(setupState.errorRes),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = NemChiliRed,
                                    fontWeight = FontWeight.Bold,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    if (setupState.names.size < 6) {
                        PixelButton(
                            text = stringResource(R.string.setup_add_player),
                            onClick = onAddPlayer,
                            backgroundColor = NemLightGreen,
                            pressedColor = NemGarlicWhite,
                            textColor = NemOutlineInk,
                            shadowDepth = 3.dp,
                            tag = "add_player_button",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = NemOutlineInk,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tóm tắt nhanh luật chơi 2 dòng gọn gàng
            PixelPanel(
                backgroundColor = NemGarlicWhite,
                shadowOffset = 3.dp,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "Bóc theo vòng tròn: gặp nem Thanh Hóa an toàn, gặp nem Hà Nội chịu 1 thử thách vui!\nMỗi người được Nhường nem 1 lần mỗi ván (trừ cái cuối), Xoay lại mâm không giới hạn.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = NemOutlineInk,
                        lineHeight = 17.sp,
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            PixelButton(
                text = stringResource(R.string.setup_start),
                onClick = {
                    focusManager.clearFocus()
                    onStartGame()
                },
                tag = "start_game_button",
                minHeight = 56.dp,
                fontSizeSp = 18f,
                shadowDepth = 5.dp,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun PlayerNameInputRow(
    index: Int,
    value: String,
    canRemove: Boolean,
    isLast: Boolean,
    onValueChange: (String) -> Unit,
    onRemove: () -> Unit,
    onDone: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Nhãn số thứ tự vuông pixel
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(NemLightGreen)
                .border(BorderStroke(3.dp, NemOutlineInk)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "${index + 1}",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = NemOutlineInk,
                ),
            )
        }

        // Ô nhập tên vuông góc, viền dày, đếm ký tự tối đa 12
        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .background(NemGarlicWhite)
                .border(BorderStroke(3.dp, NemOutlineInk))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.setup_player_hint, index + 1),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = NemOutlineInk.copy(alpha = 0.45f),
                            ),
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = NemOutlineInk,
                        ),
                        cursorBrush = SolidColor(NemOutlineInk),
                        keyboardOptions = KeyboardOptions(
                            imeAction = if (isLast) ImeAction.Done else ImeAction.Next,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { onDone() },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_name_input_$index"),
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${value.length}/12",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = NemOutlineInk.copy(alpha = 0.6f),
                    ),
                )
            }
        }

        if (canRemove) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .background(NemCardWhite)
                    .border(BorderStroke(3.dp, NemOutlineInk))
                    .testTag("remove_player_button_$index"),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.setup_remove_player, index + 1),
                    tint = NemChiliRed,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
