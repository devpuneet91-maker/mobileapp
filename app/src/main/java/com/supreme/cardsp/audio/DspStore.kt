package com.supreme.cardsp.audio

import android.content.Context

class DspStore(context: Context) {
    private val p = context.getSharedPreferences("car_dsp", Context.MODE_PRIVATE)
    fun load(): DspState {
        val eq = (0..9).map { p.getFloat("eq_$it", 0f) }
        return DspState(
            enabled = p.getBoolean("enabled", false), eq = eq,
            bass = p.getFloat("bass", 35f), virtualizer = p.getFloat("virt", 20f),
            gain = p.getFloat("gain", 0f), compressor = p.getBoolean("comp", true),
            limiter = p.getBoolean("limit", true), preset = p.getString("preset", "Flat") ?: "Flat"
        )
    }
    fun save(s: DspState) {
        p.edit().apply {
            putBoolean("enabled", s.enabled); putFloat("bass", s.bass); putFloat("virt", s.virtualizer)
            putFloat("gain", s.gain); putBoolean("comp", s.compressor); putBoolean("limit", s.limiter)
            putString("preset", s.preset); s.eq.forEachIndexed { i, v -> putFloat("eq_$i", v) }
        }.apply()
    }
}
