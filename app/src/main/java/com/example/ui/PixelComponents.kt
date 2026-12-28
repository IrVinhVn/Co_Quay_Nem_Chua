package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Sprites
import com.example.ui.theme.MosaicColors
import com.example.ui.theme.NemBackground
import com.example.ui.theme.NemButtonDisabled
import com.example.ui.theme.NemButtonGreen
import com.example.ui.theme.NemButtonGreenPressed
import com.example.ui.theme.NemCardWhite
import com.example.ui.theme.NemLightGreen
import com.example.ui.theme.NemOutlineInk
import com.example.ui.theme.NemTextWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Nhịp đổi màu mosaic dùng chung cho nem Hà Nội: tối đa 2 lần/giây (~550ms/lần).
 */
@Composable
fun rememberMosaicTick(): Int {
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(550L)
            tick = (tick + 1) % 1000
        }
    }
    return tick
}

/**
 * Tính cỡ ô pixel chung: floor(nemSizePx / 24), tối thiểu 1.
 */
fun computeSharedCellSize(nemSizePx: Float): Int {
    return max(1, floor(nemSizePx / 24f).toInt())
}

/**
 * Vẽ 1 sprite dạng List<String> lên Canvas với tọa độ làm tròn số nguyên,
 * không anti-alias, không gradient, không bóng mờ.
 * Nếu gặp ký tự 'M' (chỉ có trên nem Hà Nội khi bóc lộ nem), vẽ thành khối mosaic 4x4 pixel
 * đổi màu theo mosaicTick (tối đa 2 lần/giây).
 */
fun DrawScope.drawPixelSprite(
    sprite: List<String>,
    topLeftX: Int,
    topLeftY: Int,
    cellSize: Int,
    mosaicTick: Int = 0,
    mosaicSeed: Int = 0,
    alpha: Float = 1f,
) {
    val cell = max(1, cellSize).toFloat()
    val size = Size(cell, cell)
    for (row in sprite.indices) {
        val line = sprite[row]
        val py = (topLeftY + row * cellSize).toFloat()
        for (col in line.indices) {
            val ch = line[col]
            if (ch == '.') continue
            val color = if (ch == Sprites.MOSAIC_CHAR) {
                val blockR = row / 4
                val blockC = col / 4
                val hash = (mosaicTick * 31 + blockR * 17 + blockC * 13 + mosaicSeed * 7) and 0x7FFFFFFF
                MosaicColors[hash % MosaicColors.size]
            } else {
                Sprites.ColorMap[ch] ?: continue
            }
            drawRect(
                color = if (alpha < 1f) color.copy(alpha = alpha) else color,
                topLeft = Offset((topLeftX + col * cellSize).toFloat(), py),
                size = size,
            )
        }
    }
}

/**
 * Vẽ viền sáng pixel dày đúng 1 ô quanh silhouette của sprite (chỉ vẽ các ô lân cận trống).
 */
fun DrawScope.drawPixelSpriteOutline(
    sprite: List<String>,
    topLeftX: Int,
    topLeftY: Int,
    cellSize: Int,
    outlineColor: Color,
) {
    val rows = sprite.size
    if (rows == 0) return
    val cols = sprite[0].length
    val cell = max(1, cellSize).toFloat()
    val size = Size(cell, cell)
    val dirs = arrayOf(
        -1 to 0, 1 to 0, 0 to -1, 0 to 1,
    )
    val drawn = HashSet<Int>()
    for (r in 0 until rows) {
        val line = sprite[r]
        for (c in 0 until cols) {
            if (line[c] == '.') continue
            for ((dr, dc) in dirs) {
                val nr = r + dr
                val nc = c + dc
                val neighborEmpty = nr !in 0 until rows || nc !in 0 until cols || sprite[nr][nc] == '.'
                if (neighborEmpty) {
                    val key = (nr + 2) * 100 + (nc + 2)
                    if (drawn.add(key)) {
                        drawRect(
                            color = outlineColor,
                            topLeft = Offset((topLeftX + nc * cellSize).toFloat(), (topLeftY + nr * cellSize).toFloat()),
                            size = size,
                        )
                    }
                }
            }
        }
    }
}

