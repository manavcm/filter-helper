package io.github.manavcm.filterhelper.filter

/** How well a membrane stands a liquid. */
enum class Fit { GOOD, LIMITED, AVOID }

enum class Liquid(val label: String) {
    WATER("Water or buffer"),
    ALCOHOL("Methanol, ethanol"),
    ACETONITRILE("Acetonitrile"),
    DMSO("DMSO, DMF"),
    ACETONE("Acetone, ethyl acetate"),
    CHLORINATED("Chloroform, DCM"),
    HEXANE("Hexane"),
    ACID("Strong acid"),
    BASE("Strong base"),
}

enum class Purpose(val label: String, val poreUm: Double, val why: String) {
    HPLC("HPLC", 0.45, "0.45 µm is the usual size before HPLC."),
    UHPLC("UHPLC", 0.22, "UHPLC columns have very small particles, so use 0.22 µm."),
    STERILE("Sterile filtration", 0.22, "0.22 µm is the usual size for removing bacteria."),
    CLARIFY("Clearing a cloudy sample", 0.45, "0.45 µm removes the fine particles that make a sample cloudy."),
}

enum class Membrane(val label: String, val about: String, val lowBinding: Boolean, private val fits: String) {
    // One letter for each Liquid, in order: G good, L limited, A avoid.
    NYLON("Nylon", "Strong and wets easily with water and most solvents.", false, "GGGGGLGAL"),
    PTFE("PTFE", "Stands almost every chemical, but repels water.", true, "LGGGGGGGG"),
    PTFE_HYDROPHILIC("Hydrophilic PTFE", "Stands almost every chemical and wets with water.", true, "GGGGGGGGL"),
    PVDF("PVDF", "Holds back very little protein. For water and alcohols.", true, "GGLAALGLA"),
    PES("PES", "Fast flow and little protein loss. For water based samples.", true, "GGAAAALLL"),
    CELLULOSE("Regenerated cellulose", "Little protein loss, for water and many solvents.", true, "GGGLGGGAA");

    fun fit(liquid: Liquid): Fit = when (fits[liquid.ordinal]) {
        'G' -> Fit.GOOD
        'L' -> Fit.LIMITED
        else -> Fit.AVOID
    }
}

data class Sample(
    val liquid: Liquid = Liquid.WATER,
    val purpose: Purpose = Purpose.HPLC,
    val volumeMl: Int = 5,
    val protein: Boolean = false,
    val cloudy: Boolean = false,
)

data class Choice(val membrane: Membrane, val fit: Fit, val note: String)

data class Advice(
    val sample: Sample,
    val best: Choice,
    val others: List<Choice>,
    val avoid: List<Choice>,
    val size: String,
    val reasons: List<String>,
)
