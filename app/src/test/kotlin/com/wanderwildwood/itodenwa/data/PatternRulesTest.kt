package com.wanderwildwood.itodenwa.data

import com.wanderwildwood.itodenwa.ui.typedPattern
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRulesTest {

    @Test
    fun tidyKeepsWildcardsAnywhere() {
        assertEquals("+155501??99*", Patterns.tidy("+1 555 01?? 99*"))
        assertEquals("555*01*", Patterns.tidy("555**01*"))
        assertEquals("555??", Patterns.tidy("(555) ??"))
        assertNull(Patterns.tidy("??*"))
    }

    @Test
    fun whatCountsAsAPrefixAndAPattern() {
        assertTrue(Patterns.isPrefix("765*"))
        assertFalse(Patterns.isPrefix("765?*"))
        assertFalse(Patterns.isPrefix("7*65*"))
        assertTrue(Patterns.isPattern("55501??"))
        assertFalse(Patterns.isPattern("5550101"))
    }

    @Test
    fun aQuestionMarkIsOneDigitExactly() {
        val n = "+15550100199"
        assertTrue(Patterns.matches("+1 555 010 ??99", n, n, "(555) 010-0199"))
        assertFalse(Patterns.matches("+1 555 010 ?99", n, n, "(555) 010-0199"))
        assertFalse(Patterns.matches("+1 555 010 ???99", n, n, "(555) 010-0199"))
        // At home, without the "+": the national form.
        assertTrue(Patterns.matches("555 010 ??99", "5550100199", n, "(555) 010-0199"))
        assertFalse(Patterns.matches("555 011 ??99", "5550100199", n, "(555) 010-0199"))
    }

    @Test
    fun aStarInTheMiddle() {
        assertTrue(Patterns.matches("555*99", "5550100199", "+15550100199", "(555) 010-0199"))
        assertFalse(Patterns.matches("555*98", "5550100199", "+15550100199", "(555) 010-0199"))
    }

    @Test
    fun fitsIsAGlobOverDigits() {
        assertTrue(Patterns.fits("1*", "1"))
        assertTrue(Patterns.fits("*", ""))
        assertTrue(Patterns.fits("1?3", "123"))
        assertFalse(Patterns.fits("1?3", "13"))
        assertTrue(Patterns.fits("*2*", "123"))
        assertFalse(Patterns.fits("12", "123"))
    }

    @Test
    fun theRingListTakesWholeNumbersAndPatterns() {
        val lines = listOf("5550100101", "+1555020????")
        assertEquals("5550100101", Patterns.firstOnList(lines, "+1 555 010 0101", "+15550100101", "(555) 010-0101"))
        assertEquals("+1555020????", Patterns.firstOnList(lines, "5550200142", "+15550200142", "(555) 020-0142"))
        assertNull(Patterns.firstOnList(lines, "5550300142", "+15550300142", "(555) 030-0142"))
    }

    @Test
    fun theRingListRingsPastThePatternsAndTheRules() {
        val set = RuleSet(unknown = Action.DECLINE, hidden = Action.DECLINE)
        assertEquals(Action.RING, Rules.decide(set, Caller("5550200142", inContacts = false, ringLine = "555020??", prefix = "555*")).action)
        assertEquals(Action.DECLINE, Rules.decide(set, Caller("5550200142", inContacts = false, prefix = "555*")).action)
    }

    @Test
    fun theDotKeyTypesAQuestionMark() {
        assertEquals("555 01??", typedPattern("555 01.."))
        assertEquals("555*", typedPattern("555*"))
    }
}