private data class FallingParticle(
    val xFraction: Float,
    val startPhase: Float,
    val speedFactor: Float,
    val swayAmp: Float,
    val isFlower: Boolean,
)

/**
 * Nền động pixel art: lá & hoa rau má rơi chậm đung đưa, rau má ở góc lay theo gió.
 * Không che chữ và nút.
 */
@Composable
fun PixelRauMaBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bg_loop")
    val fallTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "fall_time",
    )
    val swayTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sway_time",
    )

    val particles = remember {
        listOf(
            FallingParticle(0.08f, 0.05f, 1.0f, 14f, isFlower = false),
            FallingParticle(0.24f, 0.42f, 0.85f, 10f, isFlower = true),
            FallingParticle(0.42f, 0.78f, 1.15f, 16f, isFlower = false),
            FallingParticle(0.61f, 0.18f, 0.9f, 12f, isFlower = true),
            FallingParticle(0.79f, 0.55f, 1.05f, 15f, isFlower = false),
            FallingParticle(0.92f, 0.88f, 0.95f, 11f, isFlower = true),
            FallingParticle(0.15f, 0.65f, 0.8f, 12f, isFlower = true),
            FallingParticle(0.85f, 0.25f, 0.88f, 14f, isFlower = false),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NemBackground),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseCell = max(2, floor(minOf(w, h) / 145f).toInt())

            // Họa tiết ô pixel rất nhạt tạo chất nền retro phẳng
            val dotStep = baseCell * 12
            if (dotStep > 0) {
                var yy = dotStep
                while (yy < h) {
                    var xx = dotStep
                    while (xx < w) {
                        drawRect(
                            color = NemLightGreen.copy(alpha = 0.26f),
                            topLeft = Offset(xx.toFloat(), yy.toFloat()),
                            size = Size(baseCell.toFloat(), baseCell.toFloat()),
                        )
                        xx += dotStep
                    }
                    yy += dotStep
                }
            }

            // Lá và hoa rau má rơi chậm, đung đưa
            particles.forEachIndexed { idx, p ->
                val rawProgress = (fallTime * p.speedFactor + p.startPhase) % 1f
                val sprite = if (p.isFlower) Sprites.RAU_MA_FLOWER else Sprites.RAU_MA_LEAF
                val spriteCell = if (p.isFlower) max(2, baseCell) else max(2, (baseCell * 0.75f).toInt())
                val spriteH = sprite.size * spriteCell
                val y = (rawProgress * (h + spriteH * 2f) - spriteH).roundToInt()
                val sway = (sin(swayTime + idx * 1.1f) * p.swayAmp).roundToInt()
                val x = (p.xFraction * w + sway).roundToInt()
                drawPixelSprite(
                    sprite = sprite,
                    topLeftX = x,
                    topLeftY = y,
                    cellSize = spriteCell,
                    alpha = 0.45f,
                )
            }

            // Cụm rau má trang trí ở 4 góc, lay nhẹ theo gió
            val cornerCell = max(2, baseCell)
            val cornerSwayA = (sin(swayTime) * 4f).roundToInt()
            val cornerSwayB = (sin(swayTime + 1.5f) * 3f).roundToInt()
            val leafW = Sprites.RAU_MA_LEAF.size * cornerCell
            val flowerW = Sprites.RAU_MA_FLOWER.size * cornerCell

            // Góc trên trái
            drawPixelSprite(Sprites.RAU_MA_LEAF, cornerSwayA - cornerCell * 2, cornerCell * 3, cornerCell, alpha = 0.8f)
            drawPixelSprite(Sprites.RAU_MA_FLOWER, cornerSwayB + leafW - cornerCell * 4, cornerCell * 2, cornerCell, alpha = 0.85f)

            // Góc trên phải
            drawPixelSprite(Sprites.RAU_MA_LEAF, w.toInt() - leafW + cornerCell * 2 - cornerSwayA, cornerCell * 3, cornerCell, alpha = 0.8f)
            drawPixelSprite(Sprites.RAU_MA_FLOWER, w.toInt() - leafW - flowerW / 2 - cornerSwayB, cornerCell * 5, cornerCell, alpha = 0.85f)

            // Góc dưới trái
            drawPixelSprite(Sprites.RAU_MA_LEAF, cornerSwayB - cornerCell * 2, h.toInt() - leafW - cornerCell * 4, cornerCell, alpha = 0.8f)
            drawPixelSprite(Sprites.RAU_MA_FLOWER, cornerSwayA + leafW - cornerCell * 4, h.toInt() - flowerW - cornerCell * 3, cornerCell, alpha = 0.85f)

            // Góc dưới phải
            drawPixelSprite(Sprites.RAU_MA_LEAF, w.toInt() - leafW + cornerCell * 2 - cornerSwayB, h.toInt() - leafW - cornerCell * 4, cornerCell, alpha = 0.8f)
            drawPixelSprite(Sprites.RAU_MA_FLOWER, w.toInt() - leafW - flowerW / 2 - cornerSwayA, h.toInt() - flowerW - cornerCell * 2, cornerCell, alpha = 0.85f)
        }

        content()
    }
}

