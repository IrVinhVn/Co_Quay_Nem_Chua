package com.example

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.NemChiliRed
import com.example.ui.theme.NemFlowerPurple
import com.example.ui.theme.NemGarlicWhite
import com.example.ui.theme.NemLeafDark
import com.example.ui.theme.NemLeafLight
import com.example.ui.theme.NemOutlineInk
import com.example.ui.theme.NemPink
import com.example.ui.theme.NemRauMa
import com.example.ui.theme.NemTieString

/**
 * Bảng sprite pixel art dạng List<String>, mỗi ký tự là 1 pixel.
 * Quy ước ký tự màu:
 * '.' trong suốt | 'L' lá chuối | 'l' lá sáng | 'T' dây lạt
 * 'N' thịt nem   | 'O' ớt       | 'W' tỏi     | 'R' rau má
 * 'H' hoa        | 'K' viền/mắt | 'M' vùng mosaic (chỉ dùng cho nem Hà Nội khi lộ nem)
 */
object Sprites {

    const val MOSAIC_CHAR = 'M'

    val ColorMap: Map<Char, Color> = mapOf(
        'L' to NemLeafDark,
        'l' to NemLeafLight,
        'T' to NemTieString,
        'N' to NemPink,
        'O' to NemChiliRed,
        'W' to NemGarlicWhite,
        'R' to NemRauMa,
        'H' to NemFlowerPurple,
        'K' to NemOutlineInk,
    )

    // --- 24x24: Nem gói kín (khung 1) - mắt mở ---
    val NEM_WRAPPED: List<String> = listOf(
        "........................",
        ".........KKKKKK.........",
        "........KlLLLLlK........",
        ".......KLLlTTlLLK.......",
        "......KLLlTTTTlLLK......",
        "......KLLLLTTLLLLK......",
        ".....KLLLLlLLlLLLLK.....",
        ".....KLlLLLLLLLLlLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KTTTTTTTTTTTTK.....",
        ".....KLLlLLLLLLlLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KLLlLLLLLLlLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KLlLLLLLLLLlLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KTTTTTTTTTTTTK.....",
        ".....KLLlLLLLLLlLLK.....",
        "......KLLLLLLLLLLK......",
        ".......KLLLLLLLLK.......",
        "........KKKKKKKK........",
        "........................",
    )

    // --- 24x24: Khung 2 - lạt phần trên lỏng ra (GIỐNG NHAU cho mọi nem) ---
    val NEM_PEEL_FRAME_2: List<String> = listOf(
        "........................",
        ".........KKKKKK.........",
        "........KlLLLLlK........",
        ".......KLLlLLlLLK.......",
        ".....TKLLlTTTTlLLKT.....",
        "......KLLLLTTLLLLK......",
        ".....KLLLLlLLlLLLLK.....",
        ".....KLlLLLLLLLLlLK.....",
        "....TKLLLLLLLLLLLLKT....",
        ".....KTTlTTTTTTlTTK.....",
        ".....KLLlLLLLLLlLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KLLlLLLLLLlLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KLlLLLLLLLLlLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KTTTTTTTTTTTTK.....",
        ".....KLLlLLLLLLlLLK.....",
        "......KLLLLLLLLLLK......",
        ".......KLLLLLLLLK.......",
        "........KKKKKKKK........",
        "........................",
    )

    // --- 24x24: Khung 3 - đỉnh lá hé mở (GIỐNG NHAU cho mọi nem) ---
    val NEM_PEEL_FRAME_3: List<String> = listOf(
        "........................",
        "......KKK......KKK......",
        ".....KllLK....KLllK.....",
        ".....KlLLK.KK.KLLlK.....",
        "......KLLKKKKKKLLK......",
        "......KLLlLKKLlLLK......",
        ".....KLLLLlLLlLLLLK.....",
        ".....KLlLLLLLLLLlLK.....",
        ".....KLLLLLLLLLLLLK.....",
        "....TKlLLlTTTTlLLlKT....",
        ".....KLLlLLLLLLlLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KLLlLLLLLLlLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KLlLLLLLLLLlLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KTTTTTTTTTTTTK.....",
        ".....KLLlLLLLLLlLLK.....",
        "......KLLLLLLLLLLK......",
        ".......KLLLLLLLLK.......",
        "........KKKKKKKK........",
        "........................",
    )

