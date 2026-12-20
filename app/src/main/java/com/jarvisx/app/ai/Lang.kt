package com.jarvisx.app.ai

object Lang {
    /** True when at least half of the letters are Bengali script. */
    fun isBengali(s: String): Boolean {
        val letters = s.count { it.isLetter() }
        if (letters == 0) return false
        val bn = s.count { it in '\u0980'..'\u09FF' }
        return bn * 2 >= letters
    }
}
