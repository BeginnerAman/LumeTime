package com.lumetime.app.core

/**
 * Pure OLED burn-in protection helper computing a tiny cyclical pixel shift (-3dp..+3dp)
 * across screen minutes so static clock borders and digits distribute wear evenly.
 */
object StandbyBurnInProtector {

    private val offsetsDp = listOf(
        0f to 0f,
        2f to -1f,
        3f to 0f,
        2f to 2f,
        0f to 3f,
        -2f to 2f,
        -3f to 0f,
        -2f to -2f,
        0f to -3f,
        1.5f to 1.5f,
        -1.5f to 1.5f,
        -1.5f to -1.5f
    )

    fun computePixelOffsetDp(epochMillis: Long): Pair<Float, Float> {
        val minuteBucket = (epochMillis / 60_000L).coerceAtLeast(0L)
        val idx = (minuteBucket % offsetsDp.size.toLong()).toInt()
        return offsetsDp[idx]
    }
}
