package io.github.manavcm.filterhelper

import io.github.manavcm.filterhelper.filter.*
import org.junit.Assert.*
import org.junit.Test

class FilterAdvisorTest {
    private fun best(s: Sample) = FilterAdvisor.advise(s).best.membrane

    @Test fun `every sample gets a filter its liquid does not damage`() {
        for (l in Liquid.entries) for (p in Purpose.entries) for (v in listOf(0, 1, 10, 100, 500)) for (protein in listOf(true, false)) {
            val a = FilterAdvisor.advise(Sample(l, p, v, protein))
            assertNotEquals("$l $p", Fit.AVOID, a.best.fit)
            assertTrue(a.others.none { it.fit == Fit.AVOID } && a.avoid.all { it.fit == Fit.AVOID })
        }
    }

    @Test fun `a good fit is never passed over for a limited one`() {
        for (l in Liquid.entries) if (Membrane.entries.any { it.fit(l) == Fit.GOOD }) assertEquals("$l", Fit.GOOD, FilterAdvisor.advise(Sample(l)).best.fit)
    }

    @Test fun `protein in water gets a low binding membrane`() {
        assertEquals(Membrane.PES, best(Sample(Liquid.WATER, protein = true)))
        for (l in Liquid.entries) assertTrue("$l", best(Sample(l, protein = true)).lowBinding)
    }

    @Test fun `strong solvents and acids get PTFE`() {
        assertEquals(Membrane.PTFE, best(Sample(Liquid.CHLORINATED)))
        assertEquals(Membrane.PTFE, best(Sample(Liquid.ACID)))
    }

    @Test fun `the volume decides the size`() {
        assertEquals(listOf("4 mm", "13 mm", "13 mm", "25 mm", "25 mm", "47 mm"), listOf(0, 1, 10, 11, 100, 101).map { FilterAdvisor.size(it).substringBefore(" mm") + " mm" })
    }
}
