package io.github.manavcm.filterhelper.filter

/**
 * Picks a filter for a sample. Plain rules and no Android code, so the screen,
 * the AI chat's tools and the tests all get the same answer.
 *
 * The rules are general laboratory guidance. The maker's chart decides.
 */
object FilterAdvisor {

    fun advise(sample: Sample): Advice {
        val ranked = Membrane.entries.map { it to score(it, sample) }.sortedByDescending { it.second }.map { choice(it.first, sample) }
        val usable = ranked.filter { it.fit != Fit.AVOID }
        val best = usable.first()
        return Advice(
            sample = sample,
            best = best,
            others = usable.drop(1).take(2),
            avoid = ranked.filter { it.fit == Fit.AVOID },
            size = size(sample.volumeMl),
            reasons = reasons(best, sample),
        )
    }

    /** Syringe filters up to 100 mL, a membrane disc in a holder above that. */
    fun size(volumeMl: Int): String = when {
        volumeMl < 1 -> "4 mm syringe filter"
        volumeMl <= 10 -> "13 mm syringe filter"
        volumeMl <= 100 -> "25 mm syringe filter"
        else -> "47 mm membrane disc"
    }

    private fun score(membrane: Membrane, sample: Sample): Int {
        var points = when (membrane.fit(sample.liquid)) {
            Fit.GOOD -> 100
            Fit.LIMITED -> 40
            Fit.AVOID -> 0
        }
        if (sample.protein) points += if (membrane.lowBinding) 20 else -70
        // Between equals, the membrane a laboratory would reach for first.
        points += when {
            sample.liquid == Liquid.WATER && (sample.protein || sample.purpose == Purpose.STERILE) && membrane == Membrane.PES -> 9
            sample.liquid == Liquid.WATER && membrane == Membrane.PTFE -> -9
            sample.liquid in setOf(Liquid.WATER, Liquid.ALCOHOL, Liquid.ACETONITRILE) && membrane == Membrane.NYLON -> 6
            sample.liquid !in setOf(Liquid.WATER, Liquid.ALCOHOL, Liquid.ACETONITRILE) && membrane == Membrane.PTFE -> 6
            else -> 0
        }
        return points
    }

    private fun choice(membrane: Membrane, sample: Sample): Choice {
        val fit = membrane.fit(sample.liquid)
        val note = when {
            fit == Fit.AVOID -> "Can be damaged by this liquid"
            membrane == Membrane.PTFE && sample.liquid == Liquid.WATER -> "Wet it with alcohol first"
            sample.protein && !membrane.lowBinding -> "Can hold back protein"
            fit == Fit.LIMITED -> "Test it first"
            else -> "Works well"
        }
        return Choice(membrane, fit, note)
    }

    private fun reasons(best: Choice, sample: Sample): List<String> = buildList {
        add(best.membrane.about)
        add(sample.purpose.why)
        if (best.fit == Fit.LIMITED) add("Test it with your liquid first: ${best.note.lowercase()}.")
        if (sample.protein) add("It holds back little protein, so more of it stays in your sample.")
        if (sample.cloudy) add("Your sample is cloudy: put a glass fibre prefilter in front, or it blocks early.")
        if (sample.volumeMl > 100) add("Above 100 mL, a disc in a vacuum holder is faster than a syringe.")
    }
}