    // --- 24x24: Khung 4 - lá bóc xuống 1/4, vẫn chưa lộ rõ ruột (GIỐNG NHAU cho mọi nem) ---
    val NEM_PEEL_FRAME_4: List<String> = listOf(
        "........................",
        "........................",
        "........................",
        "........KKKKKKKK........",
        "....KKK.KLlLLlLK.KKK....",
        "...KlLLKKLLLLLLKKLLlK...",
        "...KLLlKKLlLLlLKKlLLK...",
        "....KKK.KLLLLLLK.KKK....",
        ".....KLLLLlLLlLLLLK.....",
        ".....KLlLLLLLLLLlLK.....",
        "....TKLLLLLLLLLLLLKT....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KLLlLLLLLLlLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KLlLLLLLLLLlLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KTTTTTTTTTTTTK.....",
        ".....KLLlLLLLLLlLLK.....",
        "......KLLLLLLLLLLK......",
        ".......KLLLLLLLLK.......",
        "........KKKKKKKK........",
        "........................",
    )

    // --- 24x24: Khung 5 - Thanh Hóa: lá bóc xuống giữa, đỉnh nem bo tròn, lộ nửa nem hồng + tỏi + ớt ---
    val NEM_THANH_HOA_FRAME_5: List<String> = listOf(
        "........................",
        "........................",
        "........................",
        ".......KKKKKKKKKK.......",
        "......KNNWNNNNONNK......",
        ".....KNNNWWNNNOONNK.....",
        ".....KNNNNNNNNNNNNK.....",
        ".....KONNNNNWWNNNNK.....",
        "..KK.KONNNNNWWNNNNK.KK..",
        ".KlLKKNNNNNNNNONNNKKLlK.",
        ".KLLKKNNWNNNNNNNNNKKLLK.",
        "..KK.KLLlLLLLLLlLLK.KK..",
        ".....KLLLLLLLLLLLLK.....",
        ".....KLLlLLLLLLlLLK.....",
        ".....KLlLLLLLLLLlLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KTTTTTTTTTTTTK.....",
        ".....KLLlLLLLLLlLLK.....",
        "......KLLLLLLLLLLK......",
        ".......KLLLLLLLLK.......",
        "........KKKKKKKK........",
        "........................",
    )

    // --- 24x24: Khung 6 - Thanh Hóa bóc nửa hoàn chỉnh (đỉnh nem bo tròn, hai mép lá cụp ra hai bên) ---
    val NEM_THANH_HOA_HALF: List<String> = listOf(
        "........................",
        "........................",
        "........................",
        ".......KKKKKKKKKK.......",
        "......KNNWNNNNONNK......",
        ".....KNNNWWNNNOONNK.....",
        ".....KNNNNNNNNNNNNK.....",
        ".....KONNNNNWWNNNNK.....",
        ".....KOONNNNWNNNNNK.....",
        ".....KNNNNNNNNONNNK.....",
        "..KKKKNNWNNNNNNNNNKKKK..",
        ".KlLLKLLlLLLLLLlLLKLLlK.",
        ".KLLlKLLLLLLLLLLLLKlLLK.",
        "KLLlKKLLlLLLLLLlLLKKlLLK",
        ".KKK.KLlLLLLLLLLlLK.KKK.",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLKKLLLLKKLLK.....",
        ".....KLLLLLLLLLLLLK.....",
        ".....KTTTTTTTTTTTTK.....",
        ".....KLLlLLLLLLlLLK.....",
        "......KLLLLLLLLLLK......",
        ".......KLLLLLLLLK.......",
        "........KKKKKKKK........",
        "........................",
    )

    private fun maskExposedNemAsMosaic(template: List<String>): List<String> =
        template.map { row ->
            buildString(row.length) {
                for (ch in row) {
                    // Chỉ tô mosaic lên đúng các pixel phần nem ('N', 'O', 'W'), giữ nguyên '.', 'K', 'L', 'l', 'T'
                    append(if (ch == 'N' || ch == 'O' || ch == 'W') MOSAIC_CHAR else ch)
                }
            }
        }

    // --- 24x24: Khung 5 - Hà Nội: dùng đúng khuôn phần nem lộ ra của nem Thanh Hóa ---
    val NEM_HANOI_FRAME_5: List<String> = maskExposedNemAsMosaic(NEM_THANH_HOA_FRAME_5)

    // --- 24x24: Khung 6 - Hà Nội bóc nửa: đường bao ngoài và viền 'K' giống hệt nem Thanh Hóa ---
    val NEM_HANOI_HALF: List<String> = maskExposedNemAsMosaic(NEM_THANH_HOA_HALF)

