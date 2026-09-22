package com.workoutplus.app.util

/**
 * Wraps a Latin/numeric fragment in Unicode LEFT-TO-RIGHT MARKS so it is not
 * reordered by the bidi algorithm when it sits inside a right-to-left paragraph
 * (Persian). The marks are invisible.
 */
fun ltr(s: String): String = "\u200E$s\u200E"