/**
 * Khung pixel vuông góc, viền dày #1F3D1A, nền phẳng và bóng cứng không mờ.
 */
@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = NemCardWhite,
    borderColor: Color = NemOutlineInk,
    borderWidth: Dp = 3.dp,
    shadowOffset: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier) {
        if (shadowOffset > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .background(borderColor),
            )
        }
        Box(
            modifier = Modifier
                .background(backgroundColor)
                .border(BorderStroke(borderWidth, borderColor))
                .padding(contentPadding),
            content = content,
        )
    }
}

/**
 * Nút pixel art vuông góc, viền dày, lún xuống khi bấm.
 * Luôn đảm bảo vùng chạm tối thiểu 48.dp.
 */
@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = NemButtonGreen,
    pressedColor: Color = NemButtonGreenPressed,
    disabledColor: Color = NemButtonDisabled,
    textColor: Color = NemTextWhite,
    disabledTextColor: Color = NemOutlineInk.copy(alpha = 0.6f),
    borderWidth: Dp = 3.dp,
    shadowDepth: Dp = 4.dp,
    tag: String = "",
    subtitle: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    minHeight: Dp = 48.dp,
    fontSizeSp: Float = 15f,
    subtitleFontSizeSp: Float = 10f,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shift = if (enabled && isPressed) shadowDepth else 0.dp
    val faceColor = when {
        !enabled -> disabledColor
        isPressed -> pressedColor
        else -> backgroundColor
    }
    val fgColor = if (enabled) textColor else disabledTextColor

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
            .let { if (tag.isNotEmpty()) it.testTag(tag) else it }
            .padding(end = shadowDepth, bottom = shadowDepth),
    ) {
        // Bóng cứng phẳng (pixel shadow)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowDepth, y = shadowDepth)
                .background(if (enabled) NemOutlineInk else NemOutlineInk.copy(alpha = 0.35f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minWidth = 48.dp, minHeight = minHeight)
                .offset(x = shift, y = shift)
                .background(faceColor)
                .border(
                    BorderStroke(
                        borderWidth,
                        if (enabled) NemOutlineInk else NemOutlineInk.copy(alpha = 0.55f),
                    ),
                )
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(contentPadding),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides fgColor) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    if (leadingIcon != null) leadingIcon()
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp + 4f).sp,
                                fontWeight = FontWeight.Bold,
                                color = fgColor,
                            ),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = subtitleFontSizeSp.sp,
                                    lineHeight = (subtitleFontSizeSp + 4f).sp,
                                    color = fgColor.copy(alpha = 0.9f),
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Widget vẽ một sprite pixel cố định nhỏ (dùng trong tiêu đề / nút / thẻ).
 */
@Composable
fun PixelSpriteView(
    sprite: List<String>,
    cellSizeDp: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    mosaicTick: Int = 0,
) {
    Canvas(
        modifier = modifier.let {
            if (contentDescription != null) {
                it.semantics { this.contentDescription = contentDescription }
            } else {
                it
            }
        },
    ) {
        val cellPx = max(1, cellSizeDp.toPx().roundToInt())
        val spriteW = sprite.firstOrNull()?.length ?: 0
        val spriteH = sprite.size
        val startX = ((size.width - spriteW * cellPx) / 2f).roundToInt()
        val startY = ((size.height - spriteH * cellPx) / 2f).roundToInt()
        drawPixelSprite(
            sprite = sprite,
            topLeftX = startX,
            topLeftY = startY,
            cellSize = cellPx,
            mosaicTick = mosaicTick,
        )
    }
}

