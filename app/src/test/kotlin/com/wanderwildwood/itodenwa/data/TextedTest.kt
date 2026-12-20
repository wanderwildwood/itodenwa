package com.wanderwildwood.itodenwa.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextedTest {
    private val unknownDecline = RuleSet(unknown = Action.DECLINE)

    @Test
    fun aNumberThatTextedRingsWhenSwitchedOn() {
        val set = unknownDecline.copy(alwaysTexted = true)
        assertEquals(Action.RING, Rules.decide(set, Caller("5550100101", inContacts = false, textedBefore = true)).action)
        assertEquals(Action.DECLINE, Rules.decide(set, Caller("5550100101", inContacts = false)).action)
        // Switched off, it does nothing.
        assertEquals(Action.DECLINE, Rules.decide(unknownDecline, Caller("5550100101", inContacts = false, textedBefore = true)).action)
        assertFalse(Rules.anyOn(RuleSet(alwaysTexted = true), emptyList()))
    }

    @Test
    fun sendersMatchInAnyForm() {
        val senders = listOf("+15550100101", "VERIFY", "55512")
        assertTrue(Texts.sentBy(senders, "555-010-0101"))
        assertTrue(Texts.sentBy(senders, "+1 555 010 0101"))
        assertFalse(Texts.sentBy(senders, "+1 555 010 0199"))
        // A word for a sender, such as a bank's name, matches nothing.
        assertFalse(Texts.sentBy(listOf("VERIFY"), "8"))
        assertFalse(Texts.sentBy(emptyList(), "5550100101"))
    }
}
