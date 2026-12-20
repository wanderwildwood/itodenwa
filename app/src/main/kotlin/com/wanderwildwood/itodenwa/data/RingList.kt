package com.wanderwildwood.itodenwa.data

import android.content.Context

/**
 * Numbers that always ring: whole numbers, and patterns written as the block list's are (`?` any
 * one digit, `*` any digits). Kept here, on the phone, and asked by the screener before the block
 * list: a number on both rings.
 */
class RingList(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun lines(): List<String> = prefs.getString(LINES, "").orEmpty().split('\n').filter { it.isNotBlank() }

    private fun save(list: List<String>) {
        prefs.edit().putString(LINES, list.distinct().joinToString("\n")).apply()
    }

    /** Whether [raw], as it would be added, is already on the list. */
    fun has(raw: String): Boolean {
        val line = Patterns.tidy(raw) ?: return false
        return lines().any { it == line || (!Patterns.isPattern(line) && !Patterns.isPattern(it) && Numbers.same(it, line)) }
    }

    fun add(raw: String): Boolean {
        val line = Patterns.tidy(raw) ?: return false
        save(lines() + line)
        return true
    }

    fun remove(line: String) = save(lines().filter { it != line })

    /** The line [number] is on, or null. */
    fun lineFor(number: String): String? {
        val lines = lines()
        if (lines.isEmpty()) return null
        val (e164, national) = BlockList.forms(context, number)
        return Patterns.firstOnList(lines, number, e164, national)
    }

    companion object {
        private const val PREFS = "blocking"
        private const val LINES = "ring_lines"
    }
}
