package chess.openings.data

/** One of the five ECO volumes. Each volume owns a hundred codes, e.g. C00–C99. */
enum class EcoVolume(val letter: Char) {
    A('A'),
    B('B'),
    C('C'),
    D('D'),
    E('E'),
}

/** A single ECO code such as C50: a volume letter plus a two digit number. */
data class EcoCode(val volume: EcoVolume, val number: Int) {
    init {
        require(number in MIN_NUMBER..MAX_NUMBER) { "ECO number out of range: $number" }
    }

    val code: String = "${volume.letter}${number.toString().padStart(2, '0')}"

    companion object {
        const val MIN_NUMBER = 0
        const val MAX_NUMBER = 99

        fun parse(raw: String?): EcoCode? {
            val text = raw?.trim()?.uppercase().orEmpty()
            if (text.length != 3) return null
            val volume = EcoVolume.entries.firstOrNull { it.letter == text[0] } ?: return null
            val number = text.substring(1).toIntOrNull() ?: return null
            if (number !in MIN_NUMBER..MAX_NUMBER) return null
            return EcoCode(volume, number)
        }
    }
}

val Opening.ecoCode: EcoCode? get() = EcoCode.parse(eco)