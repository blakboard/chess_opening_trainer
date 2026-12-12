package chess.openings.ui.sound

import chess.openings.model.ChessPosition
import org.junit.Assert.assertEquals
import org.junit.Test

class SoundEffectTest {
    private fun effectOf(moves: String, move: String): SoundEffect =
        ChessPosition.after(ChessPosition.movesFromSan(moves)).soundFor(move)

    @Test
    fun quietMovePlaysMove() {
        assertEquals(SoundEffect.MOVE, effectOf("1.e4 e5", "g1f3"))
    }

    @Test
    fun pieceTakenPlaysCapture() {
        assertEquals(SoundEffect.CAPTURE, effectOf("1.e4 d5", "e4d5"))
    }

    @Test
    fun kingSteppingTwoFilesPlaysCastle() {
        assertEquals(SoundEffect.CASTLE, effectOf("1.e4 e5 2.Nf3 Nc6 3.Bc4 Bc5", "e1g1"))
    }

    @Test
    fun enPassantPlaysCapture() {
        assertEquals(SoundEffect.CAPTURE, effectOf("1.e4 a6 2.e5 d5", "e5d6"))
    }

    @Test
    fun promotionKeepsMoveSound() {
        assertEquals(SoundEffect.MOVE, effectOf("1.e4 d5 2.exd5 Qxd5 3.Nc3 Qd8", "d2d4"))
    }
}