/**
 * Màn chuyển cảnh pixel art (~1,2 giây):
 * - 0,0 -> 0,3s: các ô vuông #3F7D2F phủ kín từ giữa ra (sau đó đổi màn hình mới).
 * - 0,3 -> 0,9s: hiện nem bóc nửa to ~1/2 chiều ngang (75% Thanh Hóa, 25% Hà Nội mờ),
 *   tròn pixel #A8D08D phía sau, viền sáng #FFF8E7 dày 1 ô quanh nem, lá và hoa rau má bay quanh,
 *   nảy lên một nhịp rồi lắc nhẹ. KHÔNG có bất kỳ chữ hay dấu "???" nào.
 * - 0,9 -> 1,2s: các ô vuông #3F7D2F mở ra từ giữa, lộ màn hình mới.
 */
@Composable
fun NemSceneTransitionOverlay(
    transitionToken: Int,
    isHanoi: Boolean,
    onMidpointSwitch: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (transitionToken <= 0) return

    val mosaicTick = rememberMosaicTick()
    val elapsedMs = remember(transitionToken) { Animatable(0f) }

    LaunchedEffect(transitionToken) {
        var switched = false
        elapsedMs.snapTo(0f)
        elapsedMs.animateTo(
            targetValue = 1200f,
            animationSpec = tween(durationMillis = 1200, easing = LinearEasing),
        ) {
            if (!switched && value >= 300f) {
                switched = true
                onMidpointSwitch()
            }
        }
        if (!switched) {
            onMidpointSwitch()
        }
        onFinished()
    }

    val t = elapsedMs.value
    val sprite = remember(isHanoi) {
        Sprites.getNemSprite(peelFrame = 5, isHanoi = isHanoi, blink = false)
    }

    // Chặn toàn bộ thao tác chạm trong lúc chuyển cảnh
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Lưới ô vuông pixel #3F7D2F phủ/mở từ giữa ra
            val cols = 9
            val cellSize = w / cols
            val rows = max(1, (h / cellSize).toInt() + 1)
            val maxDist = kotlin.math.sqrt(cx * cx + cy * cy).coerceAtLeast(1f)

            val blockDrawW = (cellSize + 2f).roundToInt().toFloat()
            when {
                t < 300f -> {
                    val p = (t / 300f).coerceIn(0f, 1f)
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val tileCx = c * cellSize + cellSize / 2f
                            val tileCy = r * cellSize + cellSize / 2f
                            val dist = kotlin.math.sqrt((tileCx - cx) * (tileCx - cx) + (tileCy - cy) * (tileCy - cy)) / maxDist
                            val local = ((p - dist * 0.55f) / 0.45f).coerceIn(0f, 1f)
                            if (local > 0.04f) {
                                val s = (blockDrawW * local).roundToInt().toFloat()
                                val off = ((blockDrawW - s) / 2f).roundToInt().toFloat()
                                drawRect(
                                    color = NemButtonGreen,
                                    topLeft = Offset((c * cellSize).roundToInt() + off, (r * cellSize).roundToInt() + off),
                                    size = Size(s, s),
                                )
                            }
                        }
                    }
                }
                t <= 900f -> {
                    // Phủ kín toàn màn hình màu #3F7D2F
                    drawRect(
                        color = NemButtonGreen,
                        topLeft = Offset.Zero,
                        size = Size(w, h),
                    )
                }
                else -> {
                    val p = ((t - 900f) / 300f).coerceIn(0f, 1f)
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            val tileCx = c * cellSize + cellSize / 2f
                            val tileCy = r * cellSize + cellSize / 2f
                            val dist = kotlin.math.sqrt((tileCx - cx) * (tileCx - cx) + (tileCy - cy) * (tileCy - cy)) / maxDist
                            // Mở ra từ giữa
                            val local = ((p - dist * 0.55f) / 0.45f).coerceIn(0f, 1f)
                            val scale = 1f - local
                            if (scale > 0.04f) {
                                val s = (blockDrawW * scale).roundToInt().toFloat()
                                val off = ((blockDrawW - s) / 2f).roundToInt().toFloat()
                                drawRect(
                                    color = NemButtonGreen,
                                    topLeft = Offset((c * cellSize).roundToInt() + off, (r * cellSize).roundToInt() + off),
                                    size = Size(s, s),
                                )
                            }
                        }
                    }
                }
            }

            // Pha giữa (0.3s -> 0.9s): nem bóc nửa to ~1/2 chiều ngang, nảy 1 nhịp rồi lắc nhẹ
            if (t in 300f..900f) {
                val midP = ((t - 300f) / 600f).coerceIn(0f, 1f)
                val nemCell = max(2, floor((w * 0.50f) / 24f).toInt())
                val nemSize = 24 * nemCell
                val centerXi = cx.roundToInt()
                val centerYi = cy.roundToInt()

                // Hình tròn pixel #A8D08D phía sau nem để nem nổi bật trên nền xanh
                val circleR = (nemSize * 0.70f).roundToInt()
                val step = max(2, nemCell)
                var dy = -circleR
                while (dy <= circleR) {
                    val inside = circleR * circleR - dy * dy
                    if (inside >= 0) {
                        val rawHalf = floor(kotlin.math.sqrt(inside.toDouble())).toInt()
                        val snappedHalf = (rawHalf / step) * step
                        if (snappedHalf > 0) {
                            drawRect(
                                color = NemLightGreen,
                                topLeft = Offset((centerXi - snappedHalf).toFloat(), (centerYi + dy).toFloat()),
                                size = Size((snappedHalf * 2).toFloat(), step.toFloat()),
                            )
                        }
                    }
                    dy += step
                }

                // Lá và hoa rau má bay quanh
                val orbitCell = max(2, (nemCell * 0.45f).toInt())
                for (i in 0 until 8) {
                    val angle = (i * (2.0 * PI / 8.0) + midP * 1.4).toFloat()
                    val radius = circleR + nemCell * 2 + (sin(midP * PI * 2 + i) * nemCell).toFloat()
                    val isLeaf = i % 2 == 0
                    val pSprite = if (isLeaf) Sprites.RAU_MA_LEAF else Sprites.RAU_MA_FLOWER
                    val pSize = pSprite.size * orbitCell
                    val px = (cx + kotlin.math.cos(angle) * radius - pSize / 2f).roundToInt()
                    val py = (cy + sin(angle) * radius - pSize / 2f).roundToInt()
                    drawPixelSprite(
                        sprite = pSprite,
                        topLeftX = px,
                        topLeftY = py,
                        cellSize = orbitCell,
                    )
                }

                // Nảy lên một nhịp (0.0 -> 0.42) rồi lắc nhẹ (0.42 -> 1.0)
                val bounceY = if (midP < 0.42f) {
                    val bp = midP / 0.42f
                    -(sin(bp * PI) * nemCell * 3.5).roundToInt()
                } else {
                    0
                }
                val wobbleX = if (midP >= 0.42f) {
                    val wp = (midP - 0.42f) / 0.58f
                    (sin(wp * PI * 6.0) * nemCell * 1.5 * (1.0 - wp * 0.4)).roundToInt()
                } else {
                    0
                }

                val drawX = centerXi - nemSize / 2 + wobbleX
                val drawY = centerYi - nemSize / 2 + bounceY

                // Viền sáng #FFF8E7 dày đúng 1 ô pixel quanh nem
                drawPixelSpriteOutline(
                    sprite = sprite,
                    topLeftX = drawX,
                    topLeftY = drawY,
                    cellSize = nemCell,
                    outlineColor = com.example.ui.theme.NemGarlicWhite,
                )

                // Vẽ nem bóc nửa sắc nét (không có bất kỳ chữ hay dấu "???" nào)
                drawPixelSprite(
                    sprite = sprite,
                    topLeftX = drawX,
                    topLeftY = drawY,
                    cellSize = nemCell,
                    mosaicTick = mosaicTick,
                    mosaicSeed = transitionToken,
                )
            }
        }
    }
}

/**
 * Tiện ích căn chỉnh IntOffset an toàn.
 */
fun intOffsetOf(x: Int, y: Int): IntOffset = IntOffset(x, y)
