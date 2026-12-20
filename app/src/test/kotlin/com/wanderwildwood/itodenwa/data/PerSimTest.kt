package com.wanderwildwood.itodenwa.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PerSimTest {

    @Test
    fun eachSimHasItsOwnRules() {
        val set = RuleSet(simUnknown = mapOf(1 to Action.RING, 2 to Action.DECLINE), simHidden = mapOf(2 to Action.SILENCE))
        assertEquals(Action.RING, Rules.decide(set, Caller("5550100101", inContacts = false, slot = 1)).action)
        assertEquals(Action.DECLINE, Rules.decide(set, Caller("5550100101", inContacts = false, slot = 2)).action)
        assertEquals(Action.SILENCE, Rules.decide(set, Caller(null, inContacts = null, slot = 2)).action)
        assertEquals(Action.RING, Rules.decide(set, Caller(null, inContacts = null, slot = 1)).action)
    }

    @Test
    fun aSimWithNoneSetGoesByTheRulesForAll() {
        val set = RuleSet(unknown = Action.SILENCE, simUnknown = mapOf(2 to Action.RING))
        assertEquals(Action.SILENCE, Rules.decide(set, Caller("5550100101", inContacts = false, slot = 1)).action)
        assertEquals(Action.RING, Rules.decide(set, Caller("5550100101", inContacts = false, slot = 2)).action)
        // A SIM that is not known: the rules for all.
        assertEquals(Action.SILENCE, Rules.decide(set, Caller("5550100101", inContacts = false, slot = null)).action)
    }

    @Test
    fun aPerSimRuleCountsAsOn() {
        assertTrue(Rules.anyOn(RuleSet(simHidden = mapOf(1 to Action.DECLINE)), emptyList()))
        assertFalse(Rules.anyOn(RuleSet(simHidden = mapOf(1 to Action.RING)), emptyList()))
    }

    @Test
    fun alwaysRingStillComesFirst() {
        val set = RuleSet(alwaysCalled = true, simUnknown = mapOf(2 to Action.DECLINE))
        assertEquals(Action.RING, Rules.decide(set, Caller("5550100101", inContacts = false, calledBefore = true, slot = 2)).action)
    }
}
