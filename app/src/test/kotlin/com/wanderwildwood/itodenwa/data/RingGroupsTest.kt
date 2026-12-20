package com.wanderwildwood.itodenwa.data

import com.wanderwildwood.itodenwa.ui.ringGroupsSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RingGroupsTest {
    private val unknownDecline = RuleSet(unknown = Action.DECLINE, hidden = Action.SILENCE)

    @Test
    fun aChosenGroupRingsPastTheRules() {
        val set = unknownDecline.copy(ringGroups = setOf(7L))
        assertEquals(Action.RING, Rules.decide(set, Caller("5550101", inContacts = false, inRingGroup = true)).action)
        assertEquals(Action.DECLINE, Rules.decide(set, Caller("5550101", inContacts = false)).action)
    }

    @Test
    fun noGroupsChosenMeansTheFlagIsNotHeard() {
        assertEquals(Action.DECLINE, Rules.decide(unknownDecline, Caller("5550101", inContacts = false, inRingGroup = true)).action)
    }

    @Test
    fun aGroupDoesNotGetPastAnEmergencyOrMatterForAnyOn() {
        val set = RuleSet(ringGroups = setOf(7L))
        assertFalse(Rules.anyOn(set, emptyList()))
        // A group member with a block-list prefix rings: groups are people chosen by name, like favourites.
        assertEquals(Action.RING, Rules.decide(set, Caller("5550101", inContacts = true, inRingGroup = true, prefix = "555*")).action)
    }

    @Test
    fun membershipIsAnyOverlap() {
        assertTrue(Groups.rings(setOf(1L, 2L), setOf(2L, 9L)))
        assertFalse(Groups.rings(setOf(1L), setOf(2L)))
        assertFalse(Groups.rings(emptySet(), setOf(2L)))
    }

    @Test
    fun sameTitleInTwoAccountsIsOneChoice() {
        val g = Groups.group(listOf("Yarrow Walkers" to listOf(3L), "xylo Club" to listOf(4L), "Yarrow Walkers " to listOf(8L)))
        assertEquals(listOf("xylo Club", "Yarrow Walkers"), g.map { it.title })
        assertEquals(setOf(3L, 8L), g[1].ids)
    }

    @Test
    fun summaryNamesTheChosenOnes() {
        val g = listOf(ContactGroup("Family", setOf(1L)), ContactGroup("Work", setOf(2L, 5L)))
        assertEquals("None", ringGroupsSummary(g, emptySet(), "None"))
        assertEquals("Work", ringGroupsSummary(g, setOf(5L), "None"))
        assertEquals("Family, Work", ringGroupsSummary(g, setOf(1L, 2L, 99L), "None"))
    }
}
