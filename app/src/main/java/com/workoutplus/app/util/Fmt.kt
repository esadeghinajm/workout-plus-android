package com.workoutplus.app.util

import java.util.Locale

object Fmt {
    /** Up to one decimal, trailing .0 dropped. */
    fun one(d: Double): String {
        val r = Math.round(d * 10.0) / 10.0
        return if (r == r.toLong().toDouble()) r.toLong().toString() else r.toString()
    }

    /** Two decimals, always, locale-independent (for CSV). */
    fun two(d: Double): String = String.format(Locale.US, "%.2f", d)
}