    // --- 16x16: Lá rau má tròn khuyết chữ V ở cuống, mép khía tròn, gân tỏa ra từ cuống, cuống mảnh và cong ---
    val RAU_MA_LEAF: List<String> = listOf(
        "....KK.KK.KK....",
        "..KKRRKRRKRRKK..",
        ".KRRlRRllRRlRRK.",
        "KRRRlRRllRRlRRRK",
        ".KRlRRlRRlRRlRK.",
        "KRRRlRlRRlRlRRRK",
        "KRRRRRlRRlRRRRRK",
        ".KRRRRKllKRRRRK.",
        "..KRRK.LL.KRRK..",
        "...KK..LL..KK...",
        ".......LR.......",
        "........LR......",
        ".........LR.....",
        "..........LR....",
        "...........LK...",
        "............K...",
    )

    // --- 8x8: Hoa rau má ---
    val RAU_MA_FLOWER: List<String> = listOf(
        "..K..K..",
        ".KHK.HK.",
        "KHWHKWHK",
        ".KHHHHK.",
        "..KWWK..",
        ".KHHHHK.",
        "..KHHK..",
        "...KK...",
    )

    // --- 12x12: Mũi tên pixel chỉ sang phải (dùng cho hoạt ảnh "Nhường nem") ---
    val PIXEL_ARROW_RIGHT: List<String> = listOf(
        "......KK....",
        "......KHK...",
        "......KHHK..",
        "KKKKKKKHHHK.",
        "KWWWWWHHHHHK",
        "KWWWWWHHHHHK",
        "KKKKKKKHHHK.",
        "......KHHK..",
        "......KHK...",
        "......KK....",
        "............",
        "............",
    )

    /**
     * Trả về sprite nem tương ứng với khung hình bóc (0..5) và loại nem.
     * Đảm bảo khung 0..3 (tức 1..4 theo cách đếm 1-based) giống hệt nhau ở mọi nem.
     * Nếu blink = true, đổi đôi mắt 'K' ở hàng 15 thành nền lá 'L', chỉ giữ vạch ngang ở hàng 16.
     */
    fun getNemSprite(
        peelFrame: Int,
        isHanoi: Boolean,
        blink: Boolean = false,
    ): List<String> {
        val base = when (peelFrame) {
            0 -> NEM_WRAPPED
            1 -> NEM_PEEL_FRAME_2
            2 -> NEM_PEEL_FRAME_3
            3 -> NEM_PEEL_FRAME_4
            4 -> if (isHanoi) NEM_HANOI_FRAME_5 else NEM_THANH_HOA_FRAME_5
            else -> if (isHanoi) NEM_HANOI_HALF else NEM_THANH_HOA_HALF
        }
        return if (blink) applyBlink(base) else base
    }

    private fun applyBlink(sprite: List<String>): List<String> {
        // Mắt nằm ở hàng 15 và 16, cột 8-9 và 14-15. Khi chớp: hàng 15 thành 'L', hàng 16 giữ vạch ngang 'KK'
        return sprite.mapIndexed { rowIndex, row ->
            if (rowIndex == 15) {
                buildString {
                    row.forEachIndexed { colIndex, ch ->
                        if ((colIndex in 8..9 || colIndex in 14..15) && ch == 'K') {
                            append('L')
                        } else {
                            append(ch)
                        }
                    }
                }
            } else {
                row
            }
        }
    }

    init {
        val allSprites = listOf(
            "NEM_WRAPPED" to (NEM_WRAPPED to 24),
            "NEM_PEEL_FRAME_2" to (NEM_PEEL_FRAME_2 to 24),
            "NEM_PEEL_FRAME_3" to (NEM_PEEL_FRAME_3 to 24),
            "NEM_PEEL_FRAME_4" to (NEM_PEEL_FRAME_4 to 24),
            "NEM_THANH_HOA_FRAME_5" to (NEM_THANH_HOA_FRAME_5 to 24),
            "NEM_THANH_HOA_HALF" to (NEM_THANH_HOA_HALF to 24),
            "NEM_HANOI_FRAME_5" to (NEM_HANOI_FRAME_5 to 24),
            "NEM_HANOI_HALF" to (NEM_HANOI_HALF to 24),
            "RAU_MA_LEAF" to (RAU_MA_LEAF to 16),
            "RAU_MA_FLOWER" to (RAU_MA_FLOWER to 8),
            "PIXEL_ARROW_RIGHT" to (PIXEL_ARROW_RIGHT to 12),
        )
        for ((name, pair) in allSprites) {
            val (rows, expected) = pair
            require(rows.size == expected) { "Sprite $name phải có $expected dòng, hiện có ${rows.size}" }
            for ((i, r) in rows.withIndex()) {
                require(r.length == expected) { "Sprite $name dòng $i phải dài $expected, hiện dài ${r.length}" }
            }
        }
    }
}
