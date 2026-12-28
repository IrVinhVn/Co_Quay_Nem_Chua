package com.example

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Tiện ích rung máy tương thích API 24+:
 * - API 31+: VibratorManager với VibrationEffect
 * - API 26-30: Vibrator với VibrationEffect
 * - API 24-25: Vibrator.vibrate(milliseconds)
 * Tự động bỏ qua nếu thiết bị không có bộ rung.
 */
object VibrationHelper {

    fun vibrateLight(context: Context) {
        vibrate(context, durationMs = 60L, amplitude = 110)
    }

    fun vibrateStrong(context: Context) {
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val timings = longArrayOf(0, 140, 60, 200, 60, 240)
                val amplitudes = intArrayOf(0, 255, 0, 255, 0, 255)
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 140, 60, 200, 60, 240), -1)
            }
        } catch (_: SecurityException) {
            // Bỏ qua an toàn nếu hệ thống hạn chế rung
        } catch (_: Exception) {
            // Không để lỗi phần cứng làm gián đoạn game
        }
    }

    fun vibrateTick(context: Context) {
        vibrate(context, durationMs = 25L, amplitude = 80)
    }

    private fun vibrate(context: Context, durationMs: Long, amplitude: Int) {
        val vibrator = getVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (_: SecurityException) {
            // Bỏ qua an toàn
        } catch (_: Exception) {
            // Bỏ qua an toàn
        }
    }

    private fun getVibrator(context: Context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }
}
