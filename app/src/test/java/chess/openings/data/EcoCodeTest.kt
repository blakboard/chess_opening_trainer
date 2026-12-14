package chess.openings.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EcoCodeTest {
    @Test
    fun parsesVolumeAndNumber() {
        assertEquals(EcoCode(EcoVolume.C, 50), EcoCode.parse("C50"))
        assertEquals(EcoCode(EcoVolume.A, 0), EcoCode.parse("a00"))
        assertEquals(EcoCode(EcoVolume.E, 99), EcoCode.parse(" e99 "))
    }

    @Test
    fun formatsTwoDigitCodes() {
        assertEquals("C50", EcoCode(EcoVolume.C, 50).code)
        assertEquals("A00", EcoCode(EcoVolume.A, 0).code)
        assertEquals("E99", EcoCode(EcoVolume.E, 99).code)
    }

    @Test
    fun rejectsMalformedCodes() {
        assertNull(EcoCode.parse(null))
        assertNull(EcoCode.parse(""))
        assertNull(EcoCode.parse("F50"))
        assertNull(EcoCode.parse("C5"))
        assertNull(EcoCode.parse("C100"))
        assertNull(EcoCode.parse("C5x"))
    }

    @Test
    fun catalogEcoCodesRoundTripThroughTheParser() {
        val coded = OpeningCatalog.OPENINGS.filter { it.eco != null }
        coded.forEach { opening ->
            assertEquals("bad ECO ${opening.eco} on ${opening.id}", opening.eco, opening.ecoCode?.code)
        }
    }
}
